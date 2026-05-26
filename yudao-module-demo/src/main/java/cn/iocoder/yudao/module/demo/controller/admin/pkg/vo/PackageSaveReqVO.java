package cn.iocoder.yudao.module.demo.controller.admin.pkg.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import cn.iocoder.yudao.module.demo.dal.dataobject.packageitem.PackageItemDO;
import com.fasterxml.jackson.annotation.JsonProperty;

@Schema(description = "管理后台 - 通信-套餐信息新增/修改 Request VO")
@Data
public class PackageSaveReqVO {

    @Schema(description = "套餐ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18197")
    private Long packageId;

    @Schema(description = "套餐名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "套餐名称不能为空")
    private String packageName;

    @Schema(description = "套餐月费", requiredMode = Schema.RequiredMode.REQUIRED, example = "2092")
    @NotNull(message = "套餐月费不能为空")
    private BigDecimal packagePrice;

    @Schema(description = "运营商 1=移动 2=联通 3=电信", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "运营商 1=移动 2=联通 3=电信不能为空")
    private String operator;

    @Schema(description = "状态 0=在售 1=下架 2=停售", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "状态 0=在售 1=下架 2=停售不能为空")
    private String status;

    @Schema(description = "通信-套餐资费项列表")
    @JsonProperty("packageitems")
    private List<PackageItemDO> packageItems;

}