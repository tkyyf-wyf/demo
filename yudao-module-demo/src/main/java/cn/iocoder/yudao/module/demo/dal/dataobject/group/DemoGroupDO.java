package cn.iocoder.yudao.module.demo.dal.dataobject.group;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * ============================================================
 * 【数据对象】Data Object — 数据库表 demo_group 的 Java 映射
 * ============================================================
 *
 * 这是 Java 代码与数据库之间的数据载体，一条记录 = 一个 DO 实例。
 *
 * ┌─────────────────┐     MyBatis Plus      ┌──────────────────┐
 * │  demo_group 表   │ ←──────────────────→  │  DemoGroupDO     │
 * │  (数据库)        │    自动映射字段        │  (Java 对象)      │
 * └─────────────────┘                       └──────────────────┘
 *
 * 继承链：
 *   DemoGroupDO extends BaseDO
 *     → BaseDO 提供：createTime, updateTime, creator, updater, deleted
 *     → 这些字段由框架自动填充，不需要手动设置
 *
 * 关键注解：
 *   @TableName("demo_group")  → 映射到数据库表
 *   @TableId                  → 主键字段
 *   @TableLogic (在 BaseDO)    → 逻辑删除（deleted = 0/1）
 *   @TableField(fill = ...)   → 自动填充（在 BaseDO）
 */
@TableName("demo_group")
@KeySequence("demo_group_seq") // Oracle/PostgreSQL 等数据库需要序列
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemoGroupDO extends BaseDO { // ← 继承 BaseDO，获得通用字段

    @TableId // 标记为主键，数据库自增
    private Long id;
    /**
     * 名字
     */
    private String name;
    /**
     * 描述
     */
    private String description;
    /**
     * 状态（枚举值，如 1=开启, 2=关闭）
     */
    private Integer status;

    // ===== 数据权限字段（必须！）=====
    // 这两个字段用于实现"用户只能看自己部门/自己创建的数据"
    // 数据库表中为 NOT NULL，新增时必须填充值
    // 查询时框架自动在 WHERE 中拼接 dept_id = ? 或 user_id = ?

    /** 部门ID — 用于部门级别数据权限过滤 */
    @TableField(value = "dept_id")
    private Long deptId;
    /** 创建者ID — 用于"仅本人数据"权限过滤 */
    @TableField(value = "user_id")
    private Long userId;

    // ===== 以下字段继承自 BaseDO，不需要在此定义 =====
    // LocalDateTime createTime;   // 创建时间 → 插入时自动填充
    // LocalDateTime updateTime;   // 更新时间 → 更新时自动填充
    // String creator;             // 创建者   → 插入时自动填充
    // String updater;             // 更新者   → 更新时自动填充
    // Boolean deleted;            // 是否删除 → @TableLogic 自动拼接 WHERE deleted=0
}
