package com.agrimall.util;

import java.util.Base64;

/**
 * 1×1 透明 PNG，演示数据与占位用（体积小、合法图片）。
 */
public final class DemoImageBytes {

    private static final String TINY_PNG_B64 =
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==";

    public static final byte[] PNG_BYTES = Base64.getDecoder().decode(TINY_PNG_B64);

    private DemoImageBytes() {
    }
}
