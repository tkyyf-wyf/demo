package cn.iocoder.yudao.module.demo.service.pkg;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.demo.controller.admin.pkg.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.pkg.PackageDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.packageitem.PackageItemDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 通信-套餐信息 Service 接口
 *
 * @author 芋道源码
 */
public interface PackageService {

    /**
     * 创建通信-套餐信息
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPackage(@Valid PackageSaveReqVO createReqVO);

    /**
     * 更新通信-套餐信息
     *
     * @param updateReqVO 更新信息
     */
    void updatePackage(@Valid PackageSaveReqVO updateReqVO);

    /**
     * 删除通信-套餐信息
     *
     * @param id 编号
     */
    void deletePackage(Long id);

    /**
    * 批量删除通信-套餐信息
    *
    * @param ids 编号
    */
    void deletePackageListByIds(List<Long> ids);

    /**
     * 获得通信-套餐信息
     *
     * @param id 编号
     * @return 通信-套餐信息
     */
    PackageDO getPackage(Long id);

    /**
     * 获得通信-套餐信息分页
     *
     * @param pageReqVO 分页查询
     * @return 通信-套餐信息分页
     */
    PageResult<PackageDO> getPackagePage(PackagePageReqVO pageReqVO);

    // ==================== 子表（通信-套餐资费项） ====================

    /**
     * 获得通信-套餐资费项列表
     *
     * @param packageId 关联套餐ID
     * @return 通信-套餐资费项列表
     */
    List<PackageItemDO> getPackageItemListByPackageId(Long packageId);

}