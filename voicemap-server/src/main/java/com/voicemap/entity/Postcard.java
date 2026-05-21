package com.voicemap.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("postcards")
public class Postcard implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long soundId;

    /** 分享短码（唯一） */
    private String shareCode;

    /** 明信片图片 URL */
    private String imageUrl;

    /** 海报图 URL（含二维码） */
    private String posterUrl;

    /** 寄语文字 */
    private String textContent;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
