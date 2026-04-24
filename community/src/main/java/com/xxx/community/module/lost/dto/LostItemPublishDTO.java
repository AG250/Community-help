package com.xxx.community.module.lost.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "失物招领发布DTO")
public class LostItemPublishDTO {

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    private String title;

    @Schema(description = "描述")
    @NotBlank(message = "描述不能为空")
    private String description;

    @Schema(description = "图片URL")
    private String image;

    @Schema(description = "丢失/拾到地点")
    @NotBlank(message = "地点不能为空")
    private String location;

    @Schema(description = "类型：0丢失 1拾到")
    @NotNull(message = "类型不能为空")
    private Integer type;

    @Schema(description = "联系电话")
    @NotBlank(message = "联系电话不能为空")
    private String phone;

    @Schema(description = "其他联系方式")
    private String contact;
}
