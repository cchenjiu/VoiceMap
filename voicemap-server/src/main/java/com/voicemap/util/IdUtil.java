package com.voicemap.util;

import java.util.UUID;

/**
 * ID 生成工具
 */
public class IdUtil {

    private static final String SHARE_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    /**
     * 生成 8 位分享短码
     */
    public static String generateShareCode() {
        UUID uuid = UUID.randomUUID();
        long mostSigBits = uuid.getMostSignificantBits();
        long leastSigBits = uuid.getLeastSignificantBits();
        long combined = mostSigBits ^ leastSigBits;
        if (combined < 0) combined = -combined;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            int index = (int) (combined % SHARE_CODE_CHARS.length());
            sb.append(SHARE_CODE_CHARS.charAt(index));
            combined /= SHARE_CODE_CHARS.length();
        }
        return sb.toString();
    }
}
