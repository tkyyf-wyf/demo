package cn.iocoder.yudao.module.demo.controller.admin.group;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.constraints.*;
import javax.validation.*;
import javax.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.demo.controller.admin.group.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.group.DemoGroupDO;
import cn.iocoder.yudao.module.demo.service.group.DemoGroupService;

/**
 * ============================================================
 * 【数据流入口】DemoGroup 控制器 — 前端请求的第一站
 * ============================================================
 *
 * ┌──────────┐    HTTP POST/GET     ┌──────────────┐
 * │ 前端 Vue  │ ──────────────────→  │ Controller   │
 * │ (浏览器)  │ ←────────────────── │ (本类)        │
 * └──────────┘    JSON 响应          └──────────────┘
 *
 * 前端发送的请求路径示例（因配置了 /admin-api/ 前缀）：
 *   新增：POST  /admin-api/demo/group/create   Body: {"name":"xx","description":"xx","status":1}
 *   分页：GET   /admin-api/demo/group/page?pageNo=1&pageSize=10&name=xx
 *   详情：GET   /admin-api/demo/group/get?id=1
 *   更新：PUT   /admin-api/demo/group/update     Body: {"id":1,"name":"xx",...}
 *   删除：DELETE /admin-api/demo/group/delete?id=1
 *
 * 数据流向（以新增为例）：
 *   ① 前端发送 JSON → ② Spring MVC 将 JSON 反序列化为 DemoGroupSaveReqVO
 *   → ③ @Valid 校验 → ④ @PreAuthorize 校验权限
 *   → ⑤ 调用 Service 层 → ⑥ Service 返回数据
 *   → ⑦ Controller 将数据包装为 CommonResult → ⑧ Spring MVC 将 CommonResult 序列化为 JSON → ⑨ 返回前端
 */
@Tag(name = "管理后台 - 用户组")
@RestController
@RequestMapping("/demo/group")
@Validated
public class DemoGroupController {

    @Resource
    private DemoGroupService groupService;

    // ==================== ① 新增：POST /admin-api/demo/group/create ====================

    /**
     * 【数据流 - 新增】
     *
     * 前端发送的 JSON 示例：
     *   {"name": "测试组", "description": "描述信息", "status": 1}
     *
     * 数据变换链路：
     *   前端 JSON
     *     →  Spring MVC 反序列化 → DemoGroupSaveReqVO（Request VO，请求参数对象）
     *     →  @Valid 触发 JSR-303 校验（字段非空等）
     *     →  @PreAuthorize 检查当前登录用户是否有 'demo:group:create' 权限
     *     →  传入 Service.createGroup(createReqVO)
     *     →  Service 返回自增主键 Long id
     *     →  CommonResult.success(id) 包装为统一响应格式
     *     →  Spring MVC 序列化为 JSON 返回前端：
     *        {"code": 0, "msg": "", "data": 1}
     *
     * @param createReqVO 前端的请求体，Spring MVC 自动将 JSON 反序列化为此对象
     * @return CommonResult<Long> 统一返回格式，data 是数据库生成的自增 ID
     */
    @PostMapping("/create")
    @Operation(summary = "创建用户组")
    @PreAuthorize("@ss.hasPermission('demo:group:create')")
    public CommonResult<Long> createGroup(@Valid @RequestBody DemoGroupSaveReqVO createReqVO) {
        return success(groupService.createGroup(createReqVO));
    }

    // ==================== ② 更新：PUT /admin-api/demo/group/update ====================

    /**
     * 更新与新增共用同一个 DemoGroupSaveReqVO。
     * 区别：更新时 id 字段有值，Service 层根据 id 是否存在判断是新增还是更新。
     */
    @PutMapping("/update")
    @Operation(summary = "更新用户组")
    @PreAuthorize("@ss.hasPermission('demo:group:update')")
    public CommonResult<Boolean> updateGroup(@Valid @RequestBody DemoGroupSaveReqVO updateReqVO) {
        groupService.updateGroup(updateReqVO);
        return success(true);
    }

