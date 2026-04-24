package com.xxx.community.module.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityAuditVO {

    private Long id;

    private String title;

    private String content;

    private String coverImg;

    private String location;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer maxPeople;

    private Long creatorId;

    private String creatorNickname;

    private String creatorPhone;

    private Long categoryId;

    private String categoryName;

    private Integer status;

    private Integer auditStatus;

    private String auditRemark;

    private Long auditorId;

    private String auditorNickname;

    private LocalDateTime auditTime;

    private LocalDateTime createTime;
}
