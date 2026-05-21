package com.voicemap.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.voicemap.entity.Sound;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface SoundMapper extends BaseMapper<Sound> {

    /**
     * 使用 MySQL 经度+纬度范围查询区域内的声音
     */
    @Select("""
            <script>
            SELECT s.*, u.nickname AS user_nickname, u.avatar_url AS user_avatar_url
            FROM sounds s
            LEFT JOIN users u ON s.user_id = u.id
            WHERE s.deleted_at IS NULL
              AND s.audit_status = 'approved'
              AND s.is_private = 0
              AND s.lng BETWEEN #{minLng} AND #{maxLng}
              AND s.lat BETWEEN #{minLat} AND #{maxLat}
            <if test="emotionTag != null and emotionTag != ''">
              AND s.emotion_tag = #{emotionTag}
            </if>
            ORDER BY s.recorded_at DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<Sound> selectSoundsInArea(
            @Param("minLng") BigDecimal minLng,
            @Param("minLat") BigDecimal minLat,
            @Param("maxLng") BigDecimal maxLng,
            @Param("maxLat") BigDecimal maxLat,
            @Param("emotionTag") String emotionTag,
            @Param("size") int size,
            @Param("offset") int offset
    );

    /**
     * 时光机：按时间范围筛选区域内的声音
     */
    @Select("""
            <script>
            SELECT s.*, u.nickname AS user_nickname, u.avatar_url AS user_avatar_url
            FROM sounds s
            LEFT JOIN users u ON s.user_id = u.id
            WHERE s.deleted_at IS NULL
              AND s.audit_status = 'approved'
              AND s.is_private = 0
              AND s.lng BETWEEN #{minLng} AND #{maxLng}
              AND s.lat BETWEEN #{minLat} AND #{maxLat}
              AND s.recorded_at BETWEEN #{from} AND #{to}
            ORDER BY s.recorded_at ASC
            </script>
            """)
    List<Sound> selectSoundsByTimeRange(
            @Param("minLng") BigDecimal minLng,
            @Param("minLat") BigDecimal minLat,
            @Param("maxLng") BigDecimal maxLng,
            @Param("maxLat") BigDecimal maxLat,
            @Param("from") String from,
            @Param("to") String to
    );
}
