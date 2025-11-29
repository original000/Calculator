package com.houarizegai.calculator.ui;

import java.util.HashMap;
import java.util.Map;

public class ConversionEngine {
    
    // 长度单位转换因子（以米为基准）
    private static final Map<String, Double> LENGTH_UNITS = new HashMap<>();
    static {
        LENGTH_UNITS.put("米 (m)", 1.0);
        LENGTH_UNITS.put("千米 (km)", 1000.0);
        LENGTH_UNITS.put("厘米 (cm)", 0.01);
        LENGTH_UNITS.put("毫米 (mm)", 0.001);
        LENGTH_UNITS.put("英寸 (in)", 0.0254);
        LENGTH_UNITS.put("英尺 (ft)", 0.3048);
        LENGTH_UNITS.put("码 (yd)", 0.9144);
        LENGTH_UNITS.put("英里 (mi)", 1609.34);
    }
    
    // 面积单位转换因子（以平方米为基准）
    private static final Map<String, Double> AREA_UNITS = new HashMap<>();
    static {
        AREA_UNITS.put("平方米 (m²)", 1.0);
        AREA_UNITS.put("平方千米 (km²)", 1e6);
        AREA_UNITS.put("平方厘米 (cm²)", 1e-4);
        AREA_UNITS.put("平方英寸 (in²)", 0.0254 * 0.0254);
        AREA_UNITS.put("平方英尺 (ft²)", 0.3048 * 0.3048);
        AREA_UNITS.put("平方码 (yd²)", 0.9144 * 0.9144);
        AREA_UNITS.put("英亩 (ac)", 4046.86);
        AREA_UNITS.put("公顷 (ha)", 10000.0);
    }
    
    // 体积单位转换因子（以立方米为基准）
    private static final Map<String, Double> VOLUME_UNITS = new HashMap<>();
    static {
        VOLUME_UNITS.put("立方米 (m³)", 1.0);
        VOLUME_UNITS.put("升 (L)", 0.001);
        VOLUME_UNITS.put("毫升 (mL)", 1e-6);
        VOLUME_UNITS.put("立方英寸 (in³)", 0.0254 * 0.0254 * 0.0254);
        VOLUME_UNITS.put("立方英尺 (ft³)", 0.3048 * 0.3048 * 0.3048);
        VOLUME_UNITS.put("加仑 (gal)", 0.00378541);
    }
    
    // 重量单位转换因子（以千克为基准）
    private static final Map<String, Double> WEIGHT_UNITS = new HashMap<>();
    static {
        WEIGHT_UNITS.put("千克 (kg)", 1.0);
        WEIGHT_UNITS.put("克 (g)", 0.001);
        WEIGHT_UNITS.put("毫克 (mg)", 1e-6);
        WEIGHT_UNITS.put("吨 (t)", 1000.0);
        WEIGHT_UNITS.put("磅 (lb)", 0.453592);
        WEIGHT_UNITS.put("盎司 (oz)", 0.0283495);
    }
    
    // 温度单位转换（特殊处理）
    public static double convertTemperature(double value, String fromUnit, String toUnit) {
        if (fromUnit.equals(toUnit)) {
            return value;
        }
        
        // 先转换为摄氏度
        double celsius = value;
        if (fromUnit.equals("华氏度 (°F)")) {
            celsius = (value - 32) * 5 / 9;
        } else if (fromUnit.equals("开尔文 (K)")) {
            celsius = value - 273.15;
        }
        
        // 再转换为目标单位
        if (toUnit.equals("华氏度 (°F)")) {
            return celsius * 9 / 5 + 32;
        } else if (toUnit.equals("开尔文 (K)")) {
            return celsius + 273.15;
        }
        
        return celsius; // 目标单位是摄氏度
    }
    
    // 速度单位转换因子（以米/秒为基准）
    private static final Map<String, Double> SPEED_UNITS = new HashMap<>();
    static {
        SPEED_UNITS.put("米/秒 (m/s)", 1.0);
        SPEED_UNITS.put("千米/小时 (km/h)", 1000.0 / 3600.0);
        SPEED_UNITS.put("英里/小时 (mph)", 1609.34 / 3600.0);
        SPEED_UNITS.put("节 (kn)", 1852.0 / 3600.0);
    }
    
