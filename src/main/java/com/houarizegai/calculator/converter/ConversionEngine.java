package com.houarizegai.calculator.converter;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// 注意：此类文件应使用UTF-8编码保存，以确保中文单位名称正确显示;

public class ConversionEngine {
    
    // 单位类别和转换规则
    private static final Map<String, Map<String, Double>> UNIT_CONVERSIONS = new HashMap<>();
    
    static {
        // 长度单位转换 (米为基准)
        Map<String, Double> lengthUnits = new HashMap<>();
        // 确保中文单位名称能正确显示（UTF-8编码）
        lengthUnits.put("米 (m)", 1.0);
        lengthUnits.put("千米 (km)", 0.001);
        lengthUnits.put("厘米 (cm)", 100.0);
        lengthUnits.put("毫米 (mm)", 1000.0);
        lengthUnits.put("英寸 (in)", 39.3701);
        lengthUnits.put("英尺 (ft)", 3.28084);
        lengthUnits.put("码 (yd)", 1.09361);
        lengthUnits.put("英里 (mi)", 0.000621371);
        UNIT_CONVERSIONS.put("长度", lengthUnits);
        
        // 面积单位转换 (平方米为基准)
        Map<String, Double> areaUnits = new HashMap<>();
        areaUnits.put("平方米 (m²)", 1.0);
        areaUnits.put("平方千米 (km²)", 1e-6);
        areaUnits.put("平方厘米 (cm²)", 10000.0);
        areaUnits.put("平方毫米 (mm²)", 1e6);
        areaUnits.put("平方英寸 (in²)", 1550.0);
        areaUnits.put("平方英尺 (ft²)", 10.7639);
        areaUnits.put("平方码 (yd²)", 1.19599);
        areaUnits.put("公顷 (ha)", 0.0001);
        UNIT_CONVERSIONS.put("面积", areaUnits);
        
        // 体积单位转换 (立方米为基准)
        Map<String, Double> volumeUnits = new HashMap<>();
        volumeUnits.put("立方米 (m³)", 1.0);
        volumeUnits.put("升 (L)", 1000.0);
        volumeUnits.put("毫升 (mL)", 1e6);
        volumeUnits.put("立方厘米 (cm³)", 1e6);
        volumeUnits.put("立方英寸 (in³)", 61023.7);
        volumeUnits.put("加仑 (gal)", 264.172);
        volumeUnits.put("立方英尺 (ft³)", 35.3147);
        UNIT_CONVERSIONS.put("体积", volumeUnits);
        
        // 重量单位转换 (千克为基准)
        Map<String, Double> weightUnits = new HashMap<>();
        weightUnits.put("千克 (kg)", 1.0);
        weightUnits.put("克 (g)", 1000.0);
        weightUnits.put("毫克 (mg)", 1e6);
        weightUnits.put("吨 (t)", 0.001);
        weightUnits.put("磅 (lb)", 2.20462);
        weightUnits.put("盎司 (oz)", 35.274);
        UNIT_CONVERSIONS.put("重量", weightUnits);
        
        // 温度单位转换
        Map<String, Double> tempUnits = new HashMap<>();
        tempUnits.put("摄氏度 (°C)", 1.0);
        tempUnits.put("华氏度 (°F)", 1.0);
        tempUnits.put("开尔文 (K)", 1.0);
        UNIT_CONVERSIONS.put("温度", tempUnits);
        
        // 速度单位转换 (米/秒为基准)
        Map<String, Double> speedUnits = new HashMap<>();
        speedUnits.put("米/秒 (m/s)", 1.0);
        speedUnits.put("千米/小时 (km/h)", 3.6);
        speedUnits.put("英里/小时 (mph)", 2.23694);
        speedUnits.put("节 (kn)", 1.94384);
        UNIT_CONVERSIONS.put("速度", speedUnits);
        
        // 压力单位转换 (帕斯卡为基准)
        Map<String, Double> pressureUnits = new HashMap<>();
        pressureUnits.put("帕斯卡 (Pa)", 1.0);
        pressureUnits.put("千帕 (kPa)", 0.001);
        pressureUnits.put("巴 (bar)", 1e-5);
        pressureUnits.put("毫米汞柱 (mmHg)", 0.00750062);
        pressureUnits.put("磅/平方英寸 (psi)", 0.000145038);
        UNIT_CONVERSIONS.put("压力", pressureUnits);
        
        // 能量单位转换 (焦耳为基准)
        Map<String, Double> energyUnits = new HashMap<>();
        energyUnits.put("焦耳 (J)", 1.0);
        energyUnits.put("千焦 (kJ)", 0.001);
        energyUnits.put("卡路里 (cal)", 0.239006);
        energyUnits.put("千瓦时 (kWh)", 2.77778e-7);
        energyUnits.put("英热单位 (BTU)", 0.000947817);
        UNIT_CONVERSIONS.put("能量", energyUnits);
        
        // 功率单位转换 (瓦特为基准)
        Map<String, Double> powerUnits = new HashMap<>();
        powerUnits.put("瓦特 (W)", 1.0);
        powerUnits.put("千瓦 (kW)", 0.001);
        powerUnits.put("马力 (hp)", 0.00134102);
        UNIT_CONVERSIONS.put("功率", powerUnits);
        
        // 时间单位转换 (秒为基准)
        Map<String, Double> timeUnits = new HashMap<>();
        timeUnits.put("秒 (s)", 1.0);
        timeUnits.put("毫秒 (ms)", 1000.0);
        timeUnits.put("分钟 (min)", 1/60.0);
        timeUnits.put("小时 (h)", 1/3600.0);
        timeUnits.put("天 (d)", 1/86400.0);
        UNIT_CONVERSIONS.put("时间", timeUnits);
        
        // 数据存储单位转换 (字节为基准)
        Map<String, Double> dataUnits = new HashMap<>();
        dataUnits.put("字节 (B)", 1.0);
        dataUnits.put("千字节 (KB)", 1/1024.0);
        dataUnits.put("兆字节 (MB)", 1/(1024*1024.0));
        dataUnits.put("吉字节 (GB)", 1/(1024*1024*1024.0));
        dataUnits.put("太字节 (TB)", 1/(1024*1024*1024*1024.0));
        UNIT_CONVERSIONS.put("数据存储", dataUnits);
        
        // 角度单位转换 (弧度为基准)
        Map<String, Double> angleUnits = new HashMap<>();
        angleUnits.put("弧度 (rad)", 1.0);
        angleUnits.put("度 (°)", 180/Math.PI);
        angleUnits.put("梯度 (grad)", 200/Math.PI);
        UNIT_CONVERSIONS.put("角度", angleUnits);
    }
    
