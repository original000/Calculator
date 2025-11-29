package com.houarizegai.calculator.ui;

public class ConversionEngine {
    
    public double convert(String category, double value, String fromUnit, String toUnit) {
        if (fromUnit.equals(toUnit)) {
            return value;
        }
        
        switch (category.toLowerCase()) {
            case "length":
                return convertLength(value, fromUnit, toUnit);
            case "area":
                return convertArea(value, fromUnit, toUnit);
            case "volume":
                return convertVolume(value, fromUnit, toUnit);
            case "weight":
                return convertWeight(value, fromUnit, toUnit);
            case "temperature":
                return convertTemperature(value, fromUnit, toUnit);
            case "speed":
                return convertSpeed(value, fromUnit, toUnit);
            case "pressure":
                return convertPressure(value, fromUnit, toUnit);
            case "energy":
                return convertEnergy(value, fromUnit, toUnit);
            case "power":
                return convertPower(value, fromUnit, toUnit);
            case "time":
                return convertTime(value, fromUnit, toUnit);
            case "data storage":
                return convertDataStorage(value, fromUnit, toUnit);
            case "angle":
                return convertAngle(value, fromUnit, toUnit);
            default:
                throw new IllegalArgumentException("Unknown category: " + category);
        }
    }
    
    private double convertLength(double value, String fromUnit, String toUnit) {
        // Convert to meters first
        double meters;
        switch (fromUnit) {
            case "Meter":
                meters = value;
                break;
            case "Kilometer":
                meters = value * 1000;
                break;
            case "Centimeter":
                meters = value / 100;
                break;
            case "Millimeter":
                meters = value / 1000;
                break;
            case "Inch":
                meters = value * 0.0254;
                break;
            case "Foot":
                meters = value * 0.3048;
                break;
            case "Yard":
                meters = value * 0.9144;
                break;
            case "Mile":
                meters = value * 1609.34;
                break;
            default:
                throw new IllegalArgumentException("Unknown length unit: " + fromUnit);
        }
        
        // Convert from meters to target unit
        switch (toUnit) {
            case "Meter":
                return meters;
            case "Kilometer":
                return meters / 1000;
            case "Centimeter":
                return meters * 100;
            case "Millimeter":
                return meters * 1000;
            case "Inch":
                return meters / 0.0254;
            case "Foot":
                return meters / 0.3048;
            case "Yard":
                return meters / 0.9144;
            case "Mile":
                return meters / 1609.34;
            default:
                throw new IllegalArgumentException("Unknown length unit: " + toUnit);
        }
    }
    
    private double convertArea(double value, String fromUnit, String toUnit) {
        // Convert to square meters first
        double squareMeters;
        switch (fromUnit) {
            case "Square Meter":
                squareMeters = value;
                break;
            case "Square Kilometer":
                squareMeters = value * 1e6;
                break;
            case "Square Centimeter":
                squareMeters = value / 1e4;
                break;
            case "Square Inch":
                squareMeters = value * 0.0254 * 0.0254;
                break;
            case "Square Foot":
                squareMeters = value * 0.3048 * 0.3048;
                break;
            case "Acre":
                squareMeters = value * 4046.86;
                break;
            case "Hectare":
                squareMeters = value * 10000;
                break;
            default:
                throw new IllegalArgumentException("Unknown area unit: " + fromUnit);
        }
        
        // Convert from square meters to target unit
        switch (toUnit) {
            case "Square Meter":
                return squareMeters;
            case "Square Kilometer":
                return squareMeters / 1e6;
            case "Square Centimeter":
                return squareMeters * 1e4;
            case "Square Inch":
                return squareMeters / (0.0254 * 0.0254);
            case "Square Foot":
                return squareMeters / (0.3048 * 0.3048);
            case "Acre":
                return squareMeters / 4046.86;
            case "Hectare":
                return squareMeters / 10000;
            default:
                throw new IllegalArgumentException("Unknown area unit: " + toUnit);
        }
    }
    
    private double convertVolume(double value, String fromUnit, String toUnit) {
        // Convert to cubic meters first
        double cubicMeters;
        switch (fromUnit) {
            case "Cubic Meter":
                cubicMeters = value;
                break;
            case "Liter":
                cubicMeters = value / 1000;
                break;
            case "Milliliter":
                cubicMeters = value / 1e6;
                break;
            case "Cubic Inch":
                cubicMeters = value * 0.0254 * 0.0254 * 0.0254;
                break;
            case "Cubic Foot":
                cubicMeters = value * 0.3048 * 0.3048 * 0.3048;
                break;
            case "Gallon (US)":
                cubicMeters = value * 0.00378541;
                break;
            case "Pint (US)":
                cubicMeters = value * 0.000473176;
                break;
            default:
                throw new IllegalArgumentException("Unknown volume unit: " + fromUnit);
        }
        
        // Convert from cubic meters to target unit
        switch (toUnit) {
            case "Cubic Meter":
                return cubicMeters;
            case "Liter":
                return cubicMeters * 1000;
            case "Milliliter":
                return cubicMeters * 1e6;
            case "Cubic Inch":
                return cubicMeters / (0.0254 * 0.0254 * 0.0254);
            case "Cubic Foot":
                return cubicMeters / (0.3048 * 0.3048 * 0.3048);
            case "Gallon (US)":
                return cubicMeters / 0.00378541;
            case "Pint (US)":
                return cubicMeters / 0.000473176;
            default:
                throw new IllegalArgumentException("Unknown volume unit: " + toUnit);
        }
    }
    
