package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

public class CalculatorUI {

    private static final String FONT_NAME = "Comic Sans MS";
    private static final String DOUBLE_OR_NUMBER_REGEX = "([-]?\\d+[.]\\d*)|(\\d+)|(-\\d+)";
    private static final String APPLICATION_TITLE = "Calculator";
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    private static final int BUTTON_WIDTH = 80;
    private static final int BUTTON_HEIGHT = 70;
    private static final int MARGIN_X = 20;
    private static final int MARGIN_Y = 60;

    private final JFrame window;
    private JComboBox<String> comboCalculatorType;
    private JComboBox<String> comboTheme;
    private JTextField inputScreen;
    private JButton btnC;
    private JButton btnBack;
    private JButton btnMod;
    private JButton btnDiv;
    private JButton btnMul;
    private JButton btnSub;
    private JButton btnAdd;
    private JButton btn0;
    private JButton btn1;
    private JButton btn2;
    private JButton btn3;
    private JButton btn4;
    private JButton btn5;
    private JButton btn6;
    private JButton btn7;
    private JButton btn8;
    private JButton btn9;
    private JButton btnPoint;
    private JButton btnEqual;
    private JButton btnRoot;
    private JButton btnPower;
    private JButton btnLog;

    // Script tab components
    private JTabbedPane tabbedPane;
    private JTextArea scriptInput;
    private JTextArea scriptOutput;
    private JTable variablesTable;
    private DefaultTableModel variablesTableModel;
    private JButton btnRun;
    private JButton btnSave;
    private JButton btnLoad;
    private JButton btnClear;
    private JButton btnCopy;
    private Highlighter highlighter;
    private Object highlighterTag;

    private char selectedOperator = ' ';
    private boolean go = true; // For calculate with Opt != (=)
    private boolean addToDisplay = true; // Connect numbers in display
    private double typedValue = 0;

    private final Map<String, Theme> themesMap;
    private final Map<String, Double> variables = new HashMap<>();
    private final Map<String, FunctionDefinition> functions = new HashMap<>();

    public CalculatorUI() {
        themesMap = ThemeLoader.loadThemes();

        window = new JFrame(APPLICATION_TITLE);
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setLocationRelativeTo(null);

        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        // Create standard calculator panel
        JPanel calculatorPanel = new JPanel();
        calculatorPanel.setLayout(null);
        int[] columns = {MARGIN_X, MARGIN_X + 90, MARGIN_X + 90 * 2, MARGIN_X + 90 * 3, MARGIN_X + 90 * 4};
        int[] rows = {MARGIN_Y, MARGIN_Y + 100, MARGIN_Y + 100 + 80, MARGIN_Y + 100 + 80 * 2, MARGIN_Y + 100 + 80 * 3, MARGIN_Y + 100 + 80 * 4};
        initInputScreen(columns, rows, calculatorPanel);
        initButtons(columns, rows, calculatorPanel);
        initCalculatorTypeSelector(calculatorPanel);
        initThemeSelector(calculatorPanel);

        // Create script panel
        JPanel scriptPanel = new JPanel();
        scriptPanel.setLayout(null);
        initScriptComponents(scriptPanel);

        // Add tabs to tabbed pane
        tabbedPane.addTab("Calculator", calculatorPanel);
        tabbedPane.addTab("Script", scriptPanel);

        window.add(tabbedPane);
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // 确保所有UI组件都创建后再应用主题
        if (themesMap.entrySet().iterator().hasNext()) {
            applyTheme(themesMap.entrySet().iterator().next().getValue());
        }
        
        window.setVisible(true);
    }

    public double calculate(double firstNumber, double secondNumber, char operator) {
        switch (operator) {
            case '+':
                return firstNumber + secondNumber;
            case '-':
                return firstNumber - secondNumber;
            case '*':
                return firstNumber * secondNumber;
            case '/':
                return firstNumber / secondNumber;
            case '%':
                return firstNumber % secondNumber;
            case '^':
                return Math.pow(firstNumber, secondNumber);
            default:
                return secondNumber;
        }
    }

