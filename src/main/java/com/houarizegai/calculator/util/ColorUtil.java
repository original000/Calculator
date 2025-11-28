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
                    
                    // Handle different hex color formats
                    if (cleanHex.length() == 6) {
                        // Standard 6-digit format: RRGGBB
                        return new Color(
                                Integer.valueOf(cleanHex.substring(0, 2), 16),
                                Integer.valueOf(cleanHex.substring(2, 4), 16),
                                Integer.valueOf(cleanHex.substring(4, 6), 16));
                    } else if (cleanHex.length() == 3) {
                        // Short 3-digit format: RGB (duplicate each digit)
                        String r = cleanHex.substring(0, 1) + cleanHex.substring(0, 1);
                        String g = cleanHex.substring(1, 2) + cleanHex.substring(1, 2);
                        String b = cleanHex.substring(2, 3) + cleanHex.substring(2, 3);
                        return new Color(
                                Integer.valueOf(r, 16),
                                Integer.valueOf(g, 16),
                                Integer.valueOf(b, 16));
                    }
                    // Default to white if format is invalid
                    return Color.WHITE;
                })
                .orElse(Color.WHITE);
    }
}