    // 压力单位转换因子（以帕斯卡为基准）
    private static final Map<String, Double> PRESSURE_UNITS = new HashMap<>();
    static {
        PRESSURE_UNITS.put("帕斯卡 (Pa)", 1.0);
        PRESSURE_UNITS.put("千帕 (kPa)", 1000.0);
        PRESSURE_UNITS.put("兆帕 (MPa)", 1e6);
        PRESSURE_UNITS.put("巴 (bar)", 1e5);
        PRESSURE_UNITS.put("标准大气压 (atm)", 101325.0);
        PRESSURE_UNITS.put("毫米汞柱 (mmHg)", 133.322);
    }
    
    // 能量单位转换因子（以焦耳为基准）
    private static final Map<String, Double> ENERGY_UNITS = new HashMap<>();
    static {
        ENERGY_UNITS.put("焦耳 (J)", 1.0);
        ENERGY_UNITS.put("千焦 (kJ)", 1000.0);
        ENERGY_UNITS.put("卡路里 (cal)", 4.184);
        ENERGY_UNITS.put("千卡 (kcal)", 4184.0);
        ENERGY_UNITS.put("电子伏特 (eV)", 1.60218e-19);
    }
    
    // 功率单位转换因子（以瓦特为基准）
    private static final Map<String, Double> POWER_UNITS = new HashMap<>();
    static {
        POWER_UNITS.put("瓦特 (W)", 1.0);
        POWER_UNITS.put("千瓦 (kW)", 1000.0);
        POWER_UNITS.put("兆瓦 (MW)", 1e6);
        POWER_UNITS.put("马力 (hp)", 745.7);
    }
    
    // 时间单位转换因子（以秒为基准）
    private static final Map<String, Double> TIME_UNITS = new HashMap<>();
    static {
        TIME_UNITS.put("秒 (s)", 1.0);
        TIME_UNITS.put("毫秒 (ms)", 0.001);
        TIME_UNITS.put("微秒 (μs)", 1e-6);
        TIME_UNITS.put("分钟 (min)", 60.0);
        TIME_UNITS.put("小时 (h)", 3600.0);
        TIME_UNITS.put("天 (d)", 86400.0);
        TIME_UNITS.put("周 (wk)", 604800.0);
        TIME_UNITS.put("年 (yr)", 31536000.0);
    }
    
    // 数据存储单位转换因子（以字节为基准）
    private static final Map<String, Double> DATA_UNITS = new HashMap<>();
    static {
        DATA_UNITS.put("字节 (B)", 1.0);
        DATA_UNITS.put("千字节 (KB)", 1024.0);
        DATA_UNITS.put("兆字节 (MB)", 1024.0 * 1024.0);
        DATA_UNITS.put("吉字节 (GB)", 1024.0 * 1024.0 * 1024.0);
        DATA_UNITS.put("太字节 (TB)", 1024.0 * 1024.0 * 1024.0 * 1024.0);
    }
    
    // 角度单位转换因子（以弧度为基准）
    private static final Map<String, Double> ANGLE_UNITS = new HashMap<>();
    static {
        ANGLE_UNITS.put("弧度 (rad)", 1.0);
        ANGLE_UNITS.put("度 (°)", Math.PI / 180.0);
        ANGLE_UNITS.put("梯度 (grad)", Math.PI / 200.0);
        ANGLE_UNITS.put("分 (')", Math.PI / (180.0 * 60.0));
        ANGLE_UNITS.put("秒 ('')", Math.PI / (180.0 * 3600.0));
    }
    
    public static Map<String, Double> getUnitsByCategory(String category) {
        switch (category) {
            case "长度":
                return LENGTH_UNITS;
            case "面积":
                return AREA_UNITS;
            case "体积":
                return VOLUME_UNITS;
            case "重量":
                return WEIGHT_UNITS;
            case "速度":
                return SPEED_UNITS;
            case "压力":
                return PRESSURE_UNITS;
            case "能量":
                return ENERGY_UNITS;
            case "功率":
                return POWER_UNITS;
            case "时间":
                return TIME_UNITS;
            case "数据存储":
                return DATA_UNITS;
            case "角度":
                return ANGLE_UNITS;
            default:
                return new HashMap<>();
        }
    }
    
    public static double convert(double value, String fromUnit, String toUnit, String category) {
        if (category.equals("温度")) {
            return convertTemperature(value, fromUnit, toUnit);
        }
        
        Map<String, Double> units = getUnitsByCategory(category);
        if (!units.containsKey(fromUnit) || !units.containsKey(toUnit)) {
            return 0.0;
        }
        
        double baseValue = value * units.get(fromUnit);
        return baseValue / units.get(toUnit);
    }
}