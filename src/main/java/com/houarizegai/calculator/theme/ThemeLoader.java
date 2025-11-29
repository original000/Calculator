package com.houarizegai.calculator.theme;

import com.houarizegai.calculator.theme.properties.Theme;
import java.util.HashMap;
import java.util.Map;

public class ThemeLoader {

    private ThemeLoader() {
        throw new AssertionError("Constructor is not allowed");
    }

    public static Map<String, Theme> loadThemes() {
        Map<String, Theme> themes = new HashMap<>();
        
        // Default theme
        Theme defaultTheme = new Theme();
        defaultTheme.setName("Default");
        defaultTheme.setApplicationBackground("#ffffff");
        defaultTheme.setTextColor("#000000");
        defaultTheme.setBtnEqualTextColor("#ffffff");
        defaultTheme.setOperatorBackground("#f0f0f0");
        defaultTheme.setNumbersBackground("#f0f0f0");
        defaultTheme.setBtnEqualBackground("#4285f4");
        themes.put("Default", defaultTheme);
        
        // Dark theme
        Theme darkTheme = new Theme();
        darkTheme.setName("Dark");
        darkTheme.setApplicationBackground("#303030");
        darkTheme.setTextColor("#ffffff");
        darkTheme.setBtnEqualTextColor("#ffffff");
        darkTheme.setOperatorBackground("#404040");
        darkTheme.setNumbersBackground("#404040");
        darkTheme.setBtnEqualBackground("#4285f4");
        themes.put("Dark", darkTheme);
        
        return themes;
    }
}
