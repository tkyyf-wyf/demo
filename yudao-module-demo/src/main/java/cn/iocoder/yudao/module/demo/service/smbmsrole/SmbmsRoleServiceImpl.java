package cn.iocoder.yudao.module.demo.service.smbmsrole;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.demo.controller.admin.smbmsrole.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsrole.SmbmsRoleDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsuser.SmbmsUserDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.demo.dal.mysql.smbmsrole.SmbmsRoleMapper;
import cn.iocoder.yudao.module.demo.dal.mysql.smbmsuser.SmbmsUserMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserDeptId;
import static cn.iocoder.yudao.module.demo.enums.ErrorCodeConstants.*;

/**
 * 供应商角色 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class SmbmsRoleServiceImpl implements SmbmsRoleService {

    @Resource
    private SmbmsRoleMapper smbmsRoleMapper;
    @Resource
    private SmbmsUserMapper smbmsUserMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSmbmsRole(SmbmsRoleSaveReqVO createReqVO) {
        // 插入
        SmbmsRoleDO smbmsRole = BeanUtils.toBean(createReqVO, SmbmsRoleDO.class);
        smbmsRole.setUserId(getLoginUserId());
        smbmsRole.setDeptId(getLoginUserDeptId());
        smbmsRoleMapper.insert(smbmsRole);


        // 插入子表
        createSmbmsUserList(smbmsRole.getId(), createReqVO.getSmbmsUsers());
        // 返回
        return smbmsRole.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSmbmsRole(SmbmsRoleSaveReqVO updateReqVO) {
        // 校验存在
        validateSmbmsRoleExists(updateReqVO.getId());
        // 更新
        SmbmsRoleDO updateObj = BeanUtils.toBean(updateReqVO, SmbmsRoleDO.class);
        smbmsRoleMapper.updateById(updateObj);

        // 更新子表
        updateSmbmsUserList(updateReqVO.getId(), updateReqVO.getSmbmsUsers());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSmbmsRole(Long id) {
        // 校验存在
        validateSmbmsRoleExists(id);
        // 删除
        smbmsRoleMapper.deleteById(id);

        // 删除子表
        deleteSmbmsUserBySmbmsRoleId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSmbmsRoleListByIds(List<Long> ids) {
        // 删除
        smbmsRoleMapper.deleteByIds(ids);

        // 删除子表
        deleteSmbmsUserBySmbmsRoleIds(ids);
    }


    private void validateSmbmsRoleExists(Long id) {
        if (smbmsRoleMapper.selectById(id) == null) {
            throw exception(SMBMS_ROLE_NOT_EXISTS);
        }
    }

    @Override
    public SmbmsRoleDO getSmbmsRole(Long id) {
        return smbmsRoleMapper.selectById(id);
    }

    @Override
    public PageResult<SmbmsRoleDO> getSmbmsRolePage(SmbmsRolePageReqVO pageReqVO) {
        return smbmsRoleMapper.selectPage(pageReqVO);
    }

    // ==================== 子表（角色关联用户） ====================

    @Override
    public List<SmbmsUserDO> getSmbmsUserListBySmbmsRoleId(Long smbmsRoleId) {
        return smbmsUserMapper.selectListBySmbmsRoleId(smbmsRoleId);
    }

    private void createSmbmsUserList(Long smbmsRoleId, List<SmbmsUserDO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        list.forEach(o -> o.setSmbmsRoleId(smbmsRoleId).clean());
        smbmsUserMapper.insertBatch(list);
    }

    private void updateSmbmsUserList(Long smbmsRoleId, List<SmbmsUserDO> list) {
        list.forEach(o -> o.setSmbmsRoleId(smbmsRoleId).clean());
        List<SmbmsUserDO> oldList = smbmsUserMapper.selectListBySmbmsRoleId(smbmsRoleId);
        List<List<SmbmsUserDO>> diffList = diffList(oldList, list, (oldVal, newVal) -> {
            boolean same = ObjectUtil.equal(oldVal.getId(), newVal.getId());
            if (same) {
                newVal.setId(oldVal.getId()).clean(); // 解决更新情况下：updateTime 不更新
            }
            return same;
        });

        // 第二步，批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            smbmsUserMapper.insertBatch(diffList.get(0));
        }
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            smbmsUserMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            smbmsUserMapper.deleteByIds(convertList(diffList.get(2), SmbmsUserDO::getId));
        }
    }

    private void deleteSmbmsUserBySmbmsRoleId(Long smbmsRoleId) {
        smbmsUserMapper.deleteBySmbmsRoleId(smbmsRoleId);
    }

    private void deleteSmbmsUserBySmbmsRoleIds(List<Long> smbmsRoleIds) {
        smbmsUserMapper.deleteBySmbmsRoleIds(smbmsRoleIds);
    }

}