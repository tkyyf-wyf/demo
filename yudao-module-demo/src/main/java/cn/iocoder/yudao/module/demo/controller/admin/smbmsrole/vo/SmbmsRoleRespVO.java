package cn.iocoder.yudao.module.demo.controller.admin.smbmsrole.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 供应商角色 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SmbmsRoleRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27083")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "角色编码")
    @ExcelProperty("角色编码")
    private String roleCode;

    @Schema(description = "角色名称", example = "芋艿")
    @ExcelProperty("角色名称")
    private String roleName;

}