package com.voicemap.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sounds")
public class Sound implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 经度 */
    private BigDecimal lng;

    /** 纬度 */
    private BigDecimal lat;

    /** 情绪标签：happy/calm/sad/energetic/nostalgic */
    private String emotionTag;

    /** 天气：sunny/cloudy/rainy/snowy */
    private String weather;

    /** 描述文字 */
    private String description;

    /** 音频文件 COS URL */
    private String audioUrl;

    /** 波形数据 JSON URL */
    private String waveformUrl;

    /** 时长（秒） */
    private BigDecimal duration;

    /** 分贝值 */
    private BigDecimal decibel;

    /** 是否私密：0-公开 1-私密 */
    private Integer isPrivate;

    /** 审核状态：pending/approved/rejected */
    private String auditStatus;

    /** 是否种子数据 */
    private Integer isSeed;

    /** 实际录制时间 */
    private LocalDateTime recordedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private LocalDateTime deletedAt;

    // ========== 关联查询字段（非数据库字段） ==========

    @TableField(exist = false)
    private String userNickname;

    @TableField(exist = false)
    private String userAvatarUrl;
}
