package cn.iocoder.yudao.module.demo.controller.admin.pkg.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 通信-套餐信息分页 Request VO")
@Data
public class PackagePageReqVO extends PageParam {

    @Schema(description = "套餐名称", example = "王五")
    private String packageName;

    @Schema(description = "套餐月费", example = "2092")
    private BigDecimal packagePrice;

    @Schema(description = "运营商 1=移动 2=联通 3=电信")
    private String operator;

    @Schema(description = "状态 0=在售 1=下架 2=停售", example = "2")
    private String status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}