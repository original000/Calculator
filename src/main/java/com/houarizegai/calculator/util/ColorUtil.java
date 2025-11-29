package com.houarizegai.calculator.util;

import java.awt.*;
import java.util.Optional;

public class ColorUtil {

    private ColorUtil() {
        throw new AssertionError("Constructor is not allowed");
    }

    public static Color hex2Color(String colorHex) {
        try {
            // Java's Color.decode can handle hex strings with # prefix
            return Color.decode(colorHex);
        } catch (Exception e) {
            // Fallback to default color if parsing fails
            return Color.BLACK;
        }
    }
}
