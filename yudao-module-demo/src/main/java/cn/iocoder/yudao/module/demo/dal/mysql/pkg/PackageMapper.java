package cn.iocoder.yudao.module.demo.dal.mysql.pkg;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.demo.dal.dataobject.pkg.PackageDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.demo.controller.admin.pkg.vo.*;

/**
 * 通信-套餐信息 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface PackageMapper extends BaseMapperX<PackageDO> {

    default PageResult<PackageDO> selectPage(PackagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PackageDO>()
                .likeIfPresent(PackageDO::getPackageName, reqVO.getPackageName())
                .eqIfPresent(PackageDO::getPackagePrice, reqVO.getPackagePrice())
                .eqIfPresent(PackageDO::getOperator, reqVO.getOperator())
                .eqIfPresent(PackageDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(PackageDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(PackageDO::getPackageId));
    }

}