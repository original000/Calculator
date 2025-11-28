package com.houarizegai.calculator.util;

public class ScientificFunctions {
    // Trigonometric functions (default radians)
    public static double sin(double value, boolean isDegree) {
        return Math.sin(isDegree ? Math.toRadians(value) : value);
    }
    
    public static double cos(double value, boolean isDegree) {
        return Math.cos(isDegree ? Math.toRadians(value) : value);
    }
    
    public static double tan(double value, boolean isDegree) {
        // 避免除零错误
        double radians = isDegree ? Math.toRadians(value) : value;
        double cosValue = Math.cos(radians);
        if (Math.abs(cosValue) < 1e-10) {
            throw new ArithmeticException("Tangent is undefined at this angle");
        }
        return Math.tan(radians);
    }
    
    // Inverse trigonometric functions
    public static double asin(double value) {
        if (value < -1 || value > 1) {
            throw new ArithmeticException("Domain error: asin input must be between -1 and 1");
        }
        return Math.asin(value);
    }
    
    public static double acos(double value) {
        if (value < -1 || value > 1) {
            throw new ArithmeticException("Domain error: acos input must be between -1 and 1");
        }
        return Math.acos(value);
    }
    
    public static double atan(double value) {
        return Math.atan(value);
    }
    
    // Logarithmic functions
    public static double log(double value) {
        if (value <= 0) {
            throw new ArithmeticException("Domain error: log input must be positive");
        }
        return Math.log10(value);
    }
    
    public static double ln(double value) {
        if (value <= 0) {
            throw new ArithmeticException("Domain error: ln input must be positive");
        }
        return Math.log(value);
    }
    
    // Power functions
    public static double sqrt(double value) {
        if (value < 0) {
            throw new ArithmeticException("Domain error: sqrt input must be non-negative");
        }
        return Math.sqrt(value);
    }
    
    public static double square(double value) {
        return value * value;
    }
    
    public static double cube(double value) {
        return value * value * value;
    }
    
    public static double power(double base, double exponent) {
        return Math.pow(base, exponent);
    }
    
    // Constants - these are now handled directly in ExpressionParser
    
    // Factorial function
    public static double factorial(double value) {
        if (value < 0) {
            throw new ArithmeticException("Domain error: factorial input must be non-negative");
        }
        if (value > 20) {
            throw new ArithmeticException("Range error: factorial input too large");
        }
        if (Math.floor(value) != value) {
            throw new ArithmeticException("Domain error: factorial input must be integer");
        }
        
        int n = (int) value;
        double result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
    
    // Exponential functions
    public static double tenPower(double value) {
        return Math.pow(10, value);
    }
    
    public static double twoPower(double value) {
        return Math.pow(2, value);
    }
}