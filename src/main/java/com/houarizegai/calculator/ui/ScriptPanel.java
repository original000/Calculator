package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.util.ColorUtil;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ScriptPanel extends JPanel {
    private static final String FONT_NAME = "Comic Sans MS";
    
    private JTextArea scriptInput;
    private JTextArea scriptOutput;
    private JTable variablesTable;
    private DefaultTableModel variablesTableModel;
    private JButton btnRun;
    private JButton btnSave;
    private JButton btnLoad;
    private JButton btnClear;
    private JButton btnCopyResult;
    
    // Script engine variables
    private Map<String, Double> variables;
    private Map<String, Function> functions;
    
    public ScriptPanel() {
        variables = new HashMap<>();
        functions = new HashMap<>();
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Create main split pane
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // Left panel: script input
        JPanel inputPanel = new JPanel(new BorderLayout());
        scriptInput = new JTextArea();
        scriptInput.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        scriptInput.setLineWrap(true);
        scriptInput.setWrapStyleWord(true);
        JScrollPane inputScrollPane = new JScrollPane(scriptInput);
        inputPanel.add(inputScrollPane, BorderLayout.CENTER);
        
        // Right panel: output and variables
        JPanel outputPanel = new JPanel(new BorderLayout());
        
        JSplitPane outputSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        
        // Output area
        scriptOutput = new JTextArea();
        scriptOutput.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        scriptOutput.setEditable(false);
        scriptOutput.setLineWrap(true);
        scriptOutput.setWrapStyleWord(true);
        JScrollPane outputScrollPane = new JScrollPane(scriptOutput);
        outputSplitPane.setTopComponent(outputScrollPane);
        
        // Variables table
        variablesTableModel = new DefaultTableModel(new String[] {"Variable", "Value"}, 0);
        variablesTable = new JTable(variablesTableModel);
        variablesTable.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        JScrollPane tableScrollPane = new JScrollPane(variablesTable);
        outputSplitPane.setBottomComponent(tableScrollPane);
        
        outputSplitPane.setDividerLocation(200);
        outputPanel.add(outputSplitPane, BorderLayout.CENTER);
        
        // Add input and output panels to main split pane
        mainSplitPane.setLeftComponent(inputPanel);
        mainSplitPane.setRightComponent(outputPanel);
        mainSplitPane.setDividerLocation(400);
        
        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        btnRun = new JButton("Run");
        btnRun.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnRun.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runScript();
            }
        });
        
        btnSave = new JButton("Save Script");
        btnSave.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveScript();
            }
        });
        
        btnLoad = new JButton("Load Script");
        btnLoad.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnLoad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadScript();
            }
        });
        
        btnClear = new JButton("Clear");
        btnClear.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearScript();
            }
        });
        
        btnCopyResult = new JButton("Copy Result");
        btnCopyResult.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnCopyResult.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                copyResult();
            }
        });
        
        buttonPanel.add(btnRun);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnLoad);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnCopyResult);
        
        // Add main split pane and button panel to script panel
        add(mainSplitPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void runScript() {
        String script = scriptInput.getText();
        String[] lines = script.split("\\n");
        
        variables.clear();
        functions.clear();
        scriptOutput.setText("");
        variablesTableModel.setRowCount(0);
        
        double lastResult = 0;
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            
            if (line.isEmpty() || line.startsWith("//")) {
                // Skip empty lines and comments
                continue;
            }
            
            try {
                if (line.contains("=")) {
                    // Assignment or function definition
                    String[] parts = line.split("=", 2);
                    String left = parts[0].trim();
                    String right = parts[1].trim();
                    
                    if (left.contains("(")) {
                        // Function definition
                        String functionName = left.substring(0, left.indexOf("("));
                        String parametersStr = left.substring(left.indexOf("(") + 1, left.indexOf(")"));
                        String[] parameters = parametersStr.split(",");
                        
                        for (int j = 0; j < parameters.length; j++) {
                            parameters[j] = parameters[j].trim();
                        }
                        
                        functions.put(functionName, new Function(parameters, right));
                        variablesTableModel.addRow(new Object[] {functionName, "Function"});
                    } else {
                        // Variable assignment
                        double value = evaluateExpression(right);
                        variables.put(left, value);
                        variablesTableModel.addRow(new Object[] {left, value});
                        lastResult = value;
                    }
                } else {
                    // Expression evaluation
                    double value = evaluateExpression(line);
                    scriptOutput.append("Result: " + value + "\n");
                    lastResult = value;
                }
            } catch (Exception e) {
                scriptOutput.append("Error at line " + (i + 1) + ": " + e.getMessage() + "\n");
                return;
            }
        }
        
        // Display the last result
        scriptOutput.append("\nFinal Result: " + lastResult + "\n");
    }
    
    private double evaluateExpression(String expression) throws Exception {
        // Remove all whitespace
        expression = expression.replaceAll("\\s+", "");
        
        // Evaluate parentheses first
        while (expression.contains("(")) {
            int start = expression.lastIndexOf("(");
            int end = expression.indexOf(")", start);
            
            if (end == -1) {
                throw new Exception("Unmatched parentheses");
            }
            
            String subExpression = expression.substring(start + 1, end);
            double value = evaluateExpression(subExpression);
            
            expression = expression.substring(0, start) + "(" + value + ")" + expression.substring(end + 1);
        }
        
        // Evaluate functions
        expression = evaluateFunctions(expression);
        
        // Evaluate exponentiation
        while (expression.contains("^")) {
            int index = expression.indexOf("^");
            
            double left = getLeftValue(expression, index);
            double right = getRightValue(expression, index);
            
            double result = Math.pow(left, right);
            
            int leftIndex = expression.lastIndexOf("+", index - 1);
            leftIndex = Math.max(leftIndex, expression.lastIndexOf("-", index - 1));
            leftIndex = Math.max(leftIndex, expression.lastIndexOf("*", index - 1));
            leftIndex = Math.max(leftIndex, expression.lastIndexOf("/", index - 1));
            leftIndex = Math.max(leftIndex, -1);
            
            int rightIndex = expression.indexOf("+", index + 1);
            rightIndex = (rightIndex == -1) ? expression.indexOf("-", index + 1) : rightIndex;
            rightIndex = (rightIndex == -1) ? expression.indexOf("*", index + 1) : rightIndex;
            rightIndex = (rightIndex == -1) ? expression.indexOf("/", index + 1) : rightIndex;
            rightIndex = (rightIndex == -1) ? expression.length() : rightIndex;
            
            expression = expression.substring(0, leftIndex + 1) + result + expression.substring(rightIndex);
        }
        
        // Evaluate multiplication and division
        while (expression.contains("*") || expression.contains("/")) {
            int mulIndex = expression.indexOf("*");
            int divIndex = expression.indexOf("/");
            
            int index = -1;
            if (mulIndex == -1) {
                index = divIndex;
            } else if (divIndex == -1) {
                index = mulIndex;
            } else {
                index = Math.min(mulIndex, divIndex);
            }
            
            double left = getLeftValue(expression, index);
            double right = getRightValue(expression, index);
            
            double result = 0;
            if (expression.charAt(index) == '*') {
                result = left * right;
            } else {
                if (right == 0) {
                    throw new Exception("Division by zero");
                }
                result = left / right;
            }
            
            int leftIndex = expression.lastIndexOf("+", index - 1);
            leftIndex = Math.max(leftIndex, expression.lastIndexOf("-", index - 1));
            leftIndex = Math.max(leftIndex, -1);
            
            int rightIndex = expression.indexOf("+", index + 1);
            rightIndex = (rightIndex == -1) ? expression.indexOf("-", index + 1) : rightIndex;
            rightIndex = (rightIndex == -1) ? expression.length() : rightIndex;
            
            expression = expression.substring(0, leftIndex + 1) + result + expression.substring(rightIndex);
        }
        
        // Evaluate addition and subtraction
        while (expression.contains("+") || expression.contains("-") && expression.length() > 1) {
            // Find the first operator that is not the unary minus at the beginning
            int addIndex = expression.indexOf("+", 1);
            int subIndex = expression.indexOf("-", 1);
            
            int index = -1;
            if (addIndex == -1) {
                index = subIndex;
            } else if (subIndex == -1) {
                index = addIndex;
            } else {
                index = Math.min(addIndex, subIndex);
            }
            
            if (index == -1) {
                // Only unary minus left
                break;
            }
            
            double left = getLeftValue(expression, index);
            double right = getRightValue(expression, index);
            
            double result = 0;
            if (expression.charAt(index) == '+') {
                result = left + right;
            } else {
                result = left - right;
            }
            
            int leftIndex = -1; // Start of the expression
            
            int rightIndex = expression.indexOf("+", index + 1);
            rightIndex = (rightIndex == -1) ? expression.indexOf("-", index + 1) : rightIndex;
            rightIndex = (rightIndex == -1) ? expression.length() : rightIndex;
            
            expression = expression.substring(0, leftIndex + 1) + result + expression.substring(rightIndex);
        }
        
        // Parse the final result
        try {
            return Double.parseDouble(expression);
        } catch (NumberFormatException e) {
            throw new Exception("Invalid expression: " + expression);
        }
    }
    
    private String evaluateFunctions(String expression) throws Exception {
        // Check for built-in functions and user-defined functions
        String[] builtInFunctions = {"sin", "cos", "tan", "log", "exp", "pow", "sqrt", "abs"};
        boolean changed = true;
        
        while (changed) {
            changed = false;
            
            for (String functionName : builtInFunctions) {
                while (expression.contains(functionName + "(")) {
                    int start = expression.indexOf(functionName + "(");
                    int end = findMatchingParenthesis(expression, start + functionName.length() + 1);
                    
                    if (end == -1) {
                        throw new Exception("Unmatched parentheses in function call");
                    }
                    
                    String argumentsStr = expression.substring(start + functionName.length() + 1, end);
                    double[] arguments = parseArguments(argumentsStr);
                    
                    double result = 0;
                    switch (functionName) {
                        case "sin":
                            if (arguments.length != 1) {
                                throw new Exception("sin function requires exactly 1 argument");
                            }
                            result = Math.sin(arguments[0]);
                            break;
                        case "cos":
                            if (arguments.length != 1) {
                                throw new Exception("cos function requires exactly 1 argument");
                            }
                            result = Math.cos(arguments[0]);
                            break;
                        case "tan":
                            if (arguments.length != 1) {
                                throw new Exception("tan function requires exactly 1 argument");
                            }
                            result = Math.tan(arguments[0]);
                            break;
                        case "log":
                            if (arguments.length != 1) {
                                throw new Exception("log function requires exactly 1 argument");
                            }
                            if (arguments[0] <= 0) {
                                throw new Exception("log function requires positive argument");
                            }
                            result = Math.log(arguments[0]);
                            break;
                        case "exp":
                            if (arguments.length != 1) {
                                throw new Exception("exp function requires exactly 1 argument");
                            }
                            result = Math.exp(arguments[0]);
                            break;
                        case "pow":
                            if (arguments.length != 2) {
                                throw new Exception("pow function requires exactly 2 arguments");
                            }
                            result = Math.pow(arguments[0], arguments[1]);
                            break;
                        case "sqrt":
                            if (arguments.length != 1) {
                                throw new Exception("sqrt function requires exactly 1 argument");
                            }
                            if (arguments[0] < 0) {
                                throw new Exception("sqrt function requires non-negative argument");
                            }
                            result = Math.sqrt(arguments[0]);
                            break;
                        case "abs":
                            if (arguments.length != 1) {
                                throw new Exception("abs function requires exactly 1 argument");
                            }
                            result = Math.abs(arguments[0]);
                            break;
                    }
                    
                    expression = expression.substring(0, start) + result + expression.substring(end + 1);
                    changed = true;
                }
            }
            
            // Evaluate user-defined functions
            for (String functionName : functions.keySet()) {
                while (expression.contains(functionName + "(")) {
                    int start = expression.indexOf(functionName + "(");
                    int end = findMatchingParenthesis(expression, start + functionName.length() + 1);
                    
                    if (end == -1) {
                        throw new Exception("Unmatched parentheses in function call");
                    }
                    
                    String argumentsStr = expression.substring(start + functionName.length() + 1, end);
                    double[] arguments = parseArguments(argumentsStr);
                    
                    Function function = functions.get(functionName);
                    if (arguments.length != function.getParameters().length) {
                        throw new Exception("Function " + functionName + " requires exactly " + function.getParameters().length + " arguments");
                    }
                    
                    // Replace parameters with arguments in the function body
                    String functionBody = function.getBody();
                    for (int i = 0; i < function.getParameters().length; i++) {
                        functionBody = functionBody.replaceAll(function.getParameters()[i], String.valueOf(arguments[i]));
                    }
                    
                    // Evaluate the function body
                    double result = evaluateExpression(functionBody);
                    
                    expression = expression.substring(0, start) + result + expression.substring(end + 1);
                    changed = true;
                }
            }
        }
        
        return expression;
    }
    
    private double[] parseArguments(String argumentsStr) throws Exception {
        if (argumentsStr.trim().isEmpty()) {
            return new double[0];
        }
        
        // Split arguments while ignoring commas inside parentheses
        String[] arguments = argumentsStr.split(",(?![^()]*\\))");
        double[] result = new double[arguments.length];
        
        for (int i = 0; i < arguments.length; i++) {
            result[i] = evaluateExpression(arguments[i].trim());
        }
        
        return result;
    }
    
    private int findMatchingParenthesis(String expression, int startIndex) {
        int count = 1;
        
        for (int i = startIndex; i < expression.length(); i++) {
            if (expression.charAt(i) == '(') {
                count++;
            } else if (expression.charAt(i) == ')') {
                count--;
                
                if (count == 0) {
                    return i;
                }
            }
        }
        
        return -1; // No matching parenthesis found
    }
    
    private double getLeftValue(String expression, int index) throws Exception {
        int start = index - 1;
        while (start >= 0) {
            char c = expression.charAt(start);
            if (!Character.isDigit(c) && c != '.' && c != '-' && c != 'e') {
                // Check if '-' is unary minus
                if (c == '-' && (start == 0 || !Character.isDigit(expression.charAt(start - 1)) && expression.charAt(start - 1) != '.' && expression.charAt(start - 1) != 'e')) {
                    // Unary minus, continue
                } else {
                    break;
                }
            }
            start--;
        }
        
        String leftStr = expression.substring(start + 1, index);
        return evaluateExpression(leftStr);
    }
    
    private double getRightValue(String expression, int index) throws Exception {
        int end = index + 1;
        while (end < expression.length()) {
            char c = expression.charAt(end);
            if (!Character.isDigit(c) && c != '.' && c != '-' && c != 'e') {
                // Check if '-' is unary minus
                if (c == '-' && (end == index + 1 || !Character.isDigit(expression.charAt(end - 1)) && expression.charAt(end - 1) != '.' && expression.charAt(end - 1) != 'e')) {
                    // Unary minus, continue
                } else {
                    break;
                }
            }
            end++;
        }
        
        String rightStr = expression.substring(index + 1, end);
        return evaluateExpression(rightStr);
    }
    
    private void saveScript() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Calculator Script (*.calc)", "calc"));
        int result = fileChooser.showSaveDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".calc")) {
                file = new File(file.getParent(), file.getName() + ".calc");
            }
            
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(scriptInput.getText());
                JOptionPane.showMessageDialog(this, "Script saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving script: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadScript() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Calculator Script (*.calc)", "calc"));
        int result = fileChooser.showOpenDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                StringBuilder content = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
                
                scriptInput.setText(content.toString());
                JOptionPane.showMessageDialog(this, "Script loaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error loading script: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void clearScript() {
        scriptInput.setText("");
        scriptOutput.setText("");
        variablesTableModel.setRowCount(0);
        variables.clear();
        functions.clear();
    }
    
    private void copyResult() {
        String result = scriptOutput.getText();
        if (!result.isEmpty()) {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            Transferable transferable = new StringSelection(result);
            clipboard.setContents(transferable, null);
            JOptionPane.showMessageDialog(this, "Result copied to clipboard!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "No result to copy!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void applyTheme(Theme theme) {
        setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        
        // Set button colors
        btnRun.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnSave.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnLoad.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnClear.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnCopyResult.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        
        btnRun.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnSave.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnLoad.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnClear.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnCopyResult.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
    }
    
    // Inner class to represent a user-defined function
    private class Function {
        private String[] parameters;
        private String body;
        
        public Function(String[] parameters, String body) {
            this.parameters = parameters;
            this.body = body;
        }
        
        public String[] getParameters() {
            return parameters;
        }
        
        public String getBody() {
            return body;
        }
    }
}