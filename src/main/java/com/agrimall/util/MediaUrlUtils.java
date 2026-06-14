package com.agrimall.util;

import org.springframework.util.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 识别 {@code /api/media/asset/{id}} 及带域名前缀的绝对 URL。
 */
public final class MediaUrlUtils {

    private static final Pattern ASSET_PATH = Pattern.compile("/api/media/asset/(\\d+)");

    private MediaUrlUtils() {
    }

    public static String publicAssetUrl(long assetId) {
        return "/api/media/asset/" + assetId;
    }

    /**
     * 从上传返回路径或历史相对路径中解析资源 id；无法解析则返回 null。
     */
    public static Long tryParseAssetId(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String s = raw.trim();
        int q = s.indexOf('?');
        if (q >= 0) {
            s = s.substring(0, q);
        }
        Matcher m = ASSET_PATH.matcher(s);
        if (m.find()) {
            return Long.parseLong(m.group(1));
        }
        int idx = s.indexOf("/api/media/asset/");
        if (idx >= 0) {
            String tail = s.substring(idx + "/api/media/asset/".length());
            int slash = tail.indexOf('/');
            String num = slash >= 0 ? tail.substring(0, slash) : tail;
            if (num.matches("\\d+")) {
                return Long.parseLong(num);
            }
        }
        return null;
    }
}
