package cn.iocoder.yudao.module.demo.dal.mysql.smbmsuser;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsuser.SmbmsUserDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色关联用户 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface SmbmsUserMapper extends BaseMapperX<SmbmsUserDO> {

    default List<SmbmsUserDO> selectListBySmbmsRoleId(Long smbmsRoleId) {
        return selectList(SmbmsUserDO::getSmbmsRoleId, smbmsRoleId);
    }

    default int deleteBySmbmsRoleId(Long smbmsRoleId) {
        return delete(SmbmsUserDO::getSmbmsRoleId, smbmsRoleId);
    }

	default int deleteBySmbmsRoleIds(List<Long> smbmsRoleIds) {
	    return deleteBatch(SmbmsUserDO::getSmbmsRoleId, smbmsRoleIds);
	}

}