package cn.iocoder.yudao.module.demo.dal.dataobject.category;

import lombok.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 分类 DO
 *
 * @author 芋道源码
 */
@TableName("demo_category")
@KeySequence("demo_category_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 名字
     */
    private String name;
    /**
     * 父级编号
     */
    private Long parentId;
    /**
     * 状态
     *
     * 枚举 {@link TODO status_student_status 对应的类}
     */
    private Integer status;

    /** 部门ID */
    @TableField(value = "dept_id")
    private Long deptId;
    /** 创建者ID */
    @TableField(value = "user_id")
    private Long userId;

}