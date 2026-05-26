package cn.iocoder.yudao.module.demo.framework.datapermission.config;

import cn.iocoder.yudao.framework.datapermission.core.rule.dept.DeptDataPermissionRule;
import cn.iocoder.yudao.framework.datapermission.core.rule.dept.DeptDataPermissionRuleCustomizer;
import cn.iocoder.yudao.module.demo.dal.dataobject.category.CategoryDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.group.DemoGroupDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.pkg.PackageDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.packageitem.PackageItemDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsrole.SmbmsRoleDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsuser.SmbmsUserDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.student.StudentDO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * demo 模块的数据权限配置
 *
 * 通过 {@link DeptDataPermissionRuleCustomizer} 告诉框架：
 * 哪些表需要数据权限过滤，分别使用哪个字段做部门过滤、哪个字段做用户过滤。
 *
 * 工作原理：
 * 1. 框架在查询时，会自动拦截这些表的 SQL
 * 2. 根据当前登录用户的角色数据权限配置（全部/本部门/本部门及子部门/自定义/仅本人），
 *    在 WHERE 条件中自动拼接 dept_id = ? 或 user_id = ? 过滤条件
 *
 * @author 芋道源码
 */
@Configuration(proxyBeanMethods = false)
public class DemoDataPermissionConfiguration {

    /**
     * 注册 demo 模块的数据权限规则
     *
     * 每个需要数据权限的 DO 实体类，通过 rule.addDeptColumn / rule.addUserColumn 注册。
     * <ul>
     *   <li>addDeptColumn：告诉框架该表用哪个字段做部门级过滤（默认列名 "dept_id"）</li>
     *   <li>addUserColumn：告诉框架该表用哪个字段做"仅本人"过滤（默认列名 "user_id"）</li>
     * </ul>
     */
    @Bean
    public DeptDataPermissionRuleCustomizer demoDeptDataPermissionRuleCustomizer() {
        return rule -> {
            // ==================== 部门级过滤（WHERE dept_id = ?） ====================
            rule.addDeptColumn(DemoGroupDO.class);  // demo_group 表
            rule.addDeptColumn(StudentDO.class);    // demo_student 表
            rule.addDeptColumn(CategoryDO.class);   // demo_category 表
            rule.addDeptColumn(SmbmsRoleDO.class);  // demo_smbms_role 表
            rule.addDeptColumn(SmbmsUserDO.class);  // demo_smbms_user 表
            rule.addDeptColumn(PackageDO.class);    // cm_package 表
            rule.addDeptColumn(PackageItemDO.class); // cm_package_item 表

            // ==================== 用户级过滤（WHERE user_id = ?） ====================
            // 仅当角色数据权限选"仅本人数据"时生效
            rule.addUserColumn(DemoGroupDO.class);  // demo_group 表
            rule.addUserColumn(StudentDO.class);    // demo_student 表
            rule.addUserColumn(CategoryDO.class);   // demo_category 表
            rule.addUserColumn(SmbmsRoleDO.class);  // demo_smbms_role 表
            rule.addUserColumn(SmbmsUserDO.class);  // demo_smbms_user 表
            rule.addUserColumn(PackageDO.class);    // cm_package 表
            rule.addUserColumn(PackageItemDO.class); // cm_package_item 表
        };
    }

}