    private void initThemeSelector(JPanel panel) {
        comboTheme = createComboBox(themesMap.keySet().toArray(new String[0]), 230, 30, "Theme");
        comboTheme.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;

            String selectedTheme = (String) event.getItem();
            applyTheme(themesMap.get(selectedTheme));
        });

        panel.add(comboTheme);
    }

    private void initInputScreen(int[] columns, int[] rows, JPanel panel) {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(columns[0], rows[0], 350, 70);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        panel.add(inputScreen);
    }

    private void initCalculatorTypeSelector(JPanel panel) {
        comboCalculatorType = createComboBox(new String[]{"Standard", "Scientific"}, 20, 30, "Calculator type");
        comboCalculatorType.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;

            String selectedItem = (String) event.getItem();
            switch (selectedItem) {
                case "Standard":
                    window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
                    btnRoot.setVisible(false);
                    btnPower.setVisible(false);
                    btnLog.setVisible(false);
                    break;
                case "Scientific":
                    window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
                    btnRoot.setVisible(true);
                    btnPower.setVisible(true);
                    btnLog.setVisible(true);
                    break;
            }
        });
        panel.add(comboCalculatorType);
    }

    private void initButtons(int[] columns, int[] rows, JPanel panel) {
        btnC = createButton("C", columns[0], rows[1], panel);
        btnC.addActionListener(event -> {
            inputScreen.setText("0");
            selectedOperator = ' ';
            typedValue = 0;
        });

        btnBack = createButton("<-", columns[1], rows[1], panel);
        btnBack.addActionListener(event -> {
            String str = inputScreen.getText();
            StringBuilder str2 = new StringBuilder();
            for (int i = 0; i < (str.length() - 1); i++) {
                str2.append(str.charAt(i));
            }
            if (str2.toString().equals("")) {
                inputScreen.setText("0");
            } else {
                inputScreen.setText(str2.toString());
            }
        });

        btnMod = createButton("%", columns[2], rows[1], panel);
        btnMod.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()) || !go)
                return;

            typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
            if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                inputScreen.setText(String.valueOf((int) typedValue));
            } else {
                inputScreen.setText(String.valueOf(typedValue));
            }
            selectedOperator = '%';
            go = false;
            addToDisplay = false;
        });

        btnDiv = createButton("/", columns[3], rows[1], panel);
        btnDiv.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '/';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '/';
            }
        });

        btn7 = createButton("7", columns[0], rows[2], panel);
        btn7.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("7");
                } else {
                    inputScreen.setText(inputScreen.getText() + "7");
                }
            } else {
                inputScreen.setText("7");
                addToDisplay = true;
            }
            go = true;
        });

        btn8 = createButton("8", columns[1], rows[2], panel);
        btn8.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("8");
                } else {
                    inputScreen.setText(inputScreen.getText() + "8");
                }
            } else {
                inputScreen.setText("8");
                addToDisplay = true;
            }
            go = true;
        });

        btn9 = createButton("9", columns[2], rows[2], panel);
        btn9.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("9");
                } else {
                    inputScreen.setText(inputScreen.getText() + "9");
                }
            } else {
                inputScreen.setText("9");
                addToDisplay = true;
            }
            go = true;
        });

        btnMul = createButton("*", columns[3], rows[2], panel);
        btnMul.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '*';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '*';
            }
        });

        btn4 = createButton("4", columns[0], rows[3], panel);
        btn4.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("4");
                } else {
                    inputScreen.setText(inputScreen.getText() + "4");
                }
            } else {
                inputScreen.setText("4");
                addToDisplay = true;
            }
            go = true;
        });

        btn5 = createButton("5", columns[1], rows[3], panel);
        btn5.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("5");
                } else {
                    inputScreen.setText(inputScreen.getText() + "5");
                }
            } else {
                inputScreen.setText("5");
                addToDisplay = true;
            }
            go = true;
        });

        btn6 = createButton("6", columns[2], rows[3], panel);
        btn6.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("6");
                } else {
                    inputScreen.setText(inputScreen.getText() + "6");
                }
            } else {
                inputScreen.setText("6");
                addToDisplay = true;
            }
            go = true;
        });

        btnSub = createButton("-", columns[3], rows[3], panel);
        btnSub.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }

                selectedOperator = '-';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '-';
            }
        });

        btn1 = createButton("1", columns[0], rows[4], panel);
        btn1.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("1");
                } else {
                    inputScreen.setText(inputScreen.getText() + "1");
                }
            } else {
                inputScreen.setText("1");
                addToDisplay = true;
            }
            go = true;
        });

        btn2 = createButton("2", columns[1], rows[4], panel);
        btn2.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("2");
                } else {
                    inputScreen.setText(inputScreen.getText() + "2");
                }
            } else {
                inputScreen.setText("2");
                addToDisplay = true;
            }
            go = true;
        });

        btn3 = createButton("3", columns[2], rows[4], panel);
        btn3.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("3");
                } else {
                    inputScreen.setText(inputScreen.getText() + "3");
                }
            } else {
                inputScreen.setText("3");
                addToDisplay = true;
            }
            go = true;
        });

        btnAdd = createButton("+", columns[3], rows[4], panel);
        btnAdd.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '+';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '+';
            }
        });

        btnPoint = createButton(".", columns[0], rows[5], panel);
        btnPoint.addActionListener(event -> {
            if (addToDisplay) {
                if (!inputScreen.getText().contains(".")) {
                    inputScreen.setText(inputScreen.getText() + ".");
                }
            } else {
                inputScreen.setText("0.");
                addToDisplay = true;
            }
            go = true;
        });

        btn0 = createButton("0", columns[1], rows[5], panel);
        btn0.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("0");
                } else {
                    inputScreen.setText(inputScreen.getText() + "0");
                }
            } else {
                inputScreen.setText("0");
                addToDisplay = true;
            }
            go = true;
        });

        btnEqual = createButton("=", columns[2], rows[5], panel);
        btnEqual.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '=';
                addToDisplay = false;
            }
        });
        btnEqual.setSize(2 * BUTTON_WIDTH + 10, BUTTON_HEIGHT);

        btnRoot = createButton("√", columns[4], rows[1], panel);
        btnRoot.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = Math.sqrt(Double.parseDouble(inputScreen.getText()));
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '√';
                addToDisplay = false;
            }
        });
        btnRoot.setVisible(false);

        btnPower = createButton("pow", columns[4], rows[2], panel);
        btnPower.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '^';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '^';
            }
        });
        btnPower.setFont(new Font("Comic Sans MS", Font.PLAIN, 24));
        btnPower.setVisible(false);

        btnLog = createButton("ln", columns[4], rows[3], panel);
        btnLog.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = Math.log(Double.parseDouble(inputScreen.getText()));
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = 'l';
                addToDisplay = false;
            }
        });
        btnLog.setVisible(false);
    }

    private JComboBox<String> createComboBox(String[] items, int x, int y, String toolTip) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBounds(x, y, 140, 25);
        combo.setToolTipText(toolTip);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return combo;
    }

    private JButton createButton(String label, int x, int y, JPanel panel) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font("Comic Sans MS", Font.PLAIN, 28));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        panel.add(btn);

        return btn;
    }

    // Script tab initialization
    private void initScriptComponents(JPanel panel) {
        // Script input area
        scriptInput = new JTextArea();
        scriptInput.setBounds(20, 50, 350, 450);
        scriptInput.setFont(new Font("Monospaced", Font.PLAIN, 14));
        scriptInput.setLineWrap(true);
        scriptInput.setWrapStyleWord(true);
        JScrollPane inputScrollPane = new JScrollPane(scriptInput);
        inputScrollPane.setBounds(20, 50, 350, 450);
        panel.add(inputScrollPane);

        // Script output area
        scriptOutput = new JTextArea();
        scriptOutput.setBounds(420, 50, 350, 200);
        scriptOutput.setFont(new Font("Monospaced", Font.PLAIN, 14));
        scriptOutput.setLineWrap(true);
        scriptOutput.setWrapStyleWord(true);
        scriptOutput.setEditable(false);
        JScrollPane outputScrollPane = new JScrollPane(scriptOutput);
        outputScrollPane.setBounds(420, 50, 350, 200);
        panel.add(outputScrollPane);

        // Variables table
        variablesTableModel = new DefaultTableModel(new Object[]{"Variable", "Value"}, 0);
        variablesTable = new JTable(variablesTableModel);
        variablesTable.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane tableScrollPane = new JScrollPane(variablesTable);
        tableScrollPane.setBounds(420, 270, 350, 230);
        panel.add(tableScrollPane);

        // Buttons
        btnRun = new JButton("Run");
        btnRun.setBounds(20, 20, 80, 25);
        btnRun.addActionListener(e -> runScript());
        panel.add(btnRun);

        btnSave = new JButton("Save");
        btnSave.setBounds(110, 20, 80, 25);
        btnSave.addActionListener(e -> saveScript());
        panel.add(btnSave);

        btnLoad = new JButton("Load");
        btnLoad.setBounds(200, 20, 80, 25);
        btnLoad.addActionListener(e -> loadScript());
        panel.add(btnLoad);

        btnClear = new JButton("Clear");
        btnClear.setBounds(290, 20, 80, 25);
        btnClear.addActionListener(e -> clearScript());
        panel.add(btnClear);

        btnCopy = new JButton("Copy Result");
        btnCopy.setBounds(420, 20, 120, 25);
        btnCopy.addActionListener(e -> copyResult());
        panel.add(btnCopy);

        // Highlighter for syntax errors
        highlighter = scriptInput.getHighlighter();
    }

    // Script execution
    private void runScript() {
        // Clear previous highlights and output
        clearHighlights();
        scriptOutput.setText("");
        variables.clear();
        functions.clear();

        String script = scriptInput.getText();
        String[] lines = script.split("\\n");
        double lastResult = 0;

        try {
            for (int lineNum = 0; lineNum < lines.length; lineNum++) {
                String line = lines[lineNum].trim();
                if (line.isEmpty()) continue;

                if (line.contains("=")) {
                    // Assignment or function definition
                    int equalsIndex = line.indexOf("=");
                    int parenthesisIndex = line.indexOf("(");
                    if (parenthesisIndex != -1 && parenthesisIndex < equalsIndex) {
                        // Function definition (parenthesis is before equals sign)
                        parseFunctionDefinition(line);
                    } else {
                        // Variable assignment (parenthesis is after equals sign or not present)
                        parseVariableAssignment(line);
                    }
                } else {
                    // Expression evaluation
                    lastResult = evaluateExpression(line);
                    scriptOutput.append("Result: " + lastResult + "\n");
                }
            }

            // Display all variables
            scriptOutput.append("\nVariables:\n");
            for (Map.Entry<String, Double> entry : variables.entrySet()) {
                scriptOutput.append(entry.getKey() + " = " + entry.getValue() + "\n");
            }

            // Display all functions
            scriptOutput.append("\nFunctions:\n");
            for (String functionName : functions.keySet()) {
                scriptOutput.append(functionName + "\n");
            }

            // Update variables table
            updateVariablesTable();

        } catch (Exception e) {
            highlightErrorLine(lines, e.getMessage());
            scriptOutput.setText("Error: " + e.getMessage() + "\n");
        }
    }

    private void parseFunctionDefinition(String line) throws Exception {
        Pattern pattern = Pattern.compile("(\\w+)\\((.*?)\\)\\s*=\\s*(.*)");
        Matcher matcher = pattern.matcher(line);
        if (!matcher.matches()) {
            throw new Exception("Invalid function definition: " + line);
        }

        String name = matcher.group(1);
        String paramsStr = matcher.group(2);
        String body = matcher.group(3);

        List<String> params = new ArrayList<>();
        if (!paramsStr.isEmpty()) {
            for (String param : paramsStr.split(",")) {
                params.add(param.trim());
            }
        }

        functions.put(name, new FunctionDefinition(name, params, body));
    }

    private void parseVariableAssignment(String line) throws Exception {
        String[] parts = line.split("=", 2);
        if (parts.length != 2) {
            throw new Exception("Invalid assignment: " + line);
        }

        String varName = parts[0].trim();
        String expression = parts[1].trim();

        double value = evaluateExpression(expression);
        variables.put(varName, value);
    }

    private double evaluateExpression(String expression) throws Exception {
        // Replace function calls
        expression = replaceFunctionCalls(expression);

        // Replace variables
        expression = replaceVariables(expression);

        // Evaluate the expression using a simple recursive descent parser
        return evaluateSimpleExpression(expression);
    }

    private String replaceFunctionCalls(String expression) throws Exception {
        Pattern pattern = Pattern.compile("(\\w+)\\((.*?)\\)");
        Matcher matcher = pattern.matcher(expression);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String functionName = matcher.group(1);
            String argsStr = matcher.group(2);

            if (functions.containsKey(functionName)) {
                // User-defined function
                FunctionDefinition func = functions.get(functionName);
                List<String> args = new ArrayList<>();
                if (!argsStr.isEmpty()) {
                    for (String arg : argsStr.split(",")) {
                        args.add(arg.trim());
                    }
                }

                if (args.size() != func.getParams().size()) {
                    throw new Exception("Wrong number of arguments for function " + functionName);
                }

                // Evaluate arguments
                Map<String, Double> tempVars = new HashMap<>();
                for (int i = 0; i < args.size(); i++) {
                    double value = evaluateExpression(args.get(i));
                    tempVars.put(func.getParams().get(i), value);
                }

                // Evaluate function body with temp variables
                String body = func.getBody();
                for (Map.Entry<String, Double> entry : tempVars.entrySet()) {
                    body = body.replaceAll("\\b" + entry.getKey() + "\\b", String.valueOf(entry.getValue()));
                }

                double result = evaluateSimpleExpression(body);
                matcher.appendReplacement(sb, String.valueOf(result));
            } else if (isBuiltInFunction(functionName)) {
                // Built-in function
                List<Double> args = new ArrayList<>();
                if (!argsStr.isEmpty()) {
                    for (String arg : argsStr.split(",")) {
                        args.add(evaluateExpression(arg.trim()));
                    }
                }

                double result = evaluateBuiltInFunction(functionName, args);
                matcher.appendReplacement(sb, String.valueOf(result));
            } else {
                throw new Exception("Unknown function: " + functionName);
            }
        }
        matcher.appendTail(sb);

        return sb.toString();
    }

    private String replaceVariables(String expression) throws Exception {
        for (Map.Entry<String, Double> entry : variables.entrySet()) {
            expression = expression.replaceAll("\\b" + entry.getKey() + "\\b", String.valueOf(entry.getValue()));
        }
        return expression;
    }

    private boolean isBuiltInFunction(String name) {
        return name.equals("sin") || name.equals("cos") || name.equals("tan") ||
               name.equals("log") || name.equals("exp") || name.equals("pow") ||
               name.equals("sqrt") || name.equals("abs");
    }

    private double evaluateBuiltInFunction(String name, List<Double> args) throws Exception {
        switch (name) {
            case "sin":
                if (args.size() != 1) throw new Exception("sin requires 1 argument");
                return Math.sin(args.get(0));
            case "cos":
                if (args.size() != 1) throw new Exception("cos requires 1 argument");
                return Math.cos(args.get(0));
            case "tan":
                if (args.size() != 1) throw new Exception("tan requires 1 argument");
                return Math.tan(args.get(0));
            case "log":
                if (args.size() != 1) throw new Exception("log requires 1 argument");
                return Math.log(args.get(0));
            case "exp":
                if (args.size() != 1) throw new Exception("exp requires 1 argument");
                return Math.exp(args.get(0));
            case "pow":
                if (args.size() != 2) throw new Exception("pow requires 2 arguments");
                return Math.pow(args.get(0), args.get(1));
            case "sqrt":
                if (args.size() != 1) throw new Exception("sqrt requires 1 argument");
                return Math.sqrt(args.get(0));
            case "abs":
                if (args.size() != 1) throw new Exception("abs requires 1 argument");
                return Math.abs(args.get(0));
            default:
                throw new Exception("Unknown built-in function: " + name);
        }
    }

    private double evaluateSimpleExpression(String expression) throws Exception {
        // Remove whitespace
        expression = expression.replaceAll("\\s+", "");

        // Handle parentheses first
        Pattern pattern = Pattern.compile("\\(([^()]+)\\)");
        Matcher matcher = pattern.matcher(expression);
        while (matcher.find()) {
            String innerExpr = matcher.group(1);
            double result = evaluateSimpleExpression(innerExpr);
            expression = expression.replace("(" + innerExpr + ")", String.valueOf(result));
            matcher = pattern.matcher(expression);
        }

        // Handle exponentiation
        pattern = Pattern.compile("(^|\\W)(-?\\d+(\\.\\d+)?)(\\^)(-?\\d+(\\.\\d+)?)(\\W|$)");
        matcher = pattern.matcher(expression);
        while (matcher.find()) {
            double base = Double.parseDouble(matcher.group(2));
            double exponent = Double.parseDouble(matcher.group(5));
            double result = Math.pow(base, exponent);
            String replacement = matcher.group(1) + String.valueOf(result) + matcher.group(7);
            expression = expression.replace(matcher.group(0), replacement);
            matcher = pattern.matcher(expression);
        }

        // Handle multiplication, division, modulus
        pattern = Pattern.compile("(^|\\W)(-?\\d+(\\.\\d+)?)([*/%])(-?\\d+(\\.\\d+)?)(\\W|$)");
        matcher = pattern.matcher(expression);
        while (matcher.find()) {
            double left = Double.parseDouble(matcher.group(2));
            double right = Double.parseDouble(matcher.group(5));
            char operator = matcher.group(4).charAt(0);
            double result = 0;

            switch (operator) {
                case '*':
                    result = left * right;
                    break;
                case '/':
                    if (right == 0) throw new Exception("Division by zero");
                    result = left / right;
                    break;
                case '%':
                    result = left % right;
                    break;
            }

            String replacement = matcher.group(1) + String.valueOf(result) + matcher.group(6);
            expression = expression.replace(matcher.group(0), replacement);
            matcher = pattern.matcher(expression);
        }

        // Handle addition and subtraction
        pattern = Pattern.compile("(^|\\W)(-?\\d+(\\.\\d+)?)([+-])(-?\\d+(\\.\\d+)?)(\\W|$)");
        matcher = pattern.matcher(expression);
        while (matcher.find()) {
            double left = Double.parseDouble(matcher.group(2));
            double right = Double.parseDouble(matcher.group(5));
            char operator = matcher.group(4).charAt(0);
            double result = 0;

            switch (operator) {
                case '+':
                    result = left + right;
                    break;
                case '-':
                    result = left - right;
                    break;
            }

            String replacement = matcher.group(1) + String.valueOf(result) + matcher.group(6);
            expression = expression.replace(matcher.group(0), replacement);
            matcher = pattern.matcher(expression);
        }

        // Final result should be a number
        try {
            return Double.parseDouble(expression);
        } catch (NumberFormatException e) {
            throw new Exception("Invalid expression: " + expression);
        }
    }

    private void updateVariablesTable() {
        variablesTableModel.setRowCount(0);
        for (Map.Entry<String, Double> entry : variables.entrySet()) {
            variablesTableModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }
    }

    private void saveScript() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Calculator Script", "calc"));
        int result = fileChooser.showSaveDialog(window);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".calc")) {
                file = new File(file.getAbsolutePath() + ".calc");
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(scriptInput.getText());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(window, "Error saving script: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadScript() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Calculator Script", "calc"));
        int result = fileChooser.showOpenDialog(window);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                scriptInput.setText(sb.toString());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(window, "Error loading script: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearScript() {
        scriptInput.setText("");
        scriptOutput.setText("");
        variables.clear();
        functions.clear();
        updateVariablesTable();
        clearHighlights();
    }

    private void copyResult() {
        String result = scriptOutput.getText();
        if (!result.isEmpty()) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(result), null);
            JOptionPane.showMessageDialog(window, "Result copied to clipboard", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void highlightErrorLine(String[] lines, String errorMessage) {
        try {
            // Try to find the line number from the error message
            int lineNum = -1;
            Pattern linePattern = Pattern.compile("line (\\d+)");
            Matcher matcher = linePattern.matcher(errorMessage);
            if (matcher.find()) {
                lineNum = Integer.parseInt(matcher.group(1)) - 1;
            } else {
                // If not found, try to find which line caused the error by evaluating line by line
                variables.clear();
                functions.clear();
                for (int i = 0; i < lines.length; i++) {
                    String line = lines[i].trim();
                    if (line.isEmpty()) continue;
                    try {
                        if (line.contains("=") && line.contains("(")) {
                            parseFunctionDefinition(line);
                        } else if (line.contains("=")) {
                            parseVariableAssignment(line);
                        } else {
                            evaluateExpression(line);
                        }
                    } catch (Exception e) {
                        lineNum = i;
                        break;
                    }
                }
            }

            if (lineNum >= 0 && lineNum < lines.length) {
                // Calculate start and end positions of the error line
                int start = 0;
                for (int i = 0; i < lineNum; i++) {
                    start += lines[i].length() + 1; // +1 for newline
                }
                int end = start + lines[lineNum].length();

                // Highlight the error line in red
                Highlighter.HighlightPainter painter = new DefaultHighlighter.DefaultHighlightPainter(Color.RED);
                highlighterTag = highlighter.addHighlight(start, end, painter);
            }
        } catch (Exception e) {
            // If highlighting fails, just show the error message
            e.printStackTrace();
        }
    }

    private void clearHighlights() {
        if (highlighterTag != null) {
            highlighter.removeHighlight(highlighterTag);
            highlighterTag = null;
        }
    }

    // Function definition class
    private static class FunctionDefinition {
        private final String name;
        private final List<String> params;
        private final String body;

        public FunctionDefinition(String name, List<String> params, String body) {
            this.name = name;
            this.params = params;
            this.body = body;
        }

        public String getName() {
            return name;
        }

        public List<String> getParams() {
            return params;
        }

        public String getBody() {
            return body;
        }
    }

    private void applyTheme(Theme theme) {
        window.getContentPane().setBackground(hex2Color(theme.getApplicationBackground()));
        tabbedPane.setBackground(hex2Color(theme.getApplicationBackground()));
        tabbedPane.setForeground(hex2Color(theme.getTextColor()));

        comboCalculatorType.setForeground(hex2Color(theme.getTextColor()));
        comboTheme.setForeground(hex2Color(theme.getTextColor()));
        inputScreen.setForeground(hex2Color(theme.getTextColor()));
        btn0.setForeground(hex2Color(theme.getTextColor()));
        btn1.setForeground(hex2Color(theme.getTextColor()));
        btn2.setForeground(hex2Color(theme.getTextColor()));
        btn3.setForeground(hex2Color(theme.getTextColor()));
        btn4.setForeground(hex2Color(theme.getTextColor()));
        btn5.setForeground(hex2Color(theme.getTextColor()));
        btn6.setForeground(hex2Color(theme.getTextColor()));
        btn7.setForeground(hex2Color(theme.getTextColor()));
        btn8.setForeground(hex2Color(theme.getTextColor()));
        btn9.setForeground(hex2Color(theme.getTextColor()));
        btnPoint.setForeground(hex2Color(theme.getTextColor()));
        btnC.setForeground(hex2Color(theme.getTextColor()));
        btnBack.setForeground(hex2Color(theme.getTextColor()));
        btnMod.setForeground(hex2Color(theme.getTextColor()));
        btnDiv.setForeground(hex2Color(theme.getTextColor()));
        btnMul.setForeground(hex2Color(theme.getTextColor()));
        btnSub.setForeground(hex2Color(theme.getTextColor()));
        btnAdd.setForeground(hex2Color(theme.getTextColor()));
        btnRoot.setForeground(hex2Color(theme.getTextColor()));
        btnLog.setForeground(hex2Color(theme.getTextColor()));
        btnPower.setForeground(hex2Color(theme.getTextColor()));
        btnEqual.setForeground(hex2Color(theme.getBtnEqualTextColor()));
        btnRun.setForeground(hex2Color(theme.getTextColor()));
        btnSave.setForeground(hex2Color(theme.getTextColor()));
        btnLoad.setForeground(hex2Color(theme.getTextColor()));
        btnClear.setForeground(hex2Color(theme.getTextColor()));
        btnCopy.setForeground(hex2Color(theme.getTextColor()));

        comboCalculatorType.setBackground(hex2Color(theme.getApplicationBackground()));
        comboTheme.setBackground(hex2Color(theme.getApplicationBackground()));
        inputScreen.setBackground(hex2Color(theme.getApplicationBackground()));
        btn0.setBackground(hex2Color(theme.getNumbersBackground()));
        btn1.setBackground(hex2Color(theme.getNumbersBackground()));
        btn2.setBackground(hex2Color(theme.getNumbersBackground()));
        btn3.setBackground(hex2Color(theme.getNumbersBackground()));
        btn4.setBackground(hex2Color(theme.getNumbersBackground()));
        btn5.setBackground(hex2Color(theme.getNumbersBackground()));
        btn6.setBackground(hex2Color(theme.getNumbersBackground()));
        btn7.setBackground(hex2Color(theme.getNumbersBackground()));
        btn8.setBackground(hex2Color(theme.getNumbersBackground()));
        btn9.setBackground(hex2Color(theme.getNumbersBackground()));
        btnPoint.setBackground(hex2Color(theme.getNumbersBackground()));
        btnC.setBackground(hex2Color(theme.getOperatorBackground()));
        btnBack.setBackground(hex2Color(theme.getOperatorBackground()));
        btnMod.setBackground(hex2Color(theme.getOperatorBackground()));
        btnDiv.setBackground(hex2Color(theme.getOperatorBackground()));
        btnMul.setBackground(hex2Color(theme.getOperatorBackground()));
        btnSub.setBackground(hex2Color(theme.getOperatorBackground()));
        btnAdd.setBackground(hex2Color(theme.getOperatorBackground()));
        btnRoot.setBackground(hex2Color(theme.getOperatorBackground()));
        btnLog.setBackground(hex2Color(theme.getOperatorBackground()));
        btnPower.setBackground(hex2Color(theme.getOperatorBackground()));
        btnEqual.setBackground(hex2Color(theme.getBtnEqualBackground()));
        btnRun.setBackground(hex2Color(theme.getOperatorBackground()));
        btnSave.setBackground(hex2Color(theme.getOperatorBackground()));
        btnLoad.setBackground(hex2Color(theme.getOperatorBackground()));
        btnClear.setBackground(hex2Color(theme.getOperatorBackground()));
        btnCopy.setBackground(hex2Color(theme.getOperatorBackground()));
        scriptInput.setBackground(hex2Color(theme.getApplicationBackground()));
        scriptInput.setForeground(hex2Color(theme.getTextColor()));
        scriptOutput.setBackground(hex2Color(theme.getApplicationBackground()));
        scriptOutput.setForeground(hex2Color(theme.getTextColor()));
        variablesTable.setBackground(hex2Color(theme.getApplicationBackground()));
        variablesTable.setForeground(hex2Color(theme.getTextColor()));
        variablesTable.getTableHeader().setBackground(hex2Color(theme.getOperatorBackground()));
        variablesTable.getTableHeader().setForeground(hex2Color(theme.getTextColor()));
    }
}