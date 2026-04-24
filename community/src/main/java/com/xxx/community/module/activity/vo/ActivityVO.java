package com.xxx.community.module.activity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "活动详情VO")
public class ActivityVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "活动ID")
    private Long id;

    @Schema(description = "活动标题")
    private String title;

    @Schema(description = "活动内容")
    private String content;

    @Schema(description = "封面图片URL")
    private String coverImg;

    @Schema(description = "活动地点")
    private String location;

    @Schema(description = "活动开始时间")
    private LocalDateTime startTime;

    @Schema(description = "活动结束时间")
    private LocalDateTime endTime;

    @Schema(description = "最大参与人数")
    private Integer maxPeople;

    @Schema(description = "创建者ID")
    private Long creatorId;

    @Schema(description = "创建者昵称")
    private String creatorNickname;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "活动状态：0招募中 1进行中 2已结束")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "当前报名人数")
    private Integer signupCount;

    @Schema(description = "是否已报名")
    private Boolean isSignedUp;

    public void setSignedUp(Boolean isSignedUp) {
        this.isSignedUp = isSignedUp;
    }

    public Boolean getSignedUp() {
        return isSignedUp;
    }
}
