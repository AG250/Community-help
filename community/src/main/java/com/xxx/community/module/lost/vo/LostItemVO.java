package com.xxx.community.module.lost.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "失物招领VO")
public class LostItemVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "失物ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "图片URL")
    private String image;

    @Schema(description = "丢失/拾到地点")
    private String location;

    @Schema(description = "类型：0丢失 1拾到")
    private Integer type;

    @Schema(description = "状态：0待认领 1已认领 2已过期")
    private Integer status;

    @Schema(description = "发布者ID")
    private Long userId;

    @Schema(description = "发布者昵称")
    private String userNickname;

    @Schema(description = "认领者ID")
    private Long claimerId;

    @Schema(description = "认领者昵称")
    private String claimerNickname;

    @Schema(description = "当前用户是否已认领")
    private Boolean isClaimedByMe;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "其他联系方式")
    private String contact;

    @Schema(description = "发布时间")
    private LocalDateTime createTime;
}
