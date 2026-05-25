package cn.iocoder.yudao.module.demo.dal.mysql.smbmsrole;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsrole.SmbmsRoleDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.demo.controller.admin.smbmsrole.vo.*;

/**
 * 供应商角色 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface SmbmsRoleMapper extends BaseMapperX<SmbmsRoleDO> {

    default PageResult<SmbmsRoleDO> selectPage(SmbmsRolePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SmbmsRoleDO>()
                .eqIfPresent(SmbmsRoleDO::getRoleCode, reqVO.getRoleCode())
                .likeIfPresent(SmbmsRoleDO::getRoleName, reqVO.getRoleName())
                .orderByDesc(SmbmsRoleDO::getId));
    }

}