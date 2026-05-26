---
name: project-development-guide
description: 芋道 RuoYi-Vue-Pro 完整开发部署教程，涵盖环境搭建、模块创建、代码生成、权限管理等全流程
metadata:
  type: reference
---

# 芋道 RuoYi-Vue-Pro 开发部署教程

完整教程参考用户提供的《RuoYi-Pro 项目开发部署笔记》，以下是关键要点摘要。

## 环境与启动

- **前端**: `pnpm install` → `npm run dev`，访问 `http://localhost`
- **后端**: 需要 MySQL (`ruoyi-vue-pro` 库, utf8mb4) + Redis，运行 `YudaoServerApplication`
- **默认账号**: `admin` / `admin123`
- **验证**: `http://127.0.0.1:48080` 返回 `{"code": 401}` 即正常；`/doc.html` 为接口文档

## 新建模块

1. `文件` → `新建` → `模块` → Maven Archetype，名称 `yudao-module-XXXX`，父项 `yudao`
2. 参考已有模块配置 `pom.xml`（依赖 `yudao-spring-boot-starter-web`, `security`, `mybatis`, `biz-data-permission`）
3. 在 `yudao-server/pom.xml` 中添加对新模块的依赖
4. 参考 `yudao-module-demo` 目录结构搭建包结构

## 代码生成

### 单表
- 表名以模块名开头（如 `demo_xx`），主键推荐 `BIGINT` 自增
- 必须包含字段: `creator`, `create_time`, `updater`, `update_time`, `deleted`，多租户加 `tenant_id`
- 在 `基础设施` → `代码生成` 导入表 → 配置字段 → 生成代码
- 生成的 SQL 脚本（菜单/按钮）需要执行

### 一对多
- 主表选"主表模式"，从表选"子表"并关联主表
- 只需下载主表代码

### 树状表
- 必须含 `id` 和 `parent_id` 字段，顶级节点 `parent_id = 0`
- 生成模版选"树表"

## 字典设置

- `系统管理` → `字典管理` → 新增字典类型（如 `demo_stu_status`）
- 在 `src/utils/dict.ts` 中注册字典类型常量

## 功能权限

- **后端**: `@PreAuthorize("@ss.hasPermission('module:feature:action')")` — 必须拥有指定权限
- **后端**: `@PreAuthorize("@ss.hasAnyPermissions('a', 'b')")` — 拥有任意一个即可
- **后端**: 不写注解 = 需登录但不校验权限；`@PermitAll` = 完全公开
- **前端**: `v-hasPermi="['module:feature:action']"` 控制元素显隐

## 数据权限

核心三步：
1. 表 + DO 含 `dept_id` 和 `user_id` (NOT NULL)
2. create 方法中填充: `setUserId(getLoginUserId())` + `setDeptId(getLoginUserDeptId())`
3. 在 `XxxDataPermissionConfiguration` 中注册 DO

## MyBatis Plus 扩展

- `LambdaQueryWrapperX` / `QueryWrapperX` 提供 `xxxIfPresent` 方法（`eqIfPresent`, `likeIfPresent` 等），避免空值拼接
- `insertBatch()` / `updateBatch()` 支持批量操作
- `BaseDO` 自动填充 `createTime`, `creator`, `updater`, `updateTime`
- 逻辑删除通过 `deleted` 字段（0=未删除, 1=已删除）
