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
                    // Remove # prefix if present
                    String cleanHex = hex.startsWith("#") ? hex.substring(1) : hex;
                    return new Color(
                            Integer.valueOf(cleanHex.substring(0, 2), 16),
                            Integer.valueOf(cleanHex.substring(2, 4), 16),
                            Integer.valueOf(cleanHex.substring(4, 6), 16));
                })
                .orElse(null);
    }
}
