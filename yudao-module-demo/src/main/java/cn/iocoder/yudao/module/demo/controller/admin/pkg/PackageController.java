package cn.iocoder.yudao.module.demo.controller.admin.pkg;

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

import cn.iocoder.yudao.module.demo.controller.admin.pkg.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.pkg.PackageDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.packageitem.PackageItemDO;
import cn.iocoder.yudao.module.demo.service.pkg.PackageService;

@Tag(name = "管理后台 - 通信-套餐信息")
@RestController
@RequestMapping("/demo/package")
@Validated
public class PackageController {

    @Resource
    private PackageService packageService;

    @PostMapping("/create")
    @Operation(summary = "创建通信-套餐信息")
    @PreAuthorize("@ss.hasPermission('demo:package:create')")
    public CommonResult<Long> createPackage(@Valid @RequestBody PackageSaveReqVO createReqVO) {
        return success(packageService.createPackage(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新通信-套餐信息")
    @PreAuthorize("@ss.hasPermission('demo:package:update')")
    public CommonResult<Boolean> updatePackage(@Valid @RequestBody PackageSaveReqVO updateReqVO) {
        packageService.updatePackage(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除通信-套餐信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('demo:package:delete')")
    public CommonResult<Boolean> deletePackage(@RequestParam("id") Long id) {
        packageService.deletePackage(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除通信-套餐信息")
    @PreAuthorize("@ss.hasPermission('demo:package:delete')")
    public CommonResult<Boolean> deletePackageList(@RequestParam("ids") List<Long> ids) {
        packageService.deletePackageListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得通信-套餐信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('demo:package:query')")
    public CommonResult<PackageRespVO> getPackage(@RequestParam("id") Long id) {
        PackageDO pkgDO = packageService.getPackage(id);
        return success(BeanUtils.toBean(pkgDO, PackageRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得通信-套餐信息分页")
    @PreAuthorize("@ss.hasPermission('demo:package:query')")
    public CommonResult<PageResult<PackageRespVO>> getPackagePage(@Valid PackagePageReqVO pageReqVO) {
        PageResult<PackageDO> pageResult = packageService.getPackagePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, PackageRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出通信-套餐信息 Excel")
    @PreAuthorize("@ss.hasPermission('demo:package:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPackageExcel(@Valid PackagePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<PackageDO> list = packageService.getPackagePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "通信-套餐信息.xls", "数据", PackageRespVO.class,
                        BeanUtils.toBean(list, PackageRespVO.class));
    }

    // ==================== 子表（通信-套餐资费项） ====================

    @GetMapping("/package-item/list-by-package-id")
    @Operation(summary = "获得通信-套餐资费项列表")
    @Parameter(name = "packageId", description = "关联套餐ID")
    @PreAuthorize("@ss.hasPermission('demo:package:query')")
    public CommonResult<List<PackageItemDO>> getPackageItemListByPackageId(@RequestParam("packageId") Long packageId) {
        return success(packageService.getPackageItemListByPackageId(packageId));
    }

}