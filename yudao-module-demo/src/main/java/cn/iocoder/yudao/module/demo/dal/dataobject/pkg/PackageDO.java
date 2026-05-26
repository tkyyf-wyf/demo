package cn.iocoder.yudao.module.demo.dal.dataobject.pkg;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 通信-套餐信息 DO
 *
 * @author 芋道源码
 */
@TableName("cm_package")
@KeySequence("cm_package_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageDO extends BaseDO {

    /**
     * 套餐ID
     */
    @TableId
    private Long packageId;
    /**
     * 套餐名称
     */
    private String packageName;
    /**
     * 套餐月费
     */
    private BigDecimal packagePrice;
    /**
     * 运营商 1=移动 2=联通 3=电信
     */
    private String operator;
    /**
     * 状态 0=在售 1=下架 2=停售
     */
    private String status;
    /**
     * 部门ID
     */
    private Long deptId;
    /**
     * 创建人ID
     */
    private Long userId;


}