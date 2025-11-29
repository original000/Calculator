package com.houarizegai.calculator.util;

import java.util.*;
import java.util.regex.*;

public class ScriptEngine {
    private Map<String, Double> variables = new HashMap<>();
    private Map<String, Function> functions = new HashMap<>();
    private List<String> errorMessages = new ArrayList<>();
    private int errorLine = -1;
    
    public interface Function {
        double evaluate(double... args);
    }
    
    public boolean executeScript(String script) {
        if (script == null || script.trim().isEmpty()) {
            return true;
        }

        variables.clear();
        functions.clear();
        errorMessages.clear();
        errorLine = -1;

        String[] lines = script.split("\\n");
        for (int lineNum = 0; lineNum < lines.length; lineNum++) {
            String line = lines[lineNum].trim();
            if (line.isEmpty() || line.startsWith("//")) {
                continue; // Skip empty lines and comments
            }

            try {
                int equalsIndex = line.indexOf('=');
                if (equalsIndex != -1) {
                    // Extract left side (variable name or function name)
                    String leftSide = line.substring(0, equalsIndex).trim();
                    
                    // Check if left side contains parentheses to determine if it's a function definition
                    int openParenIndex = leftSide.indexOf('(');
                    int closeParenIndex = leftSide.indexOf(')');
                    
                    if (openParenIndex != -1 && closeParenIndex > openParenIndex && closeParenIndex == leftSide.length() - 1) {
                        // This is a function definition: f(x) = expression
                        parseFunctionDefinition(line);
                    } else {
                        // This is a variable assignment: var = value
                        parseVariableDefinition(line);
                    }
                } else {
                    // This is an expression to evaluate
                    double result = parseExpression(line);
                    // Store the result in a special variable for display
                    variables.put("_result", result);
                }
            } catch (Exception e) {
                errorMessages.add(e.getMessage());
                errorLine = lineNum + 1; // Line numbers start from 1
                return false;
            }
        }
        return true;
    }
    
    private void parseVariableDefinition(String line) {
        int eqIndex = line.indexOf('=');
        if (eqIndex == -1) {
            throw new IllegalArgumentException("Invalid variable definition");
        }
        
        String varName = line.substring(0, eqIndex).trim();
        String expr = line.substring(eqIndex + 1).trim();
        
        if (!isValidIdentifier(varName)) {
            throw new IllegalArgumentException("Invalid variable name: " + varName);
        }
        
        double value = evaluateExpression(expr);
        variables.put(varName, value);
    }
    
    private void parseFunctionDefinition(String line) {
        int eqIndex = line.indexOf('=');
        if (eqIndex == -1) {
            throw new IllegalArgumentException("Invalid function definition");
        }
        
        String funcDef = line.substring(0, eqIndex).trim();
        String expr = line.substring(eqIndex + 1).trim();
        
        // Match function name and parameters
        Pattern pattern = Pattern.compile("([a-zA-Z_]\\w*)\\s*\\((.*?)\\)");
        Matcher matcher = pattern.matcher(funcDef);
        
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid function syntax: " + funcDef);
        }
        
        String funcName = matcher.group(1);
        String[] paramNames = Arrays.stream(matcher.group(2).split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
        
        functions.put(funcName, args -> {
            if (args.length != paramNames.length) {
                throw new IllegalArgumentException("Function " + funcName + " expects " + paramNames.length + " arguments, got " + args.length);
            }
            
            // Save current variable state
            Map<String, Double> savedVariables = new HashMap<>(variables);
            
            try {
                // Set parameter values
                for (int i = 0; i < paramNames.length; i++) {
                    variables.put(paramNames[i], args[i]);
                }
                
                // Calculate expression
                return evaluateExpression(expr);
            } finally {
                // Restore variable state
                variables.putAll(savedVariables);
            }
        });
    }
    
    private double parseExpression(String line) {
        return evaluateExpression(line);
    }
    
    private double evaluateExpression(String expr) {
        return evaluate(expr);
    }
    
