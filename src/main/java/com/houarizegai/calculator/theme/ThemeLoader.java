package com.houarizegai.calculator.theme;

import com.houarizegai.calculator.theme.properties.Theme;

import java.util.HashMap;
import java.util.Map;

public class ThemeLoader {
    
    private ThemeLoader() {}
    
    public static Map<String, Theme> loadThemes() {
        Map<String, Theme> themes = new HashMap<>();
        
        // 创建默认主题
        Theme defaultTheme = new Theme();
        defaultTheme.setName("默认主题");
        defaultTheme.setApplicationBackground("#f0f0f0");
        defaultTheme.setTextColor("#000000");
        defaultTheme.setBtnEqualTextColor("#ffffff");
        defaultTheme.setOperatorBackground("#ff9500");
        defaultTheme.setNumbersBackground("#ffffff");
        defaultTheme.setBtnEqualBackground("#5cb85c");
        defaultTheme.setGridColor("#e0e0e0");
        defaultTheme.setAxisColor("#000000");
        themes.put(defaultTheme.getName(), defaultTheme);
        
        // 创建深色主题
        Theme darkTheme = new Theme();
        darkTheme.setName("深色主题");
        darkTheme.setApplicationBackground("#2c3e50");
        darkTheme.setTextColor("#ffffff");
        darkTheme.setBtnEqualTextColor("#ffffff");
        darkTheme.setOperatorBackground("#e67e22");
        darkTheme.setNumbersBackground("#34495e");
        darkTheme.setBtnEqualBackground("#27ae60");
        darkTheme.setGridColor("#4a5568");
        darkTheme.setAxisColor("#9ca3af");
        themes.put(darkTheme.getName(), darkTheme);
        
        // 创建蓝色主题
        Theme blueTheme = new Theme();
        blueTheme.setName("蓝色主题");
        blueTheme.setApplicationBackground("#e6f2ff");
        blueTheme.setTextColor("#000000");
        blueTheme.setBtnEqualTextColor("#ffffff");
        blueTheme.setOperatorBackground("#3498db");
        blueTheme.setNumbersBackground("#ffffff");
        blueTheme.setBtnEqualBackground("#2980b9");
        blueTheme.setGridColor("#d0e8ff");
        blueTheme.setAxisColor("#1a73e8");
        themes.put(blueTheme.getName(), blueTheme);
        
        return themes;
    }
}
