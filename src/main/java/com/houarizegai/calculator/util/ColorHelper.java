package com.houarizegai.calculator.util;

import java.awt.*;

public class ColorHelper {

    private ColorHelper() {
        throw new AssertionError("Constructor is not allowed");
    }

    public static Color parseColor(String colorHex) {
        try {
            // Java's Color.decode can handle hex strings with # prefix
            return Color.decode(colorHex);
        } catch (Exception e) {
            // Fallback to default color if parsing fails
            return Color.BLACK;
        }
    }
}