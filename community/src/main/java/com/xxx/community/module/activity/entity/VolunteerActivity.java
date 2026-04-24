package com.xxx.community.module.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("volunteer_activity")
public class VolunteerActivity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    private String coverImg;

    private String location;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer maxPeople;

    private Long creatorId;

    private Long categoryId;

    private Integer status;

    private Integer auditStatus;

    private String auditRemark;

    private Long auditorId;

    private LocalDateTime auditTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