    // ==================== ③ 删除：DELETE /admin-api/demo/group/delete ====================

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户组")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('demo:group:delete')")
    public CommonResult<Boolean> deleteGroup(@RequestParam("id") Long id) {
        groupService.deleteGroup(id);
        return success(true);
    }

    // ==================== ④ 批量删除：DELETE /admin-api/demo/group/delete-list ====================

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除用户组")
    @PreAuthorize("@ss.hasPermission('demo:group:delete')")
    public CommonResult<Boolean> deleteGroupList(@RequestParam("ids") List<Long> ids) {
        groupService.deleteGroupListByIds(ids);
        return success(true);
    }

    // ==================== ⑤ 查询详情：GET /admin-api/demo/group/get ====================

    /**
     * 【数据流 - 查询详情】
     *
     * 前端请求：GET /admin-api/demo/group/get?id=1
     *
     * 数据变换链路：
     *   前端传参 id=1
     *     →  Service 返回 DemoGroupDO（数据库实体，包含所有字段）
     *     →  BeanUtils.toBean(group, DemoGroupRespVO.class)
     *        将 DO 转换为 RespVO，只保留前端需要的字段
     *        （DO 有 deptId、userId 等内部字段，RespVO 没有，不会泄露给前端）
     *     →  CommonResult.success() 包装
     *     →  JSON 返回前端
     */
    @GetMapping("/get")
    @Operation(summary = "获得用户组")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('demo:group:query')")
    public CommonResult<DemoGroupRespVO> getGroup(@RequestParam("id") Long id) {
        DemoGroupDO group = groupService.getGroup(id);
        // DO → RespVO：过滤掉内部字段（deptId、userId等），只返回前端需要的数据
        return success(BeanUtils.toBean(group, DemoGroupRespVO.class));
    }

    // ==================== ⑥ 分页查询：GET /admin-api/demo/group/page ====================

    /**
     * 【数据流 - 分页查询（最常用）】
     *
     * 前端请求：GET /admin-api/demo/group/page?pageNo=1&pageSize=10&name=测试&status=1
     *
     * 数据变换链路（完整追踪）：
     *
     * ┌──────────────────────────────────────────────────────────────────┐
     * │ 第1步：前端 URL 参数                                              │
     * │   ?pageNo=1&pageSize=10&name=测试&status=1                       │
     * │   Spring MVC 将 Query String 反序列化为 DemoGroupPageReqVO      │
     * │   DemoGroupPageReqVO extends PageParam（pageNo=1, pageSize=10）  │
     * └──────────────────────────────────────────────────────────────────┘
     *     ↓
     * ┌──────────────────────────────────────────────────────────────────┐
     * │ 第2步：@Valid 校验 pageNo ≥ 1，pageSize ∈ [1, 200]              │
     * └──────────────────────────────────────────────────────────────────┘
     *     ↓
     * ┌──────────────────────────────────────────────────────────────────┐
     * │ 第3步：@PreAuthorize 校验权限 'demo:group:query'                 │
     * └──────────────────────────────────────────────────────────────────┘
     *     ↓
     * ┌──────────────────────────────────────────────────────────────────┐
     * │ 第4步：进入 Service.getGroupPage(pageReqVO)                      │
     * │   → Service 直接调用 Mapper.selectPage(pageReqVO)               │
     * │   → Mapper 用 LambdaQueryWrapperX 构建 WHERE 条件               │
     * │   → 【框架自动】数据权限拦截器拼接 WHERE dept_id=? / user_id=?  │
     * │   → MyBatis Plus 执行 SQL：                                     │
     * │     SELECT * FROM demo_group                                    │
     * │     WHERE name LIKE '%测试%'                                    │
     * │       AND status = 1                                            │
     * │       AND deleted = 0        ← 框架自动（逻辑删除）              │
     * │       AND dept_id = ?        ← 框架自动（数据权限）              │
     * │     ORDER BY id DESC                                            │
     * │     LIMIT 10 OFFSET 0                                           │
     * │   → 同时执行 COUNT 查询获取总数                                  │
     * │   → 返回 PageResult<DemoGroupDO>（含 total 和 list）            │
     * └──────────────────────────────────────────────────────────────────┘
     *     ↓
     * ┌──────────────────────────────────────────────────────────────────┐
     * │ 第5步：BeanUtils.toBean(pageResult, DemoGroupRespVO.class)      │
     * │   将 PageResult<DemoGroupDO> 转换为 PageResult<DemoGroupRespVO>  │
     * │   DO 中的 deptId、userId 等内部字段不会出现在 RespVO 中          │
     * └──────────────────────────────────────────────────────────────────┘
     *     ↓
     * ┌──────────────────────────────────────────────────────────────────┐
     * │ 第6步：CommonResult.success() 包装为统一格式                     │
     * │   {                                                              │
     * │     "code": 0,                                                   │
     * │     "msg": "",                                                   │
     * │     "data": {                                                    │
     * │       "total": 100,            ← 总记录数                        │
     * │       "list": [                ← 当前页数据                      │
     * │         {"id":1, "name":"测试组", "status":1, "createTime":"..."} │
     * │       ]                                                          │
     * │     }                                                            │
     * │   }                                                              │
     * └──────────────────────────────────────────────────────────────────┘
     *
     * @param pageReqVO 分页参数 + 筛选条件，由前端 query string 反序列化而来
     * @return CommonResult<PageResult<DemoGroupRespVO>> 分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "获得用户组分页")
    @PreAuthorize("@ss.hasPermission('demo:group:query')")
    public CommonResult<PageResult<DemoGroupRespVO>> getGroupPage(@Valid DemoGroupPageReqVO pageReqVO) {
        // 执行分页查询，返回的是 DO 列表（含所有数据库字段）
        PageResult<DemoGroupDO> pageResult = groupService.getGroupPage(pageReqVO);
        // DO 列表 → RespVO 列表：过滤字段，只返回前端需要的
        return success(BeanUtils.toBean(pageResult, DemoGroupRespVO.class));
    }

    // ==================== ⑦ 导出 Excel ====================

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户组 Excel")
    @PreAuthorize("@ss.hasPermission('demo:group:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportGroupExcel(@Valid DemoGroupPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        // PAGE_SIZE_NONE = -1：不分页，查询所有数据
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DemoGroupDO> list = groupService.getGroupPage(pageReqVO).getList();
        // 将 DO 转为 RespVO 后写入 Excel 文件流，浏览器自动下载
        ExcelUtils.write(response, "用户组.xls", "数据", DemoGroupRespVO.class,
                        BeanUtils.toBean(list, DemoGroupRespVO.class));
    }

}
