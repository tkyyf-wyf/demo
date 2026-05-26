package cn.iocoder.yudao.module.demo.controller.admin.group.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

/**
 * ============================================================
 * 【数据对象】新增/修改 请求 VO（View Object）
 * ============================================================
 *
 * 这是前端 → 后端的第一个数据载体。
 *
 * 前端发送的 JSON：
 *   {"name": "测试组", "description": "描述", "status": 1}
 *
 * Spring MVC 通过 HttpMessageConverter（Jackson）将 JSON 反序列化为本对象：
 *   JSON key "name"        → 调用 setName("测试组")
 *   JSON key "description" → 调用 setDescription("描述")
 *   JSON key "status"      → 调用 setStatus(1)
 *
 * @Schema 注解：生成 Swagger/Knife4j 接口文档
 * @NotEmpty/@NotNull：JSR-303 Bean Validation，@Valid 触发校验
 */
@Schema(description = "管理后台 - 用户组新增/修改 Request VO")
@Data
public class DemoGroupSaveReqVO {

    /**
     * 更新时，前端会传 id；新增时，id 为 null
     * Service 层根据 id 是否为 null 判断是新增还是更新
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10107")
    private Long id;

    @Schema(description = "名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "名字不能为空") // 新增/修改时此字段必填
    private String name;

    @Schema(description = "描述", example = "随便")
    private String description;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
