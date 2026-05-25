package cn.iocoder.yudao.module.demo.controller.admin.smbmsrole;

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

import cn.iocoder.yudao.module.demo.controller.admin.smbmsrole.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsrole.SmbmsRoleDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsuser.SmbmsUserDO;
import cn.iocoder.yudao.module.demo.service.smbmsrole.SmbmsRoleService;

@Tag(name = "管理后台 - 供应商角色")
@RestController
@RequestMapping("/demo/smbms-role")
@Validated
public class SmbmsRoleController {

    @Resource
    private SmbmsRoleService smbmsRoleService;

    @PostMapping("/create")
    @Operation(summary = "创建供应商角色")
    @PreAuthorize("@ss.hasPermission('demo:smbms-role:create')")
    public CommonResult<Long> createSmbmsRole(@Valid @RequestBody SmbmsRoleSaveReqVO createReqVO) {
        return success(smbmsRoleService.createSmbmsRole(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新供应商角色")
    @PreAuthorize("@ss.hasPermission('demo:smbms-role:update')")
    public CommonResult<Boolean> updateSmbmsRole(@Valid @RequestBody SmbmsRoleSaveReqVO updateReqVO) {
        smbmsRoleService.updateSmbmsRole(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除供应商角色")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('demo:smbms-role:delete')")
    public CommonResult<Boolean> deleteSmbmsRole(@RequestParam("id") Long id) {
        smbmsRoleService.deleteSmbmsRole(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除供应商角色")
    @PreAuthorize("@ss.hasPermission('demo:smbms-role:delete')")
    public CommonResult<Boolean> deleteSmbmsRoleList(@RequestParam("ids") List<Long> ids) {
        smbmsRoleService.deleteSmbmsRoleListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得供应商角色")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('demo:smbms-role:query')")
    public CommonResult<SmbmsRoleRespVO> getSmbmsRole(@RequestParam("id") Long id) {
        SmbmsRoleDO smbmsRole = smbmsRoleService.getSmbmsRole(id);
        return success(BeanUtils.toBean(smbmsRole, SmbmsRoleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得供应商角色分页")
    @PreAuthorize("@ss.hasPermission('demo:smbms-role:query')")
    public CommonResult<PageResult<SmbmsRoleRespVO>> getSmbmsRolePage(@Valid SmbmsRolePageReqVO pageReqVO) {
        PageResult<SmbmsRoleDO> pageResult = smbmsRoleService.getSmbmsRolePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SmbmsRoleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出供应商角色 Excel")
    @PreAuthorize("@ss.hasPermission('demo:smbms-role:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSmbmsRoleExcel(@Valid SmbmsRolePageReqVO pageReqVO,
            HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SmbmsRoleDO> list = smbmsRoleService.getSmbmsRolePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "供应商角色.xls", "数据", SmbmsRoleRespVO.class,
                BeanUtils.toBean(list, SmbmsRoleRespVO.class));
    }

    // ==================== 子表（角色关联用户） ====================

    @GetMapping("/smbms-user/list-by-smbms-role-id")
    @Operation(summary = "获得角色关联用户列表")
    @Parameter(name = "smbmsRoleId", description = "用户角色（取自角色表-角色id）")
    @PreAuthorize("@ss.hasPermission('demo:smbms-role:query')")
    public CommonResult<List<SmbmsUserDO>> getSmbmsUserListBySmbmsRoleId(@RequestParam("smbmsRoleId") Long smbmsRoleId) {
        return success(smbmsRoleService.getSmbmsUserListBySmbmsRoleId(smbmsRoleId));
    }

}