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
        
        // Create default theme
        Theme defaultTheme = new Theme();
        defaultTheme.setApplicationBackground("#FFFFFF");
        defaultTheme.setTextColor("#000000");
        defaultTheme.setNumbersBackground("#F5F5F5");
        defaultTheme.setOperatorBackground("#E0E0E0");
        defaultTheme.setBtnEqualBackground("#4CAF50");
        defaultTheme.setBtnEqualTextColor("#FFFFFF");
        
        themes.put("Default", defaultTheme);
        
        // Create dark theme
        Theme darkTheme = new Theme();
        darkTheme.setApplicationBackground("#2D2D2D");
        darkTheme.setTextColor("#FFFFFF");
        darkTheme.setNumbersBackground("#424242");
        darkTheme.setOperatorBackground("#5A5A5A");
        darkTheme.setBtnEqualBackground("#5D4EF7");
        darkTheme.setBtnEqualTextColor("#FFFFFF");
        
        themes.put("Dark", darkTheme);
        
        // Create light blue theme
        Theme lightBlueTheme = new Theme();
        lightBlueTheme.setApplicationBackground("#E3F2FD");
        lightBlueTheme.setTextColor("#1A237E");
        lightBlueTheme.setNumbersBackground("#BBDEFB");
        lightBlueTheme.setOperatorBackground("#90CAF9");
        lightBlueTheme.setBtnEqualBackground("#1976D2");
        lightBlueTheme.setBtnEqualTextColor("#FFFFFF");
        
        themes.put("Light Blue", lightBlueTheme);
        
        return themes;
    }
}
