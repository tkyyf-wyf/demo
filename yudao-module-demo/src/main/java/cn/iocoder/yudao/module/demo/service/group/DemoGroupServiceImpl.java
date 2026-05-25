package cn.iocoder.yudao.module.demo.service.group;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.demo.controller.admin.group.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.group.DemoGroupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.demo.dal.mysql.group.DemoGroupMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserDeptId;
import static cn.iocoder.yudao.module.demo.enums.ErrorCodeConstants.*;

/**
 * 用户组 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class DemoGroupServiceImpl implements DemoGroupService {

    @Resource
    private DemoGroupMapper groupMapper;

    @Override
    public Long createGroup(DemoGroupSaveReqVO createReqVO) {
        // 插入
        DemoGroupDO group = BeanUtils.toBean(createReqVO, DemoGroupDO.class);
        // 填充数据权限字段：记录创建人的部门ID和用户ID，用于数据权限过滤
        group.setUserId(getLoginUserId());
        group.setDeptId(getLoginUserDeptId());
        groupMapper.insert(group);

        // 返回
        return group.getId();
    }

    @Override
    public void updateGroup(DemoGroupSaveReqVO updateReqVO) {
        // 校验存在
        validateGroupExists(updateReqVO.getId());
        // 更新
        DemoGroupDO updateObj = BeanUtils.toBean(updateReqVO, DemoGroupDO.class);
        groupMapper.updateById(updateObj);
    }

    @Override
    public void deleteGroup(Long id) {
        // 校验存在
        validateGroupExists(id);
        // 删除
        groupMapper.deleteById(id);
    }

    @Override
        public void deleteGroupListByIds(List<Long> ids) {
        // 删除
        groupMapper.deleteByIds(ids);
        }


    private void validateGroupExists(Long id) {
        if (groupMapper.selectById(id) == null) {
            throw exception(GROUP_NOT_EXISTS);
        }
    }

    @Override
    public DemoGroupDO getGroup(Long id) {
        return groupMapper.selectById(id);
    }

    @Override
    public PageResult<DemoGroupDO> getGroupPage(DemoGroupPageReqVO pageReqVO) {
        return groupMapper.selectPage(pageReqVO);
    }

}