    private double convertWeight(double value, String fromUnit, String toUnit) {
        // Convert to kilograms first
        double kilograms;
        switch (fromUnit) {
            case "Kilogram":
                kilograms = value;
                break;
            case "Gram":
                kilograms = value / 1000;
                break;
            case "Milligram":
                kilograms = value / 1e6;
                break;
            case "Pound":
                kilograms = value * 0.453592;
                break;
            case "Ounce":
                kilograms = value * 0.0283495;
                break;
            case "Ton (Metric)":
                kilograms = value * 1000;
                break;
            case "Ton (US)":
                kilograms = value * 907.185;
                break;
            default:
                throw new IllegalArgumentException("Unknown weight unit: " + fromUnit);
        }
        
        // Convert from kilograms to target unit
        switch (toUnit) {
            case "Kilogram":
                return kilograms;
            case "Gram":
                return kilograms * 1000;
            case "Milligram":
                return kilograms * 1e6;
            case "Pound":
                return kilograms / 0.453592;
            case "Ounce":
                return kilograms / 0.0283495;
            case "Ton (Metric)":
                return kilograms / 1000;
            case "Ton (US)":
                return kilograms / 907.185;
            default:
                throw new IllegalArgumentException("Unknown weight unit: " + toUnit);
        }
    }
    
    private double convertTemperature(double value, String fromUnit, String toUnit) {
        double celsius;
        switch (fromUnit) {
            case "Celsius":
                celsius = value;
                break;
            case "Fahrenheit":
                celsius = (value - 32) * 5 / 9;
                break;
            case "Kelvin":
                celsius = value - 273.15;
                break;
            default:
                throw new IllegalArgumentException("Unknown temperature unit: " + fromUnit);
        }
        
        switch (toUnit) {
            case "Celsius":
                return celsius;
            case "Fahrenheit":
                return celsius * 9 / 5 + 32;
            case "Kelvin":
                return celsius + 273.15;
            default:
                throw new IllegalArgumentException("Unknown temperature unit: " + toUnit);
        }
    }
    
    private double convertSpeed(double value, String fromUnit, String toUnit) {
        // Convert to m/s first
        double mps;
        switch (fromUnit) {
            case "Meter/Second":
                mps = value;
                break;
            case "Kilometer/Hour":
                mps = value / 3.6;
                break;
            case "Mile/Hour":
                mps = value * 0.44704;
                break;
            case "Knot":
                mps = value * 0.514444;
                break;
            case "Foot/Second":
                mps = value * 0.3048;
                break;
            default:
                throw new IllegalArgumentException("Unknown speed unit: " + fromUnit);
        }
        
        switch (toUnit) {
            case "Meter/Second":
                return mps;
            case "Kilometer/Hour":
                return mps * 3.6;
            case "Mile/Hour":
                return mps / 0.44704;
            case "Knot":
                return mps / 0.514444;
            case "Foot/Second":
                return mps / 0.3048;
            default:
                throw new IllegalArgumentException("Unknown speed unit: " + toUnit);
        }
    }
    
    private double convertPressure(double value, String fromUnit, String toUnit) {
        // Convert to Pascal first
        double pascal;
        switch (fromUnit) {
            case "Pascal":
                pascal = value;
                break;
            case "Bar":
                pascal = value * 1e5;
                break;
            case "Atmosphere":
                pascal = value * 101325;
                break;
            case "Pound/Inch²":
                pascal = value * 6894.76;
                break;
            case "Torr":
                pascal = value * 133.322;
                break;
            default:
                throw new IllegalArgumentException("Unknown pressure unit: " + fromUnit);
        }
        
        switch (toUnit) {
            case "Pascal":
                return pascal;
            case "Bar":
                return pascal / 1e5;
            case "Atmosphere":
                return pascal / 101325;
            case "Pound/Inch²":
                return pascal / 6894.76;
            case "Torr":
                return pascal / 133.322;
            default:
                throw new IllegalArgumentException("Unknown pressure unit: " + toUnit);
        }
    }
    
