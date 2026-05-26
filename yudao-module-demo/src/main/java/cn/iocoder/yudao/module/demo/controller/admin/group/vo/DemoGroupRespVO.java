package cn.iocoder.yudao.module.demo.controller.admin.group.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

/**
 * ============================================================
 * 【数据对象】响应 VO — 后端返回给前端的数据格式
 * ============================================================
 *
 * 这是 数据库 → 前端的最后一站数据载体。
 *
 * 数据流向：
 *   DemoGroupDO（数据库实体）→ BeanUtils.toBean() → DemoGroupRespVO（本对象）→ JSON → 前端
 *
 * 关键设计：
 *   DO 有 deptId、userId 等内部字段 → RespVO 没有这些字段 → 不会泄露给前端
 *   DO 有 deleted 逻辑删除标记 → RespVO 不需要 → 过滤掉
 *
 * @ExcelProperty 注解用于导出 Excel 时的列头和数据绑定。
 */
@Schema(description = "管理后台 - 用户组 Response VO")
@Data
@ExcelIgnoreUnannotated // Excel 导出时忽略没有 @ExcelProperty 注解的字段
public class DemoGroupRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10107")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("名字")
    private String name;

    @Schema(description = "描述", example = "随便")
    @ExcelProperty("描述")
    private String description;

    /**
     * 状态字段在 Excel 导出时，会用 DictConvert 将数字转为中文
     * 例如：1 → "开启"，2 → "关闭"（由 common_status 字典定义）
     */
    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status")
    private Integer status;

    @Schema(description = "创建者")
    @ExcelProperty("创建者")
    private String creator;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新者")
    @ExcelProperty("更新者")
    private String updater;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

    // 注意：这里没有 deptId 和 userId 字段
    // 这些是内部使用的数据权限字段，不应暴露给前端
}
