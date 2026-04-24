package com.xxx.community.module.lost.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("lost_item")
public class LostItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private String image;

    private String location;

    private Integer type;

    private Integer status;

    private Long userId;

    private Long claimerId;

    private String phone;

    private String contact;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
