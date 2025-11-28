package com.houarizegai.calculator.util;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExpressionParser {
    private static boolean isDegree = false; // Default to radians
    
    public static void setDegreeMode(boolean degree) {
        isDegree = degree;
    }
    
    public static boolean isDegreeMode() {
        return isDegree;
    }
    
    // Operator precedence
    private static int getPrecedence(String operator) {
        switch (operator) {
            case "+":
            case "-":
                return 1;
            case "*":
            case "/":
            case "%":
                return 2;
            case "^":
                return 3;
            default:
                return 0;
        }
    }
    
    // Check if token is a function
    private static boolean isFunction(String token) {
        return token.equals("sin") || token.equals("cos") || token.equals("tan") ||
               token.equals("asin") || token.equals("acos") || token.equals("atan") ||
               token.equals("log") || token.equals("ln") || token.equals("sqrt") ||
               token.equals("square") || token.equals("cube") || token.equals("power") ||
               token.equals("factorial") || token.equals("tenPower") || token.equals("twoPower");
    }
    
    // Check if token is an operator
    private static boolean isOperator(String token) {
        return token.equals("+") || token.equals("-") || token.equals("*") ||
               token.equals("/") || token.equals("%") || token.equals("^");
    }
    
    // Tokenize expression and handle unary minus
    private static List<String> tokenize(String expression) {
        List<String> tokens = new ArrayList<>();
        
        // Process expression, replace special function names and constants
        expression = expression.replace("π", "3.141592653589793")
                              .replace("e", "2.718281828459045")
                              .replaceAll("\\s+", "");
        
        // Handle unary minus
        expression = expression.replaceAll("^-", "0-")
                              .replaceAll("\\(-", "(0-");
        
        // Simple tokenization approach for better reliability
        StringBuilder currentToken = new StringBuilder();
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            
            // Check if current character is an operator or parenthesis
            if (c == '+' || c == '-' || c == '*' || c == '/' || c == '%' || c == '^' || c == '(' || c == ')') {
                // Add any accumulated token first
                if (currentToken.length() > 0) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
                // Add the operator
                tokens.add(String.valueOf(c));
            } else if (c == ' ') {
                // Skip whitespace and add accumulated token
                if (currentToken.length() > 0) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
            } else {
                // Accumulate character to current token
                currentToken.append(c);
            }
        }
        
        // Add the last token if any
        if (currentToken.length() > 0) {
            tokens.add(currentToken.toString());
        }
        
        // Simple tokenization completed, return tokens
        
        return tokens;
    }
    
    // Shunting-Yard algorithm to convert infix to postfix notation
    public static List<String> infixToPostfix(List<String> tokens) {
        List<String> output = new ArrayList<>();
        Stack<String> operatorStack = new Stack<>();
        
        for (String token : tokens) {
            if (token.matches("\\d+\\.\\d+|\\d+")) {
                // Numbers go directly to output
                output.add(token);
            } else if (isFunction(token)) {
                // Functions go to stack
                operatorStack.push(token);
            } else if (token.equals("(")) {
                operatorStack.push(token);
            } else if (token.equals(")")) {
                // Process right parenthesis
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                    output.add(operatorStack.pop());
                }
                if (!operatorStack.isEmpty()) {
                    operatorStack.pop(); // Pop left parenthesis
                }
                // 如果左括号上方是函数，弹出并加入输出
                if (!operatorStack.isEmpty() && isFunction(operatorStack.peek())) {
                    output.add(operatorStack.pop());
                }
            } else if (isOperator(token)) {
                // Operator processing
                while (!operatorStack.isEmpty() && isOperator(operatorStack.peek()) &&
                       ((token.equals("+") || token.equals("-")) && (getPrecedence(operatorStack.peek()) >= getPrecedence(token))) ||
                       ((token.equals("*") || token.equals("/") || token.equals("%")) && (getPrecedence(operatorStack.peek()) >= getPrecedence(token))) ||
                       (token.equals("^") && (getPrecedence(operatorStack.peek()) > getPrecedence(token)))) {
                    output.add(operatorStack.pop());
                }
                operatorStack.push(token);
            }
        }
        
        // Pop all remaining operators
        while (!operatorStack.isEmpty()) {
            if (operatorStack.peek().equals("(") || operatorStack.peek().equals(")")) {
                throw new IllegalArgumentException("Mismatched parentheses");
            }
            output.add(operatorStack.pop());
        }
        
        return output;
    }
    
    // Evaluate postfix expression
    public static double evaluatePostfix(List<String> postfix) {
        Stack<Double> stack = new Stack<>();
        
        for (String token : postfix) {
            if (token.matches("\\d+\\.\\d+|\\d+")) {
                // Numbers go to stack
                stack.push(Double.parseDouble(token));
            } else if (isOperator(token)) {
                // Operator processing
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Invalid expression");
                }
                double b = stack.pop();
                double a = stack.pop();
                
                switch (token) {
                    case "+":
                        stack.push(a + b);
                        break;
                    case "-":
                        stack.push(a - b);
                        break;
                    case "*":
                        stack.push(a * b);
                        break;
                    case "/":
                        if (Math.abs(b) < 1e-10) {
                            throw new ArithmeticException("Division by zero");
                        }
                        stack.push(a / b);
                        break;
                    case "%":
                        stack.push(a % b);
                        break;
                    case "^":
                        stack.push(Math.pow(a, b));
                        break;
                }
            } else if (isFunction(token)) {
                // Function processing
                if (stack.isEmpty()) {
                    throw new IllegalArgumentException("Invalid expression");
                }
                double value = stack.pop();
                
                switch (token) {
                    case "sin":
                        stack.push(ScientificFunctions.sin(value, isDegree));
                        break;
                    case "cos":
                        stack.push(ScientificFunctions.cos(value, isDegree));
                        break;
                    case "tan":
                        stack.push(ScientificFunctions.tan(value, isDegree));
                        break;
                    case "asin":
                        stack.push(ScientificFunctions.asin(value));
                        break;
                    case "acos":
                        stack.push(ScientificFunctions.acos(value));
                        break;
                    case "atan":
                        stack.push(ScientificFunctions.atan(value));
                        break;
                    case "log":
                        stack.push(ScientificFunctions.log(value));
                        break;
                    case "ln":
                        stack.push(ScientificFunctions.ln(value));
                        break;
                    case "sqrt":
                        stack.push(ScientificFunctions.sqrt(value));
                        break;
                    case "square":
                        stack.push(ScientificFunctions.square(value));
                        break;
                    case "cube":
                        stack.push(ScientificFunctions.cube(value));
                        break;
                    case "factorial":
                        stack.push(ScientificFunctions.factorial(value));
                        break;
                    case "tenPower":
                        stack.push(ScientificFunctions.tenPower(value));
                        break;
                    case "twoPower":
                        stack.push(ScientificFunctions.twoPower(value));
                        break;
                    case "power":
                        if (stack.isEmpty()) {
                            throw new IllegalArgumentException("Power function needs two arguments");
                        }
                        double base = stack.pop();
                        stack.push(ScientificFunctions.power(base, value));
                        break;
                }
            }
        }
        
        if (stack.size() != 1) {
            throw new IllegalArgumentException("Invalid expression");
        }
        
        return stack.pop();
    }
    
    // Main calculation method
    public static double calculate(String expression) {
        try {
            List<String> tokens = tokenize(expression);
            List<String> postfix = infixToPostfix(tokens);
            return evaluatePostfix(postfix);
        } catch (Exception e) {
            throw new RuntimeException("Error calculating expression: " + e.getMessage(), e);
        }
    }
}