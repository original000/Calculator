package com.houarizegai.calculator.theme;

import com.houarizegai.calculator.theme.properties.Theme;

import java.util.HashMap;
import java.util.Map;

public class ThemeLoader {

    private ThemeLoader() {
        throw new AssertionError("Constructor is not allowed");
    }

    public static Map<String, Theme> loadThemes() {
        // Create themes manually without external dependencies
        Map<String, Theme> themes = new HashMap<>();
        
        // Light theme
        Theme lightTheme = new Theme();
        lightTheme.setApplicationBackground("#FFFFFF");
        lightTheme.setTextColor("#000000");
        lightTheme.setNumbersBackground("#F0F0F0");
        lightTheme.setOperatorBackground("#E0E0E0");
        lightTheme.setBtnEqualBackground("#FF9500");
        lightTheme.setBtnEqualTextColor("#FFFFFF");
        
        // Dark theme
        Theme darkTheme = new Theme();
        darkTheme.setApplicationBackground("#1E1E1E");
        darkTheme.setTextColor("#FFFFFF");
        darkTheme.setNumbersBackground("#2D2D30");
        darkTheme.setOperatorBackground("#3E3E42");
        darkTheme.setBtnEqualBackground("#FF9500");
        darkTheme.setBtnEqualTextColor("#FFFFFF");
        
        themes.put("Light", lightTheme);
        themes.put("Dark", darkTheme);
        
        return themes;
    }
}
