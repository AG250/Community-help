package com.xxx.community.module.activity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "活动发布DTO")
public class ActivityPublishDTO {

    @Schema(description = "活动标题")
    @NotBlank(message = "活动标题不能为空")
    private String title;

    @Schema(description = "活动内容")
    @NotBlank(message = "活动内容不能为空")
    private String content;

    @Schema(description = "封面图片URL")
    private String coverImg;

    @Schema(description = "活动地点")
    @NotBlank(message = "活动地点不能为空")
    private String location;

    @Schema(description = "活动开始时间")
    @NotNull(message = "活动开始时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "活动结束时间")
    @NotNull(message = "活动结束时间不能为空")
    private LocalDateTime endTime;

    @Schema(description = "最大参与人数")
    @NotNull(message = "最大参与人数不能为空")
    private Integer maxPeople;

    @Schema(description = "分类ID")
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;
}
