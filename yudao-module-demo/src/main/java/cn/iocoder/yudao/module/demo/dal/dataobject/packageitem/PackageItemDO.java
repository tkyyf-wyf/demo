package cn.iocoder.yudao.module.demo.dal.dataobject.packageitem;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 通信-套餐资费项 DO
 *
 * @author 芋道源码
 */
@TableName("cm_package_item")
@KeySequence("cm_package_item_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageItemDO extends BaseDO {

    /**
     * 资费项ID
     */
    @TableId
    private Long itemId;
    /**
     * 关联套餐ID
     */
    private Long packageId;
    /**
     * 资费类型 1=流量 2=通话 3=短信 4=宽带
     */
    private String itemType;
    /**
     * 资费数值 如30G、100分钟
     */
    private String itemValue;
    /**
     * 单位 G/分钟/条
     */
    private String itemUnit;
    /**
     * 是否限量 0=限量 1=不限量
     */
    private String isLimit;
    /**
     * 部门ID
     */
    private Long deptId;
    /**
     * 创建人ID
     */
    private Long userId;

}