# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

芋道 (Yudao) — an enterprise rapid development platform built on **Spring Boot 2.7 + JDK 8** with a multi-module Maven architecture. The `master` branch is JDK 8; `master-jdk17` exists for JDK 17/21 + Spring Boot 3.2.

- **Group**: `cn.iocoder.boot`, version `2026.04-jdk8-SNAPSHOT`
- **Base package**: `cn.iocoder.yudao`
- **Server port**: 48080 (local profile)
- **Databases**: MySQL (default), Oracle, PostgreSQL, SQL Server, DM, KingbaseES, etc.

## Build Commands

```bash
# Build the entire project (skip tests)
mvn clean install -DskipTests

# Build with only core modules (uncomment optional modules in yudao-server/pom.xml as needed)
mvn clean install -pl yudao-dependencies,yudao-framework,yudao-module-system,yudao-module-infra,yudao-server

# Run the server (local profile, needs MySQL + Redis)
mvn -pl yudao-server spring-boot:run -Dspring.profiles.active=local

# Run all tests
mvn test

# Run tests for a single module
mvn -pl yudao-module-system test

# Run a single test class
mvn -pl yudao-module-infra test -Dtest=ConfigServiceImplTest

# Run a single test method
mvn -pl yudao-module-infra test -Dtest=ConfigServiceImplTest#testCreateConfig_success
```

## Module Architecture

```
yudao-dependencies/         # BOM — centralized dependency versions
yudao-framework/            # Shared framework starters
├── yudao-common            # Base POJOs (CommonResult, PageResult, ErrorCode), utils, enums
├── yudao-spring-boot-starter-web            # Web config, CORS, XSS filter, API access log
├── yudao-spring-boot-starter-security       # Spring Security + token auth, @PreAuthorize (ss.hasPermission)
├── yudao-spring-boot-starter-mybatis        # MyBatis Plus + join plugin, BaseMapperX, LambdaQueryWrapperX
├── yudao-spring-boot-starter-redis          # Redisson, caching
├── yudao-spring-boot-starter-mq             # Multi-MQ abstraction (Redis/RabbitMQ/Kafka/RocketMQ)
├── yudao-spring-boot-starter-biz-tenant     # Multi-tenant support
├── yudao-spring-boot-starter-biz-data-permission  # Row-level data permissions
├── yudao-spring-boot-starter-excel          # Excel import/export
├── yudao-spring-boot-starter-test           # BaseDbUnitTest (H2 in-memory) + random POJO utils
├── yudao-spring-boot-starter-websocket      # WebSocket with multi-node cluster support
├── yudao-spring-boot-starter-monitor        # Spring Boot Admin + Actuator
├── yudao-spring-boot-starter-job            # Quartz scheduled tasks
├── yudao-spring-boot-starter-protection     # Rate limiting, idempotency, distributed lock
└── yudao-spring-boot-starter-biz-ip         # IP geolocation parsing

yudao-server/               # Runnable bootstrap — pulls in yudao-module-* as deps
yudao-module-system/        # Auth, users, roles, menus, tenants, dept, dict, mail, SMS
yudao-module-infra/         # Config, file storage, job scheduling, API logs, WebSocket
yudao-module-{bpm,pay,mp,member,mall,crm,erp,mes,wms,iot,ai,report}  # Business modules

yudao-module-demo/         # Reference module for generating new modules
```

The startup class `YudaoServerApplication` scans `${yudao.info.base-package}.server` and `${yudao.info.base-package}.module`.

## Layered Architecture within a Module

Each module follows the same package structure:

```
controller/
├── admin/           # REST controllers for the admin panel (path prefix: /admin-api/)
│   └── {feature}/
│       ├── XxxController.java
│       └── vo/      # XxxSaveReqVO, XxxPageReqVO, XxxRespVO
├── app/             # REST controllers for the user app (path prefix: /app-api/)
└── package-info.java
dal/
├── dataobject/      # DO classes extending BaseDO (MyBatis Plus entities)
├── mysql/           # Mapper interfaces extending BaseMapperX
└── redis/           # Redis DAOs (key-value ops)
service/
├── XxxService.java       # Interface
└── XxxServiceImpl.java   # Implementation
convert/             # MapStruct converters for DO ↔ VO
enums/               # Module-level ErrorCodeConstants interface + enums
```

