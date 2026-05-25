package cn.iocoder.yudao.module.demo.service.smbmsrole;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.demo.controller.admin.smbmsrole.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsrole.SmbmsRoleDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsuser.SmbmsUserDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 供应商角色 Service 接口
 *
 * @author 芋道源码
 */
public interface SmbmsRoleService {

    /**
     * 创建供应商角色
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSmbmsRole(@Valid SmbmsRoleSaveReqVO createReqVO);

    /**
     * 更新供应商角色
     *
     * @param updateReqVO 更新信息
     */
    void updateSmbmsRole(@Valid SmbmsRoleSaveReqVO updateReqVO);

    /**
     * 删除供应商角色
     *
     * @param id 编号
     */
    void deleteSmbmsRole(Long id);

    /**
    * 批量删除供应商角色
    *
    * @param ids 编号
    */
    void deleteSmbmsRoleListByIds(List<Long> ids);

    /**
     * 获得供应商角色
     *
     * @param id 编号
     * @return 供应商角色
     */
    SmbmsRoleDO getSmbmsRole(Long id);

    /**
     * 获得供应商角色分页
     *
     * @param pageReqVO 分页查询
     * @return 供应商角色分页
     */
    PageResult<SmbmsRoleDO> getSmbmsRolePage(SmbmsRolePageReqVO pageReqVO);

    // ==================== 子表（角色关联用户） ====================

    /**
     * 获得角色关联用户列表
     *
     * @param smbmsRoleId 用户角色（取自角色表-角色id）
     * @return 角色关联用户列表
     */
    List<SmbmsUserDO> getSmbmsUserListBySmbmsRoleId(Long smbmsRoleId);

}