    private double evaluate(String expr) {
        // Remove all whitespace characters
        expr = expr.replaceAll("\\s+", "");
        
        // Handle parentheses and function calls recursively
        while (true) {
            int openParen = expr.lastIndexOf('(');
            if (openParen == -1) {
                break; // No more parentheses to process
            }
            
            int closeParen = expr.indexOf(')', openParen);
            if (closeParen == -1) {
                throw new IllegalArgumentException("Unmatched parenthesis");
            }
            
            // Evaluate the expression inside parentheses
            String inside = expr.substring(openParen + 1, closeParen);
            double insideResult = evaluate(inside);
            
            // Check if it's a function call
            int funcStart = openParen;
            while (funcStart > 0 && (Character.isLetterOrDigit(expr.charAt(funcStart - 1)) || expr.charAt(funcStart - 1) == '_')) {
                funcStart--;
            }
            
            double result;
            if (funcStart < openParen) {
                // It's a function call
                String funcName = expr.substring(funcStart, openParen);
                result = callFunction(funcName, insideResult);
                // Replace function call with its result
                expr = expr.substring(0, funcStart) + result + expr.substring(closeParen + 1);
            } else {
                // Just parentheses, replace with the evaluated result
                expr = expr.substring(0, openParen) + insideResult + expr.substring(closeParen + 1);
            }
        }
        
        // Handle unary minus
        if (expr.startsWith("-")) {
            expr = "0" + expr;
        }
        
        // Handle power operation (^)
        Pattern powPattern = Pattern.compile("([+-]?\\d*\\.?\\d+|[a-zA-Z_]\\w*|\\w+)\\^([+-]?\\d*\\.?\\d+|[a-zA-Z_]\\w*|\\w+)");
        while (true) {
            Matcher powMatcher = powPattern.matcher(expr);
            if (!powMatcher.find()) {
                break; // No more power operations
            }
            
            double base = getValue(powMatcher.group(1));
            double exp = getValue(powMatcher.group(2));
            double powResult = Math.pow(base, exp);
            
            // Replace the power operation with its result
            expr = expr.substring(0, powMatcher.start()) + powResult + expr.substring(powMatcher.end());
        }
        
        // Handle multiplication, division, modulus
        StringTokenizer st = new StringTokenizer(expr, "*/%", true);
        List<String> tokens = new ArrayList<>();
        while (st.hasMoreTokens()) {
            tokens.add(st.nextToken());
        }
        
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Empty expression");
        }
        
        double result = getValue(tokens.get(0));
        for (int i = 1; i < tokens.size(); i += 2) {
            if (i + 1 >= tokens.size()) {
                throw new IllegalArgumentException("Invalid expression format");
            }
            
            String op = tokens.get(i);
            double value = getValue(tokens.get(i + 1));
            
            switch (op) {
                case "*":
                    result *= value;
                    break;
                case "/":
                    if (value == 0) {
                        throw new IllegalArgumentException("Division by zero");
                    }
                    result /= value;
                    break;
                case "%":
                    result %= value;
                    break;
                default:
                    throw new IllegalArgumentException("Unknown operator: " + op);
            }
        }
        
        // Handle addition and subtraction
        String tempExpr = String.valueOf(result);
        // Find all '+' and '-' that are not part of a number
        Pattern addSubPattern = Pattern.compile("(?<!\\d)([+-])|([+-])(?=\\d+(?:\\.\\d+)?$)");
        Matcher addSubMatcher = addSubPattern.matcher(tempExpr);
        
        if (addSubMatcher.find()) {
            List<String> parts = new ArrayList<>();
            int lastIndex = 0;
            
            do {
                int start = addSubMatcher.start();
                if (start > lastIndex) {
                    parts.add(tempExpr.substring(lastIndex, start));
                }
                parts.add(addSubMatcher.group());
                lastIndex = addSubMatcher.end();
            } while (addSubMatcher.find());
            
            if (lastIndex < tempExpr.length()) {
                parts.add(tempExpr.substring(lastIndex));
            }
            
            // Process the parts
            result = Double.parseDouble(parts.get(0));
            for (int i = 1; i < parts.size(); i += 2) {
                if (i + 1 >= parts.size()) {
                    break;
                }
                
                String op = parts.get(i);
                double value = Double.parseDouble(parts.get(i + 1));
                
                if (op.equals("+")) {
                    result += value;
                } else if (op.equals("-")) {
                    result -= value;
                }
            }
        }
        
        return result;
    }
    
    private double getValue(String token) {
        if (token.matches("[+-]?\\d*\\.?\\d+")) {
            return Double.parseDouble(token);
        } else if (variables.containsKey(token)) {
            return variables.get(token);
        } else {
            throw new IllegalArgumentException("Undefined variable: " + token);
        }
    }
    
    private double callFunction(String funcName, double arg) {
        if (functions.containsKey(funcName)) {
            return functions.get(funcName).evaluate(arg);
        }
        
        // Built-in functions
        switch (funcName) {
            case "sin":
                return Math.sin(arg);
            case "cos":
                return Math.cos(arg);
            case "tan":
                return Math.tan(arg);
            case "log":
                return Math.log(arg);
            case "exp":
                return Math.exp(arg);
            case "sqrt":
                return Math.sqrt(arg);
            case "abs":
                return Math.abs(arg);
            default:
                throw new IllegalArgumentException("Undefined function: " + funcName);
        }
    }
    
    private boolean isValidIdentifier(String name) {
        return name.matches("[a-zA-Z_]\\w*");
    }
    
    public Map<String, Double> getVariables() {
        return new HashMap<>(variables);
    }
    
    public Map<String, Function> getFunctions() {
        return new HashMap<>(functions);
    }
    
    public List<String> getErrorMessages() {
        return new ArrayList<>(errorMessages);
    }
    
    public int getErrorLine() {
        return errorLine;
    }
}