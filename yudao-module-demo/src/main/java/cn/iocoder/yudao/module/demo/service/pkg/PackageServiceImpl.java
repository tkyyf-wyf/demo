package cn.iocoder.yudao.module.demo.service.pkg;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.demo.controller.admin.pkg.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.pkg.PackageDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.packageitem.PackageItemDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.demo.dal.mysql.pkg.PackageMapper;
import cn.iocoder.yudao.module.demo.dal.mysql.packageitem.PackageItemMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserDeptId;
import static cn.iocoder.yudao.module.demo.enums.ErrorCodeConstants.*;

/**
 * 通信-套餐信息 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class PackageServiceImpl implements PackageService {

    @Resource
    private PackageMapper packageMapper;
    @Resource
    private PackageItemMapper packageItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPackage(PackageSaveReqVO createReqVO) {
        // 插入主表
        PackageDO pkg = BeanUtils.toBean(createReqVO, PackageDO.class);
        // 填充数据权限字段
        pkg.setUserId(getLoginUserId());
        pkg.setDeptId(getLoginUserDeptId());
        packageMapper.insert(pkg);

        // 插入子表
        createPackageItemList(pkg.getPackageId(), createReqVO.getPackageItems());
        // 返回
        return pkg.getPackageId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePackage(PackageSaveReqVO updateReqVO) {
        // 校验存在
        validatePackageExists(updateReqVO.getPackageId());
        // 更新
        PackageDO updateObj = BeanUtils.toBean(updateReqVO, PackageDO.class);
        packageMapper.updateById(updateObj);

        // 更新子表
        updatePackageItemList(updateReqVO.getPackageId(), updateReqVO.getPackageItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePackage(Long id) {
        // 校验存在
        validatePackageExists(id);
        // 删除主表
        packageMapper.deleteById(id);

        // 删除子表
        deletePackageItemByPackageId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePackageListByIds(List<Long> ids) {
        // 删除主表
        packageMapper.deleteByIds(ids);

        // 删除子表
        deletePackageItemByPackageIds(ids);
    }

    private void validatePackageExists(Long id) {
        if (packageMapper.selectById(id) == null) {
            throw exception(PACKAGE_NOT_EXISTS);
        }
    }

    @Override
    public PackageDO getPackage(Long id) {
        return packageMapper.selectById(id);
    }

    @Override
    public PageResult<PackageDO> getPackagePage(PackagePageReqVO pageReqVO) {
        return packageMapper.selectPage(pageReqVO);
    }

    // ==================== 子表（通信-套餐资费项） ====================

    @Override
    public List<PackageItemDO> getPackageItemListByPackageId(Long packageId) {
        return packageItemMapper.selectListByPackageId(packageId);
    }

    private void createPackageItemList(Long packageId, List<PackageItemDO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        list.forEach(o -> o.setPackageId(packageId).setUserId(getLoginUserId()).setDeptId(getLoginUserDeptId()).clean());
        packageItemMapper.insertBatch(list);
    }

    private void updatePackageItemList(Long packageId, List<PackageItemDO> list) {
        list.forEach(o -> o.setPackageId(packageId).clean());
        List<PackageItemDO> oldList = packageItemMapper.selectListByPackageId(packageId);
        List<List<PackageItemDO>> diffList = diffList(oldList, list, (oldVal, newVal) -> {
            boolean same = ObjectUtil.equal(oldVal.getItemId(), newVal.getItemId());
            if (same) {
                newVal.setItemId(oldVal.getItemId()).clean(); // 解决更新情况下：updateTime 不更新
            }
            return same;
        });

        // 第二步，批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            diffList.get(0).forEach(o -> o.setUserId(getLoginUserId()).setDeptId(getLoginUserDeptId()));
            packageItemMapper.insertBatch(diffList.get(0));
        }
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            packageItemMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            packageItemMapper.deleteByIds(convertList(diffList.get(2), PackageItemDO::getItemId));
        }
    }

    private void deletePackageItemByPackageId(Long packageId) {
        packageItemMapper.deleteByPackageId(packageId);
    }

    private void deletePackageItemByPackageIds(List<Long> packageIds) {
        packageItemMapper.deleteByPackageIds(packageIds);
    }

}
