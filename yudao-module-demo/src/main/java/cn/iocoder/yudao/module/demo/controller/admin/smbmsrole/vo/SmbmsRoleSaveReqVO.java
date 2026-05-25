package cn.iocoder.yudao.module.demo.controller.admin.smbmsrole.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.smbmsuser.SmbmsUserDO;

@Schema(description = "管理后台 - 供应商角色新增/修改 Request VO")
@Data
public class SmbmsRoleSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27083")
    private Long id;

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "角色名称", example = "芋艿")
    private String roleName;

    @Schema(description = "角色关联用户列表")
    private List<SmbmsUserDO> smbmsUsers;

}