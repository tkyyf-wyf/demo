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
 * ============================================================
 * 【数据流 - 业务层】DemoGroup Service 实现
 * ============================================================
 *
 * 职责：业务逻辑处理、数据转换（VO ↔ DO）、事务管理
 *
 * 关键数据变换：DemoGroupSaveReqVO → DemoGroupDO → 数据库
 *
 *                 Controller 传入                  Controller 传入
 *                      │                               │
 *            DemoGroupSaveReqVO              DemoGroupPageReqVO
 *            {name, desc, status}            {pageNo, pageSize, name}
 *                      │                               │
 *                      ↓                               ↓
 *              BeanUtils.toBean()             直接传给 Mapper
 *                      │                               │
 *                      ↓                               ↓
 *                DemoGroupDO                  PageResult<DemoGroupDO>
 *            + userId (从登录态取)             {total, list}
 *            + deptId (从登录态取)
 *                      │
 *                      ↓
 *               Mapper.insert()
 *               → 数据库 demo_group 表
 */
@Service
@Validated
public class DemoGroupServiceImpl implements DemoGroupService {

    @Resource
    private DemoGroupMapper groupMapper;

    // ==================== 新增：核心数据变换 ====================

    /**
     * 【新增流程 — 数据如何从 VO 变成数据库记录】
     *
     * ① 前端 JSON → DemoGroupSaveReqVO（Controller 已反序列化好）
     *    {"name": "测试组", "description": "描述", "status": 1}
     *
     * ② BeanUtils.toBean(createReqVO, DemoGroupDO.class)
     *    底层是 Hutool 的 BeanUtil.toBean()，按字段名匹配复制：
     *      createReqVO.name        → group.name        = "测试组"
     *      createReqVO.description → group.description = "描述"
     *      createReqVO.status      → group.status      = 1
     *    createReqVO 没有的字段（如 id），DO 中为 null
     *
     * ③ group.setUserId(getLoginUserId())
     *    从 Spring Security 的 SecurityContext 中获取当前登录用户 ID
     *    用户的登录信息存储在 Redis 中，TokenAuthenticationFilter 每次请求会从
     *    HTTP Header 的 Authorization 中取 token，然后从 Redis 读取用户信息
     *    写入 ThreadLocal（SecurityFrameworkUtils 内部通过 SecurityContextHolder）
     *
     * ④ group.setDeptId(getLoginUserDeptId())
     *    同上，获取当前登录用户所属部门 ID
     *    用于后续数据权限过滤（用户只能看自己部门的数据）
     *
     * ⑤ groupMapper.insert(group)
     *    MyBatis Plus 执行 INSERT SQL
     *    【框架自动填充】createTime、updateTime、creator、updater 由 MetaObjectHandler 填充
     *    【框架自动设置】deleted = 0（逻辑删除标记）
     *    数据库自增主键 → group.id 被回填
     *
     * ⑥ 返回 group.id（自增主键）→ Controller → CommonResult<Long> → 前端
     */
    @Override
    public Long createGroup(DemoGroupSaveReqVO createReqVO) {
        // ===== VO → DO：属性拷贝 =====
        // 将前端传来的 VO 对象，转换为数据库实体 DO 对象
        DemoGroupDO group = BeanUtils.toBean(createReqVO, DemoGroupDO.class);

        // ===== 填充数据权限字段（必须！）=====
        // 如果不设置这两个字段，dept_id 和 user_id 在表中为 NOT NULL，会抛异常：
        // "Field 'dept_id' doesn't have a default value"
        group.setUserId(getLoginUserId());    // 当前登录用户的 ID
        group.setDeptId(getLoginUserDeptId()); // 当前登录用户所属部门 ID

        // ===== DO → 数据库 =====
        // insert 方法来自 BaseMapperX → MyBatis Plus 的 BaseMapper
        // 执行后，数据库自增 ID 会自动回填到 group.id
        groupMapper.insert(group);

        // ===== 返回自增 ID =====
        return group.getId();
    }

    // ==================== 更新 ====================

    /**
     * 更新流程：
     * ① validateGroupExists() — 查数据库确认记录存在（不存在抛异常）
     * ② BeanUtils.toBean() — VO → DO
     * ③ updateById() — MyBatis Plus 的 BaseMapper 方法，按 id 更新
     *    只更新非 null 字段（动态 SQL），createTime 不会被更新
     *    【框架自动】updateTime 被 MetaObjectHandler 更新为当前时间
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGroup(DemoGroupSaveReqVO updateReqVO) {
        // 校验存在（不存在则抛 GROUP_NOT_EXISTS 异常，异常信息来自 ErrorCodeConstants）
        validateGroupExists(updateReqVO.getId());
        // VO → DO 转换
        DemoGroupDO updateObj = BeanUtils.toBean(updateReqVO, DemoGroupDO.class);
        // 按 id 更新（动态 SQL，只更新非 null 字段）
        groupMapper.updateById(updateObj);
    }

    // ==================== 删除 ====================

    /**
     * 删除流程：
     * ① 校验存在
     * ② deleteById(id) — 【逻辑删除】只将 deleted 字段设为 1，不真正删除记录
     *    这是 MyBatis Plus 的 @TableLogic 注解在起作用
     *    所有查询会自动加 WHERE deleted = 0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(Long id) {
        validateGroupExists(id);
        groupMapper.deleteById(id); // 逻辑删除，非物理删除
    }

    /**
     * 批量删除：
     * deleteByIds(ids) — 批量逻辑删除，底层执行：
     * UPDATE demo_group SET deleted = 1 WHERE id IN (?, ?, ?)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroupListByIds(List<Long> ids) {
        groupMapper.deleteByIds(ids);
    }

    /**
     * 校验记录是否存在，不存在则抛出业务异常。
     * 异常会被全局异常处理器（GlobalExceptionHandler）捕获，
     * 返回标准的 CommonResult 错误响应给前端。
     */
    private void validateGroupExists(Long id) {
        if (groupMapper.selectById(id) == null) {
            throw exception(GROUP_NOT_EXISTS); // GROUP_NOT_EXISTS 定义在 ErrorCodeConstants 中
        }
    }

    // ==================== 查询 ====================

    /**
     * 按 ID 查询单条记录。
     * 直接返回 DemoGroupDO（含所有数据库字段），
     * 调用方（Controller）负责将 DO 转为 RespVO 返回给前端。
     */
    @Override
    public DemoGroupDO getGroup(Long id) {
        return groupMapper.selectById(id);
    }

    /**
     * 分页查询。
     * Service 层不额外处理，直接委托给 Mapper，
     * Mapper 内部使用 LambdaQueryWrapperX 构建动态条件。
     * 框架自动加持：逻辑删除过滤 + 数据权限过滤。
     */
    @Override
    public PageResult<DemoGroupDO> getGroupPage(DemoGroupPageReqVO pageReqVO) {
        return groupMapper.selectPage(pageReqVO);
    }

}