    private double convertEnergy(double value, String fromUnit, String toUnit) {
        // Convert to Joule first
        double joule;
        switch (fromUnit) {
            case "Joule":
                joule = value;
                break;
            case "Kilojoule":
                joule = value * 1000;
                break;
            case "Calorie":
                joule = value * 4.184;
                break;
            case "Kilocalorie":
                joule = value * 4184;
                break;
            case "British Thermal Unit":
                joule = value * 1055.06;
                break;
            case "Electronvolt":
                joule = value * 1.60218e-19;
                break;
            default:
                throw new IllegalArgumentException("Unknown energy unit: " + fromUnit);
        }
        
        switch (toUnit) {
            case "Joule":
                return joule;
            case "Kilojoule":
                return joule / 1000;
            case "Calorie":
                return joule / 4.184;
            case "Kilocalorie":
                return joule / 4184;
            case "British Thermal Unit":
                return joule / 1055.06;
            case "Electronvolt":
                return joule / 1.60218e-19;
            default:
                throw new IllegalArgumentException("Unknown energy unit: " + toUnit);
        }
    }
    
    private double convertPower(double value, String fromUnit, String toUnit) {
        // Convert to Watt first
        double watt;
        switch (fromUnit) {
            case "Watt":
                watt = value;
                break;
            case "Kilowatt":
                watt = value * 1000;
                break;
            case "Horsepower":
                watt = value * 745.7;
                break;
            case "BTU/Hour":
                watt = value * 0.293071;
                break;
            default:
                throw new IllegalArgumentException("Unknown power unit: " + fromUnit);
        }
        
        switch (toUnit) {
            case "Watt":
                return watt;
            case "Kilowatt":
                return watt / 1000;
            case "Horsepower":
                return watt / 745.7;
            case "BTU/Hour":
                return watt / 0.293071;
            default:
                throw new IllegalArgumentException("Unknown power unit: " + toUnit);
        }
    }
    
    private double convertTime(double value, String fromUnit, String toUnit) {
        // Convert to seconds first
        double seconds;
        switch (fromUnit) {
            case "Second":
                seconds = value;
                break;
            case "Minute":
                seconds = value * 60;
                break;
            case "Hour":
                seconds = value * 3600;
                break;
            case "Day":
                seconds = value * 86400;
                break;
            case "Week":
                seconds = value * 604800;
                break;
            case "Month":
                seconds = value * 2592000; // Approximate (30 days)
                break;
            case "Year":
                seconds = value * 31536000; // Approximate (365 days)
                break;
            default:
                throw new IllegalArgumentException("Unknown time unit: " + fromUnit);
        }
        
        switch (toUnit) {
            case "Second":
                return seconds;
            case "Minute":
                return seconds / 60;
            case "Hour":
                return seconds / 3600;
            case "Day":
                return seconds / 86400;
            case "Week":
                return seconds / 604800;
            case "Month":
                return seconds / 2592000;
            case "Year":
                return seconds / 31536000;
            default:
                throw new IllegalArgumentException("Unknown time unit: " + toUnit);
        }
    }
    
    private double convertDataStorage(double value, String fromUnit, String toUnit) {
        // Convert to bytes first
        double bytes;
        switch (fromUnit) {
            case "Byte":
                bytes = value;
                break;
            case "Kilobyte":
                bytes = value * 1024;
                break;
            case "Megabyte":
                bytes = value * 1024 * 1024;
                break;
            case "Gigabyte":
                bytes = value * 1024 * 1024 * 1024;
                break;
            case "Terabyte":
                bytes = value * 1024 * 1024 * 1024 * 1024;
                break;
            case "Petabyte":
                bytes = value * 1024 * 1024 * 1024 * 1024 * 1024;
                break;
            default:
                throw new IllegalArgumentException("Unknown data storage unit: " + fromUnit);
        }
        
        switch (toUnit) {
            case "Byte":
                return bytes;
            case "Kilobyte":
                return bytes / 1024;
            case "Megabyte":
                return bytes / (1024 * 1024);
            case "Gigabyte":
                return bytes / (1024 * 1024 * 1024);
            case "Terabyte":
                return bytes / (1024 * 1024 * 1024 * 1024);
            case "Petabyte":
                return bytes / (1024 * 1024 * 1024 * 1024 * 1024);
            default:
                throw new IllegalArgumentException("Unknown data storage unit: " + toUnit);
        }
    }
    
    private double convertAngle(double value, String fromUnit, String toUnit) {
        // Convert to degrees first
        double degrees;
        switch (fromUnit) {
            case "Degree":
                degrees = value;
                break;
            case "Radian":
                degrees = value * (180 / Math.PI);
                break;
            case "Gradian":
                degrees = value * 0.9;
                break;
            case "Minute of Arc":
                degrees = value / 60;
                break;
            case "Second of Arc":
                degrees = value / 3600;
                break;
            default:
                throw new IllegalArgumentException("Unknown angle unit: " + fromUnit);
        }
        
        switch (toUnit) {
            case "Degree":
                return degrees;
            case "Radian":
                return degrees * (Math.PI / 180);
            case "Gradian":
                return degrees / 0.9;
            case "Minute of Arc":
                return degrees * 60;
            case "Second of Arc":
                return degrees * 3600;
            default:
                throw new IllegalArgumentException("Unknown angle unit: " + toUnit);
        }
    }
}