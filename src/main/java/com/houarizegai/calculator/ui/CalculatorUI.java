package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;
import com.houarizegai.calculator.util.ExpressionParser;
import com.houarizegai.calculator.util.ScientificFunctions;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import javax.swing.text.*;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

public class CalculatorUI {

    private static final String FONT_NAME = "Comic Sans MS";
    private static final String APPLICATION_TITLE = "Calculator";
    private static final int WINDOW_WIDTH_STANDARD = 410;
    private static final int WINDOW_HEIGHT = 600;
    private static final int WINDOW_WIDTH_SCIENTIFIC = 700;
    private static final int BUTTON_WIDTH = 70;
    private static final int BUTTON_HEIGHT = 60;
    
    private final JFrame window;
    private JComboBox<String> comboCalculatorType;
    private JComboBox<String> comboTheme;
    private JTextField inputScreen;
    private JPanel buttonPanel;
    private JScrollPane scrollPane;
    
    // Standard calculator buttons
    private JButton btnC, btnBack, btnMod, btnDiv, btnMul, btnSub, btnAdd, btn0, btn1, btn2, 
                   btn3, btn4, btn5, btn6, btn7, btn8, btn9, btnPoint, btnEqual;
    
    // Scientific calculator buttons
    private JButton btnSin, btnCos, btnTan, btnAsin, btnAcos, btnAtan, btnLog, btnLn, btnSqrt, 
                   btnSquare, btnCube, btnPower, btnPi, btnE, btnFactorial, btnTenPower, 
                   btnTwoPower, btnLeftParen, btnRightParen, btnDegreeRadian;
    
    private boolean isScientificMode = false;
    private boolean addToDisplay = true;
    private Map<String, Theme> themesMap;
    
    public CalculatorUI() {
        themesMap = ThemeLoader.loadThemes();
        window = new JFrame(APPLICATION_TITLE);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setSize(WINDOW_WIDTH_STANDARD, WINDOW_HEIGHT);
        window.setLocationRelativeTo(null);
        
        // Set main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Display screen (initialize before applying theme)
        initInputScreen(mainPanel);
        
        // 按钮面板 (initialize before applying theme)
        initButtonPanel(mainPanel);
        
        // Top control bar
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        initCalculatorTypeSelector(controlPanel);
        initThemeSelector(controlPanel);
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        
        window.setContentPane(mainPanel);
        window.setResizable(false);
        window.setVisible(true);
    }
    
