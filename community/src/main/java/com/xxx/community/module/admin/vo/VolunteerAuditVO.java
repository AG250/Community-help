package com.xxx.community.module.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VolunteerAuditVO {

    private Long id;

    private String username;

    private String nickname;

    private String realName;

    private String phone;

    private String avatarUrl;

    private String idCard;

    private Integer volunteerStatus;

    private LocalDateTime volunteerApplyTime;

    private LocalDateTime createdAt;
}
