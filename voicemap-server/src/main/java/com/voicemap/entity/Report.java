package com.voicemap.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("reports")
public class Report implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reporterId;

    private Long soundId;

    /** 举报原因：spam/inappropriate/copyright/other */
    private String reason;

    /** 补充说明 */
    private String description;

    /** 处理状态：pending/reviewing/resolved/rejected */
    private String status;

    /** 管理员备注 */
    private String adminNote;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
