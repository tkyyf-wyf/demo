package cn.iocoder.yudao.module.demo.controller.admin.group.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * ============================================================
 * 【数据对象】分页查询 请求 VO
 * ============================================================
 *
 * 前端发送的分页请求：
 *   GET /admin-api/demo/group/page?pageNo=1&pageSize=10&name=测试&status=1
 *
 * Spring MVC 将 URL query string 参数反序列化为本对象：
 *   pageNo=1    → setPageNo(1)      ← 继承自 PageParam（默认 pageNo=1, pageSize=10）
 *   pageSize=10 → setPageSize(10)
 *   name=测试   → setName("测试")    ← 本类定义的筛选字段
 *   status=1    → setStatus(1)      ← 本类定义的筛选字段
 *
 * 本对象一路传递到 Mapper，用于动态构建 WHERE 条件。
 */
@Schema(description = "管理后台 - 用户组分页 Request VO")
@Data
public class DemoGroupPageReqVO extends PageParam { // ← 继承 PageParam 获得分页能力

    @Schema(description = "名字", example = "芋艿")
    private String name;

    @Schema(description = "描述", example = "随便")
    private String description;

    @Schema(description = "状态", example = "2")
    private Integer status;

    /**
     * 创建时间范围筛选（前端传两个日期，数组长度=2）
     * @DateTimeFormat 将字符串转为 LocalDateTime
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
