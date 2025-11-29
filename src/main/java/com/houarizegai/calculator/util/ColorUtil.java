package com.houarizegai.calculator.util;

import java.awt.*;
import java.util.Optional;

public class ColorUtil {

    private ColorUtil() {
        throw new AssertionError("Constructor is not allowed");
    }

    public static Color hex2Color(String colorHex) {
        return Optional.ofNullable(colorHex)
                .map(hex -> {
                    // 移除#前缀（如果存在）
                    String cleanHex = hex.startsWith("#") ? hex.substring(1) : hex;
                    // 确保是有效的6位十六进制颜色代码
                    if (cleanHex.length() != 6) {
                        return Color.BLACK; // 默认颜色
                    }
                    try {
                        return new Color(
                                Integer.valueOf(cleanHex.substring(0, 2), 16),
                                Integer.valueOf(cleanHex.substring(2, 4), 16),
                                Integer.valueOf(cleanHex.substring(4, 6), 16));
                    } catch (NumberFormatException e) {
                        return Color.BLACK; // 解析错误时返回默认颜色
                    }
                })
                .orElse(Color.BLACK);
    }
}
