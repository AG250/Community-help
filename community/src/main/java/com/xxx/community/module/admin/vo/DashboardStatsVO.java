package com.xxx.community.module.admin.vo;

import lombok.Data;

@Data
public class DashboardStatsVO {

    private Long totalUsers;

    private Long totalActivities;

    private Long pendingActivities;

    private Long pendingVolunteers;

    private Long totalPosts;

    private Long totalLostItems;
}