    private void initCalculatorTypeSelector(JPanel controlPanel) {
        comboCalculatorType = createComboBox(new String[]{"Standard", "Scientific"}, "Calculator type");
        comboCalculatorType.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;
            
            String selectedItem = (String) event.getItem();
            if (selectedItem.equals("Scientific")) {
                switchToScientificMode();
            } else {
                switchToStandardMode();
            }
        });
        controlPanel.add(comboCalculatorType);
    }
    
    private void initThemeSelector(JPanel controlPanel) {
        comboTheme = createComboBox(themesMap.keySet().toArray(new String[0]), "Theme");
        comboTheme.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;
            
            String selectedTheme = (String) event.getItem();
            applyTheme(themesMap.get(selectedTheme));
        });
        controlPanel.add(comboTheme);
        
        if (!themesMap.isEmpty()) {
            applyTheme(themesMap.values().iterator().next());
        }
    }
    
    private void initInputScreen(JPanel mainPanel) {
        // Create a scrollable text field
        inputScreen = new JTextField("0");
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        inputScreen.setHorizontalAlignment(JTextField.RIGHT);
        
        // Make text field scrollable
        inputScreen.setCaretPosition(inputScreen.getText().length());
        inputScreen.setColumns(20);
        
        // Add scroll bar
        this.scrollPane = new JScrollPane(inputScreen);
        this.scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        this.scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        this.scrollPane.setPreferredSize(new Dimension(380, 80));
        this.scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }
    
    private void initButtonPanel(JPanel mainPanel) {
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;
        
        // Initialize all buttons
        initStandardButtons();
        initScientificButtons();
        
        // Add standard buttons to panel
        addStandardButtonsToPanel(gbc);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void initStandardButtons() {
        btnC = createButton("C");
        btnC.addActionListener(event -> {
            inputScreen.setText("0");
            addToDisplay = true;
        });
        
        btnBack = createButton("<-");
        btnBack.addActionListener(event -> {
            String text = inputScreen.getText();
            if (text.length() > 1) {
                inputScreen.setText(text.substring(0, text.length() - 1));
            } else {
                inputScreen.setText("0");
            }
            addToDisplay = true;
        });
        
        btnMod = createButton("%");
        btnMod.addActionListener(event -> addOperator("%"));
        
        btnDiv = createButton("/");
        btnDiv.addActionListener(event -> addOperator("/"));
        
        btnMul = createButton("*");
        btnMul.addActionListener(event -> addOperator("*"));
        
        btnSub = createButton("-");
        btnSub.addActionListener(event -> {
            String text = inputScreen.getText();
            // Handle unary minus
            if (text.equals("0") || isOperator(text.substring(text.length() - 1))) {
                appendToDisplay("-");
            } else {
                addOperator("-");
            }
        });
        
        btnAdd = createButton("+");
        btnAdd.addActionListener(event -> addOperator("+"));
        
        btn0 = createButton("0");
        btn0.addActionListener(event -> addNumber("0"));
        
        btn1 = createButton("1");
        btn1.addActionListener(event -> addNumber("1"));
        btn1.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT)); // Ensure proper size
        
        btn2 = createButton("2");
        btn2.addActionListener(event -> addNumber("2"));
        
        btn3 = createButton("3");
        btn3.addActionListener(event -> addNumber("3"));
        
        btn4 = createButton("4");
        btn4.addActionListener(event -> addNumber("4"));
        btn4.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT)); // Ensure proper size
        
        btn5 = createButton("5");
        btn5.addActionListener(event -> addNumber("5"));
        
        btn6 = createButton("6");
        btn6.addActionListener(event -> addNumber("6"));
        
        btn7 = createButton("7");
        btn7.addActionListener(event -> addNumber("7"));
        btn7.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT)); // Ensure proper size
        
        btn8 = createButton("8");
        btn8.addActionListener(event -> addNumber("8"));
        
        btn9 = createButton("9");
        btn9.addActionListener(event -> addNumber("9"));
        
        btnPoint = createButton(".");
        btnPoint.addActionListener(event -> {
            String text = inputScreen.getText();
            // Ensure there's a number before decimal point
            if (text.equals("0")) {
                appendToDisplay("0.");
            } else if (isOperator(text.substring(text.length() - 1))) {
                appendToDisplay("0.");
            } else if (!text.contains(".")) {
                appendToDisplay(".");
            }
        });
        
        btnEqual = createButton("=");
        btnEqual.addActionListener(event -> {
            try {
                String expression = inputScreen.getText();
                double result = ExpressionParser.calculate(expression);
                
                // Format result to avoid unnecessary decimal points
                if (result == Math.floor(result)) {
                    inputScreen.setText(String.valueOf((long) result));
                } else {
                    // 限制小数位数
                    inputScreen.setText(String.format("%.10g", result));
                }
                addToDisplay = false;
            } catch (Exception e) {
                inputScreen.setText("Error");
            }
        });
    }
    
    private void initScientificButtons() {
        btnSin = createButton("sin");
        btnSin.addActionListener(event -> addFunction("sin("));
        
        btnCos = createButton("cos");
        btnCos.addActionListener(event -> addFunction("cos("));
        
        btnTan = createButton("tan");
        btnTan.addActionListener(event -> addFunction("tan("));
        
        btnAsin = createButton("asin");
        btnAsin.addActionListener(event -> addFunction("asin("));
        
        btnAcos = createButton("acos");
        btnAcos.addActionListener(event -> addFunction("acos("));
        
        btnAtan = createButton("atan");
        btnAtan.addActionListener(event -> addFunction("atan("));
        
        btnLog = createButton("log");
        btnLog.addActionListener(event -> addFunction("log("));
        
        btnLn = createButton("ln");
        btnLn.addActionListener(event -> addFunction("ln("));
        
        btnSqrt = createButton("sqrt");
        btnSqrt.addActionListener(event -> addFunction("sqrt("));
        
        btnSquare = createButton("x^2");
        btnSquare.addActionListener(event -> addFunction("x^2"));
        
        btnCube = createButton("x^3");
        btnCube.addActionListener(event -> addFunction("x^3"));
        
        btnPower = createButton("x^y");
        btnPower.addActionListener(event -> addFunction("x^y("));
        
        btnPi = createButton("pi");
        btnPi.addActionListener(event -> appendToDisplay("pi"));
        
        btnE = createButton("e");
        btnE.addActionListener(event -> appendToDisplay("e"));
        
        btnFactorial = createButton("!");
        btnFactorial.addActionListener(event -> appendToDisplay("!"));
        
        btnTenPower = createButton("10^x");
        btnTenPower.addActionListener(event -> addFunction("10^x("));
        
        btnTwoPower = createButton("2^x");
        btnTwoPower.addActionListener(event -> addFunction("2^x("));
        
        btnLeftParen = createButton("(");
        btnLeftParen.addActionListener(event -> appendToDisplay("("));
        
        btnRightParen = createButton(")");
        btnRightParen.addActionListener(event -> appendToDisplay(")"));
        
        btnDegreeRadian = createButton("°");
        btnDegreeRadian.addActionListener(event -> {
            boolean isDegree = !ExpressionParser.isDegreeMode();
            ExpressionParser.setDegreeMode(isDegree);
            btnDegreeRadian.setText(isDegree ? "°" : "rad");
        });
        
        // Hide scientific buttons by default
        JButton[] scientificButtons = {btnSin, btnCos, btnTan, btnAsin, btnAcos, btnAtan, 
                                      btnLog, btnLn, btnSqrt, btnSquare, btnCube, btnPower, 
                                      btnPi, btnE, btnFactorial, btnTenPower, btnTwoPower, 
                                      btnLeftParen, btnRightParen, btnDegreeRadian};
        
        for (JButton button : scientificButtons) {
            button.setVisible(false);
        }
    }
    
    private void addStandardButtonsToPanel(GridBagConstraints gbc) {
        // First row
        gbc.gridx = 0; gbc.gridy = 0;
        buttonPanel.add(btnC, gbc);
        
        gbc.gridx = 1;
        buttonPanel.add(btnBack, gbc);
        
        gbc.gridx = 2;
        buttonPanel.add(btnMod, gbc);
        
        gbc.gridx = 3;
        buttonPanel.add(btnDiv, gbc);
        
        // Second row
        gbc.gridx = 0; gbc.gridy = 1;
        buttonPanel.add(btn7, gbc);
        
        gbc.gridx = 1;
        buttonPanel.add(btn8, gbc);
        
        gbc.gridx = 2;
        buttonPanel.add(btn9, gbc);
        
        gbc.gridx = 3;
        buttonPanel.add(btnMul, gbc);
        
        // Third row
        gbc.gridx = 0; gbc.gridy = 2;
        buttonPanel.add(btn4, gbc);
        
        gbc.gridx = 1;
        buttonPanel.add(btn5, gbc);
        
        gbc.gridx = 2;
        buttonPanel.add(btn6, gbc);
        
        gbc.gridx = 3;
        buttonPanel.add(btnSub, gbc);
        
        // Fourth row
        gbc.gridx = 0; gbc.gridy = 3;
        buttonPanel.add(btn1, gbc);
        
        gbc.gridx = 1;
        buttonPanel.add(btn2, gbc);
        
        gbc.gridx = 2;
        buttonPanel.add(btn3, gbc);
        
        gbc.gridx = 3;
        buttonPanel.add(btnAdd, gbc);
        
        // Fifth row
        gbc.gridx = 0; gbc.gridy = 4;
        buttonPanel.add(btnPoint, gbc);
        
        gbc.gridx = 1;
        buttonPanel.add(btn0, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 2;
        buttonPanel.add(btnEqual, gbc);
        gbc.gridwidth = 1; // Reset width
    }
    
    private void addScientificButtonsToPanel(GridBagConstraints gbc) {
        // First row scientific buttons
        JButton[] row1Buttons = {btnSin, btnCos, btnTan, btnAsin, btnAcos, btnAtan};
        for (int i = 0; i < row1Buttons.length; i++) {
            gbc.gridx = i + 4; gbc.gridy = 0;
            buttonPanel.add(row1Buttons[i], gbc);
        }
        
        // Second row scientific buttons
        JButton[] row2Buttons = {btnLog, btnLn, btnSqrt, btnSquare, btnCube, btnPower};
        for (int i = 0; i < row2Buttons.length; i++) {
            gbc.gridx = i + 4; gbc.gridy = 1;
            buttonPanel.add(row2Buttons[i], gbc);
        }
        
        // Third row scientific buttons
        JButton[] row3Buttons = {btnPi, btnE, btnFactorial, btnTenPower, btnTwoPower, btnDegreeRadian};
        for (int i = 0; i < row3Buttons.length; i++) {
            gbc.gridx = i + 4; gbc.gridy = 2;
            buttonPanel.add(row3Buttons[i], gbc);
        }
        
        // Fourth row scientific buttons
        gbc.gridx = 4; gbc.gridy = 3; gbc.gridwidth = 3;
        buttonPanel.add(btnLeftParen, gbc);
        
        gbc.gridx = 7; gbc.gridwidth = 1;
        buttonPanel.add(btnRightParen, gbc);
    }
    
    private void switchToScientificMode() {
        isScientificMode = true;
        window.setSize(WINDOW_WIDTH_SCIENTIFIC, WINDOW_HEIGHT);
        
        // Show all scientific buttons
        JButton[] scientificButtons = {btnSin, btnCos, btnTan, btnAsin, btnAcos, btnAtan, 
                                      btnLog, btnLn, btnSqrt, btnSquare, btnCube, btnPower, 
                                      btnPi, btnE, btnFactorial, btnTenPower, btnTwoPower, 
                                      btnLeftParen, btnRightParen, btnDegreeRadian};
        
        for (JButton button : scientificButtons) {
            button.setVisible(true);
        }
        
        // Re-add buttons to panel
        buttonPanel.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;
        
        addStandardButtonsToPanel(gbc);
        addScientificButtonsToPanel(gbc);
        
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }
    
    private void switchToStandardMode() {
        isScientificMode = false;
        window.setSize(WINDOW_WIDTH_STANDARD, WINDOW_HEIGHT);
        
        // Hide all scientific buttons
        JButton[] scientificButtons = {btnSin, btnCos, btnTan, btnAsin, btnAcos, btnAtan, 
                                      btnLog, btnLn, btnSqrt, btnSquare, btnCube, btnPower, 
                                      btnPi, btnE, btnFactorial, btnTenPower, btnTwoPower, 
                                      btnLeftParen, btnRightParen, btnDegreeRadian};
        
        for (JButton button : scientificButtons) {
            button.setVisible(false);
        }
        
        // Re-add standard buttons to panel
        buttonPanel.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;
        
        addStandardButtonsToPanel(gbc);
        
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }
    
    private JComboBox<String> createComboBox(String[] items, String toolTip) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setPreferredSize(new Dimension(140, 25));
        combo.setToolTipText(toolTip);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return combo;
    }
    
    private JButton createButton(String label) {
        JButton btn = new JButton(label);
        btn.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        btn.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        return btn;
    }
    
    private void addNumber(String number) {
        if (!addToDisplay) {
            inputScreen.setText(number);
            addToDisplay = true;
        } else {
            String currentText = inputScreen.getText();
            if (currentText.equals("0")) {
                inputScreen.setText(number);
            } else {
                appendToDisplay(number);
            }
        }
    }
    
    private void addOperator(String operator) {
        String currentText = inputScreen.getText();
        if (currentText.equals("0")) {
            // Operator cannot be at the beginning
            return;
        }
        
        // Replace last operator
        String lastChar = currentText.substring(currentText.length() - 1);
        if (isOperator(lastChar) || lastChar.equals(".")) {
            inputScreen.setText(currentText.substring(0, currentText.length() - 1) + operator);
        } else {
            appendToDisplay(operator);
        }
        addToDisplay = true;
    }
    
    private void addFunction(String function) {
        if (!addToDisplay) {
            inputScreen.setText(function);
            addToDisplay = true;
        } else {
            String currentText = inputScreen.getText();
            if (currentText.equals("0")) {
                inputScreen.setText(function);
            } else {
                appendToDisplay(function);
            }
        }
    }
    
    private void appendToDisplay(String text) {
        inputScreen.setText(inputScreen.getText() + text);
        inputScreen.setCaretPosition(inputScreen.getText().length());
        
        // Auto-scroll to end
        if (scrollPane != null) {
            JScrollBar horizontalScrollBar = scrollPane.getHorizontalScrollBar();
            SwingUtilities.invokeLater(() -> horizontalScrollBar.setValue(horizontalScrollBar.getMaximum()));
        }
    }
    
    private boolean isOperator(String text) {
        return text.equals("+") || text.equals("-") || text.equals("*") || text.equals("/") || text.equals("%") || text.equals("^");
    }
    
    // Method for testing calculations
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
                throw new IllegalArgumentException("Unknown operator: " + operator);
        }
    }
    
    private void applyTheme(Theme theme) {
        window.getContentPane().setBackground(hex2Color(theme.getApplicationBackground()));
        
        // 设置文本颜色
        Color textColor = hex2Color(theme.getTextColor());
        comboCalculatorType.setForeground(textColor);
        comboTheme.setForeground(textColor);
        inputScreen.setForeground(textColor);
        
        // 设置背景颜色
        Color bgColor = hex2Color(theme.getApplicationBackground());
        comboCalculatorType.setBackground(bgColor);
        comboTheme.setBackground(bgColor);
        inputScreen.setBackground(Color.WHITE); // Display screen remains white
        
        // 设置按钮颜色
        Color numberBg = hex2Color(theme.getNumbersBackground());
        Color operatorBg = hex2Color(theme.getOperatorBackground());
        Color equalBg = hex2Color(theme.getBtnEqualBackground());
        Color equalText = hex2Color(theme.getBtnEqualTextColor());
        
        // 数字按钮
        JButton[] numberButtons = {btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, btnPoint};
        for (JButton button : numberButtons) {
            button.setBackground(numberBg);
            button.setForeground(textColor);
        }
        
        // Operator buttons
        JButton[] operatorButtons = {btnAdd, btnSub, btnMul, btnDiv, btnMod, btnC, btnBack, 
                                    btnSin, btnCos, btnTan, btnAsin, btnAcos, btnAtan, 
                                    btnLog, btnLn, btnSqrt, btnSquare, btnCube, btnPower, 
                                    btnPi, btnE, btnFactorial, btnTenPower, btnTwoPower, 
                                    btnLeftParen, btnRightParen, btnDegreeRadian};
        for (JButton button : operatorButtons) {
            button.setBackground(operatorBg);
            button.setForeground(textColor);
        }
        
        // 等号按钮
        btnEqual.setBackground(equalBg);
        btnEqual.setForeground(equalText);
    }
}