package cn.iocoder.yudao.module.demo.controller.admin.pkg.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 通信-套餐信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class PackageRespVO {

    @Schema(description = "套餐ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18197")
    @ExcelProperty("套餐ID")
    private Long packageId;

    @Schema(description = "套餐名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("套餐名称")
    private String packageName;

    @Schema(description = "套餐月费", requiredMode = Schema.RequiredMode.REQUIRED, example = "2092")
    @ExcelProperty("套餐月费")
    private BigDecimal packagePrice;

    @Schema(description = "运营商 1=移动 2=联通 3=电信", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("运营商 1=移动 2=联通 3=电信")
    private String operator;

    @Schema(description = "状态 0=在售 1=下架 2=停售", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态 0=在售 1=下架 2=停售")
    private String status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}