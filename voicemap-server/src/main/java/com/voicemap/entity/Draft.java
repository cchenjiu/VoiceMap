package com.voicemap.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("drafts")
public class Draft implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String audioUrl;

    private String emotionTag;

    private String weather;

    private BigDecimal lng;

    private BigDecimal lat;

    private String description;

    private Integer isPrivate;

    private BigDecimal duration;

    private BigDecimal decibel;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
