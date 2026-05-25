package cn.iocoder.yudao.module.demo.dal.mysql.group;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.demo.dal.dataobject.group.DemoGroupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.demo.controller.admin.group.vo.*;

/**
 * 用户组 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DemoGroupMapper extends BaseMapperX<DemoGroupDO> {

    default PageResult<DemoGroupDO> selectPage(DemoGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DemoGroupDO>()
                .likeIfPresent(DemoGroupDO::getName, reqVO.getName())
                .likeIfPresent(DemoGroupDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DemoGroupDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(DemoGroupDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DemoGroupDO::getId));
    }

}