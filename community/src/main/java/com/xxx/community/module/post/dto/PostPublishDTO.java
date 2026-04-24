package com.xxx.community.module.post.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "帖子发布DTO")
public class PostPublishDTO {

    @Schema(description = "帖子标题")
    @NotBlank(message = "帖子标题不能为空")
    private String title;

    @Schema(description = "帖子内容")
    @NotBlank(message = "帖子内容不能为空")
    private String content;

    @Schema(description = "分类ID")
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    @Schema(description = "封面图片")
    private String coverImage;
}