**Key conventions:**
- Controllers return `CommonResult<T>` (built via `success(data)` or `error(code, msg)`)
- Permission control via `@PreAuthorize("@ss.hasPermission('module:feature:action')")` on each endpoint
- DOs extend `BaseDO` (provides `createTime`, `updateTime`, `creator`, `updater`, `deleted` for logical delete)
- Mappers extend `BaseMapperX<T>` and use `LambdaQueryWrapperX` for type-safe queries
- Service exceptions thrown via `ServiceExceptionUtil.exception(ErrorCode)` or `ServiceExceptionUtil.exception(ErrorCode, args...)`
- Error codes defined in `ErrorCodeConstants` interfaces (module-level, e.g. `ErrorCode GROUP_NOT_EXISTS = new ErrorCode(1_009, "用户组不存在")`)
- Object conversion via `BeanUtils.toBean()` (Hutool-based wrapper)
- When placing auto-generated code into the project, use `cp -r` to copy files first, then `Edit` to fix any issues — don't rewrite files from scratch with `Write`

## Testing

- Tests use `BaseDbUnitTest` which boots a minimal Spring context with **H2 in-memory database** (`application-unit-test` profile)
- Service tests: annotate with `@Import(XxxServiceImpl.class)`, inject service + mapper via `@Resource`
- Test utilities in `cn.iocoder.yudao.framework.test.core.util`:
  - `RandomUtils.randomPojo()` — create POJOs with random fields
  - `AssertUtils.assertPojoEquals()` — assert POJO field equivalence
  - `AssertUtils.assertServiceException()` — assert service throws expected errors
- SQL cleanup script `sql/clean.sql` runs after each test method automatically

## Profiles and Config

- **local** (default, `application-local.yaml`): Development — connects to local MySQL at `127.0.0.1:3306/ruoyi-vue-pro`, Redis at `127.0.0.1:6379`
- **dev** (`application-dev.yaml`): Dev/staging environment
- **unit-test** (`application-unit-test.yaml`): Test profile — uses H2 in-memory DB

Key `application.yaml` settings: Spring cache uses Redis, MyBatis uses logical delete (`deleted=1`), Flowable for workflows, Swagger/Knife4j enabled.

## Multi-Tenant and Data Permissions

- **SaaS multi-tenancy**: enabled via `yudao.tenant.enable` — isolates data by tenant_id. Tenant ID is transparently appends to queries. Ignore certain tables/caches/URLs via `yudao.tenant.ignore-*`.
- **Row-level data permissions**: `yudao-spring-boot-starter-biz-data-permission` — users see only subset of data based on their dept/role.

### Data Permission Setup (for new modules/entities)

When adding a new entity that needs data permission filtering, three steps are required:

**1. Ensure the table and DO have `dept_id` and `user_id` fields** (both NOT NULL). The DO must extend `BaseDO`.

**2. Populate userId/deptId in the create method:**
```java
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserDeptId;

// In the create method, before insert:
smbmsRole.setUserId(getLoginUserId());
smbmsRole.setDeptId(getLoginUserDeptId());
```

**3. Register the DO in the module's data permission configuration** (e.g. `DemoDataPermissionConfiguration`):
```java
rule.addDeptColumn(SmbmsRoleDO.class);  // WHERE dept_id = ?
rule.addUserColumn(SmbmsRoleDO.class);  // WHERE user_id = ? ("仅本人数据" mode)
```

The pom.xml must include the `yudao-spring-boot-starter-biz-data-permission` dependency.

## Code Generation

The platform includes code generators (`yudao-module-infra` handles this) to scaffold CRUD modules — generates Java controller/service/DO/mapper, Vue frontend, SQL, and API docs. Reference `yudao-module-demo` and `yudao-module-demo/pom.xml` for the generated module template.
