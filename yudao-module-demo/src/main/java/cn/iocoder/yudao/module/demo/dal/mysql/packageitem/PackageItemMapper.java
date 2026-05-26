package cn.iocoder.yudao.module.demo.dal.mysql.packageitem;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.demo.dal.dataobject.packageitem.PackageItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通信-套餐资费项 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface PackageItemMapper extends BaseMapperX<PackageItemDO> {

    default List<PackageItemDO> selectListByPackageId(Long packageId) {
        return selectList(PackageItemDO::getPackageId, packageId);
    }

    default int deleteByPackageId(Long packageId) {
        return delete(PackageItemDO::getPackageId, packageId);
    }

	default int deleteByPackageIds(List<Long> packageIds) {
	    return deleteBatch(PackageItemDO::getPackageId, packageIds);
	}

}