    // 获取所有单位类别
    public static Set<String> getCategories() {
        return UNIT_CONVERSIONS.keySet();
    }
    
    // 获取指定类别的所有单位
    public static Set<String> getUnitsByCategory(String category) {
        Map<String, Double> units = UNIT_CONVERSIONS.get(category);
        return units != null ? units.keySet() : null;
    }
    
    // 执行单位转换
    public static double convert(String category, String fromUnit, String toUnit, double value) {
        // 特殊处理温度转换
        if ("温度".equals(category)) {
            return convertTemperature(fromUnit, toUnit, value);
        }
        
        Map<String, Double> units = UNIT_CONVERSIONS.get(category);
        if (units == null) {
            throw new IllegalArgumentException("Unknown category: " + category);
        }
        
        Double fromFactor = units.get(fromUnit);
        Double toFactor = units.get(toUnit);
        
        if (fromFactor == null || toFactor == null) {
            throw new IllegalArgumentException("Unknown unit");
        }
        
        // 先转换到基准单位，再转换到目标单位
        double baseValue = value / fromFactor;
        return baseValue * toFactor;
    }
    
    // 温度转换的特殊处理
    private static double convertTemperature(String fromUnit, String toUnit, double value) {
        if (fromUnit.equals(toUnit)) {
            return value;
        }
        
        double celsius;
        // 先转换到摄氏度
        if (fromUnit.contains("°C")) {
            celsius = value;
        } else if (fromUnit.contains("°F")) {
            celsius = (value - 32) * 5 / 9;
        } else if (fromUnit.contains("K")) {
            celsius = value - 273.15;
        } else {
            throw new IllegalArgumentException("Unknown temperature unit: " + fromUnit);
        }
        
        // 再从摄氏度转换到目标单位
        if (toUnit.contains("°C")) {
            return celsius;
        } else if (toUnit.contains("°F")) {
            return celsius * 9 / 5 + 32;
        } else if (toUnit.contains("K")) {
            return celsius + 273.15;
        } else {
            throw new IllegalArgumentException("Unknown temperature unit: " + toUnit);
        }
    }
}