package com.xxx.community.module.user.vo;

import lombok.Data;

@Data
public class UserStatsVO {
    private Long postCount;
    private Long commentCount;
    private Long likeCount;
    private Long activityCount;
}
