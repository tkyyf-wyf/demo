package cn.iocoder.yudao.module.demo.controller.admin.smbmsrole.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 供应商角色分页 Request VO")
@Data
public class SmbmsRolePageReqVO extends PageParam {

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "角色名称", example = "芋艿")
    private String roleName;

}