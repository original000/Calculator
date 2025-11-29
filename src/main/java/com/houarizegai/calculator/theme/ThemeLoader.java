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
        
        // Default Light Theme
        Theme lightTheme = new Theme();
        lightTheme.setApplicationBackground("#f5f5f5");
        lightTheme.setTextColor("#333333");
        lightTheme.setNumbersBackground("#ffffff");
        lightTheme.setOperatorBackground("#e0e0e0");
        lightTheme.setBtnEqualBackground("#4caf50");
        lightTheme.setBtnEqualTextColor("#ffffff");
        themes.put("Light", lightTheme);
        
        // Default Dark Theme
        Theme darkTheme = new Theme();
        darkTheme.setApplicationBackground("#212121");
        darkTheme.setTextColor("#ffffff");
        darkTheme.setNumbersBackground("#424242");
        darkTheme.setOperatorBackground("#616161");
        darkTheme.setBtnEqualBackground("#43a047");
        darkTheme.setBtnEqualTextColor("#ffffff");
        themes.put("Dark", darkTheme);
        
        return themes;
    }
}
