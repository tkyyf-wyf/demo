package cn.iocoder.yudao.module.demo.dal.mysql.group;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.demo.dal.dataobject.group.DemoGroupDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.demo.controller.admin.group.vo.*;

/**
 * ============================================================
 * 【数据访问层】DemoGroup Mapper — Java 与 SQL 之间的桥梁
 * ============================================================
 *
 * 继承链：
 *   DemoGroupMapper extends BaseMapperX<DemoGroupDO>
 *     → BaseMapperX<T> extends MPJBaseMapper<T> (MyBatis Plus Join)
 *       → MPJBaseMapper<T> extends BaseMapper<T> (MyBatis Plus)
 *
 * BaseMapperX 提供的方法（继承自 MyBatis Plus）：
 *   insert(T)         → INSERT INTO demo_group (...) VALUES (...)
 *   updateById(T)     → UPDATE demo_group SET ... WHERE id=?
 *   deleteById(Long)  → UPDATE demo_group SET deleted=1 WHERE id=?（逻辑删除）
 *   deleteByIds(List)  → UPDATE demo_group SET deleted=1 WHERE id IN (...)
 *   selectById(Long)  → SELECT * FROM demo_group WHERE id=? AND deleted=0
 *   selectList(...)   → SELECT * FROM demo_group WHERE ... AND deleted=0
 *
 * 本类的 default 方法会自动被 MyBatis 识别为 SQL 映射。
 *
 * ============================================================
 * 【关键】分页查询时数据权限如何生效
 * ============================================================
 *
 * 当调用 selectPage(reqVO, wrapper) 时，框架自动介入：
 *
 * ① MyBatis Plus 执行分页查询前
 * ② 数据权限拦截器（DeptDataPermissionRule）检查 DemoDataPermissionConfiguration 中的配置
 * ③ 发现 DemoGroupDO 注册了 addDeptColumn 和 addUserColumn
 * ④ 根据当前用户的角色数据权限范围，自动在 SQL 中拼接：
 *    - 本部门数据权限：   WHERE dept_id = 当前用户部门ID
 *    - 本部门及子部门：   WHERE dept_id IN (当前部门ID, 子部门ID1, ...)
 *    - 自定义数据权限：   WHERE dept_id IN (配置的部门ID列表)
 *    - 仅本人数据权限：   WHERE user_id = 当前用户ID
 *    - 全部数据权限：     不拼接额外条件
 *
 * 整个过程对业务代码透明，Service 和 Mapper 层无需感知。
 */
@Mapper // ← MyBatis 的注解，Spring 会扫描并生成代理实现
public interface DemoGroupMapper extends BaseMapperX<DemoGroupDO> {

    /**
     * 分页查询 — 动态构建 WHERE 条件
     *
     * 数据追踪（以分页查询为例）：
     *
     * ① 前端参数：?pageNo=1&pageSize=10&name=测试&status=1
     *    → DemoGroupPageReqVO {pageNo=1, pageSize=10, name="测试", status=1}
     *
     * ② selectPage(reqVO, new LambdaQueryWrapperX<DemoGroupDO>()...) 被调用
     *    BaseMapperX.selectPage() 内部：
     *      a. 用 PageParam 构建 MyBatis Plus 的 IPage 对象（pageNo, pageSize）
     *      b. 调用 MyBatis Plus 的 selectPage(mpPage, wrapper)
     *      c. MyBatis Plus 先执行 COUNT 查询：
     *         SELECT COUNT(*) FROM demo_group
     *         WHERE name LIKE '%测试%'
     *           AND status = 1
     *           AND deleted = 0          ← 框架自动（@TableLogic）
     *           AND dept_id = ?          ← 框架自动（数据权限）
     *      d. 再执行数据查询：
     *         SELECT * FROM demo_group
     *         WHERE name LIKE '%测试%'
     *           AND status = 1
     *           AND deleted = 0
     *           AND dept_id = ?
     *         ORDER BY id DESC
     *         LIMIT 10 OFFSET 0
     *      e. 返回 IPage 对象 → 转为 PageResult<DemoGroupDO>
     *
     * ③ LambdaQueryWrapperX 的 ifPresent 方法：
     *    只有 reqVO 的字段不为 null 时，才拼接对应的 WHERE 条件
     *      reqVO.getName() = "测试" (不为空) → 拼接 like
     *      reqVO.getDescription() = null     → 不拼接
     *      reqVO.getStatus() = 1   (不为空) → 拼接 eq
     *      reqVO.getCreateTime() = null      → 不拼接
     */
    default PageResult<DemoGroupDO> selectPage(DemoGroupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DemoGroupDO>()
                // likeIfPresent：如果前端传了 name 参数，则拼接 WHERE name LIKE CONCAT('%', ?, '%')
                .likeIfPresent(DemoGroupDO::getName, reqVO.getName())
                // likeIfPresent：如果前端传了 description 参数，则拼接 WHERE description LIKE CONCAT('%', ?, '%')
                .likeIfPresent(DemoGroupDO::getDescription, reqVO.getDescription())
                // eqIfPresent：如果前端传了 status 参数，则拼接 WHERE status = ?
                .eqIfPresent(DemoGroupDO::getStatus, reqVO.getStatus())
                // betweenIfPresent：如果前端传了 createTime 数组（两个元素），则拼接 WHERE create_time BETWEEN ? AND ?
                .betweenIfPresent(DemoGroupDO::getCreateTime, reqVO.getCreateTime())
                // 按 id 降序排列（最新的在前）
                .orderByDesc(DemoGroupDO::getId));
    }

}
