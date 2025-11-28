package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.history.HistoryManager;
import com.houarizegai.calculator.history.HistoryPanel;
import com.houarizegai.calculator.history.CalculatorRecord;
import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;
import com.houarizegai.calculator.util.ColorUtil;
import java.util.Map;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.util.Map;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class CalculatorUI extends JFrame {
    private static final int WINDOW_WIDTH = 390;
    private static final int WINDOW_HEIGHT = 450;
    private static final String FONT_NAME = "Calibri Light";
    private static final int BUTTON_WIDTH = 75;
    private static final int BUTTON_HEIGHT = 50;
    private static final String DOUBLE_OR_NUMBER_REGEX = "[-]?[\\d]+[.]?[\\d]*";

    private JFrame window;
    private JTextField inputScreen;
    private JComboBox<String> comboCalculatorType;
    private JComboBox<String> comboTheme;
    private JButton btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9;
    private JButton btnPoint, btnC, btnBack, btnMod, btnDiv, btnMul, btnSub, btnAdd, btnEqual;
    private JButton btnRoot, btnPower, btnLog;
    private JPanel calculatorPanel;
    private HistoryManager historyManager;
    private HistoryPanel historyPanel;
    private JSplitPane splitPane;

    private double typedValue = 0;
    private char selectedOperator = ' ';
    private boolean addToDisplay = true;
    private boolean go = false;

    public CalculatorUI() {
        historyManager = new HistoryManager();
        initComponents();
    }

    private void initComponents() {
        window = this;
        window.setTitle("Calculator");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setLayout(new BorderLayout());

        // Create calculator panel
        calculatorPanel = new JPanel(null);
        calculatorPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        // Initialize input screen
        int[] columns = new int[]{20, 105, 190, 275, 360}; // Added 5th column for scientific calculator buttons
        int[] rows = new int[]{100, 160, 220, 280, 340, 400};
        initInputScreen(columns, rows);

        // Initialize menu bar
        initMenuBar();

        // Create history panel
        initHistoryPanel();

        // Create split pane
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, calculatorPanel, historyPanel);
        splitPane.setDividerLocation(WINDOW_WIDTH); // Default collapsed history panel
        splitPane.setOneTouchExpandable(true);

        window.add(splitPane, BorderLayout.CENTER);

        initButtons(columns, rows);
        initCalculatorTypeSelector();
        initThemeSelector();
        Map<String, Theme> themesMap = ThemeLoader.loadThemes();
        if (!themesMap.isEmpty()) {
            applyTheme(themesMap.entrySet().iterator().next().getValue());
        }

        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true); // Make the window visible
    }

    private void initHistoryPanel() {
        // Create history panel
        historyPanel = new HistoryPanel(historyManager);
        
        // Set history panel click event, when clicking history item, fill result into input screen
        historyPanel.getHistoryList().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedIndex = historyPanel.getHistoryList().getSelectedIndex();
                if (selectedIndex >= 0 && selectedIndex < historyManager.getRecords().size()) {
                    String result = historyManager.getRecords().get(selectedIndex).getResult();
                    inputScreen.setText(result);
                    addToDisplay = false;
                    go = false;
                }
            }
        });
    }

    // Initialize menu bar
    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        
        // Export history menu item
        JMenuItem exportHistoryItem = new JMenuItem("Export History");
        exportHistoryItem.addActionListener(e -> exportHistoryToCsv());
        
        fileMenu.add(exportHistoryItem);
        menuBar.add(fileMenu);
        
        window.setJMenuBar(menuBar);
    }

    // Export history to CSV file
    private void exportHistoryToCsv() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export History");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        fileChooser.setSelectedFile(new File("calculator_history.csv"));
        
        int userSelection = fileChooser.showSaveDialog(window);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            try {
                historyManager.exportToCsv(filePath);
                JOptionPane.showMessageDialog(window, "History exported to: " + filePath);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(window, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void initInputScreen(int[] columns, int[] rows) {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(columns[0], rows[0], 350, 70);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        calculatorPanel.add(inputScreen);
    }

    private void initButtons(int[] columns, int[] rows) {
        btn0 = createButton("0", columns[0], rows[5]);
        btn0.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("0");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("0");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "0");
            }
        });

        btn1 = createButton("1", columns[0], rows[4]);
        btn1.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("1");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("1");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "1");
            }
        });

        btn2 = createButton("2", columns[1], rows[4]);
        btn2.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("2");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("2");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "2");
            }
        });

        btn3 = createButton("3", columns[2], rows[4]);
        btn3.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("3");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("3");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "3");
            }
        });

        btn4 = createButton("4", columns[0], rows[3]);
        btn4.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("4");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("4");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "4");
            }
        });

        btn5 = createButton("5", columns[1], rows[3]);
        btn5.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("5");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("5");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "5");
            }
        });

        btn6 = createButton("6", columns[2], rows[3]);
        btn6.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("6");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("6");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "6");
            }
        });

        btn7 = createButton("7", columns[0], rows[2]);
        btn7.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("7");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("7");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "7");
            }
        });

        btn8 = createButton("8", columns[1], rows[2]);
        btn8.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("8");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("8");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "8");
            }
        });

        btn9 = createButton("9", columns[2], rows[2]);
        btn9.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("9");
                return;
            }

            if (inputScreen.getText().equals("0") || !addToDisplay) {
                inputScreen.setText("9");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + "9");
            }
        });

        btnPoint = createButton(".", columns[1], rows[5]);
        btnPoint.addActionListener(event -> {
            if (inputScreen.getText().contains("."))
                return;

            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                inputScreen.setText("0.");
                return;
            }

            if (!addToDisplay) {
                inputScreen.setText("0.");
                addToDisplay = true;
            } else {
                inputScreen.setText(inputScreen.getText() + ".");
            }
        });

        btnC = createButton("C", columns[3], rows[2]);
        btnC.addActionListener(event -> {
            inputScreen.setText("0");
            selectedOperator = ' ';
            addToDisplay = true;
            go = false;
        });

        btnBack = createButton("<-", columns[3], rows[3]);
        btnBack.addActionListener(event -> {
            if (inputScreen.getText().length() > 1) {
                inputScreen.setText(inputScreen.getText().substring(0, inputScreen.getText().length() - 1));
            } else {
                inputScreen.setText("0");
            }
        });

        btnMod = createButton("%", columns[3], rows[4]);
        btnMod.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            typedValue = Double.parseDouble(inputScreen.getText());
            selectedOperator = '%';
            addToDisplay = false;
            go = true;
        });

        btnDiv = createButton("/", columns[3], rows[1]);
        btnDiv.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            typedValue = Double.parseDouble(inputScreen.getText());
            selectedOperator = '/';
            addToDisplay = false;
            go = true;
        });

        btnMul = createButton("*", columns[2], rows[1]);
        btnMul.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            typedValue = Double.parseDouble(inputScreen.getText());
            selectedOperator = '*';
            addToDisplay = false;
            go = true;
        });

        btnSub = createButton("-", columns[1], rows[1]);
        btnSub.addActionListener(event -> {
            if (Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText())) {
                typedValue = Double.parseDouble(inputScreen.getText());
                selectedOperator = '-';
                addToDisplay = false;
                go = true;
            } else {
                inputScreen.setText("-");
                addToDisplay = false;
            }
        });

        btnAdd = createButton("+", columns[0], rows[1]);
        btnAdd.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            typedValue = Double.parseDouble(inputScreen.getText());
            selectedOperator = '+';
            addToDisplay = false;
            go = true;
        });

        btnEqual = createButton("=", columns[2], rows[5]);
        btnEqual.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                String secondOperand = inputScreen.getText();
                double result = calculate(typedValue, Double.parseDouble(secondOperand), selectedOperator);
                
                String resultStr;
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(result))) {
                    resultStr = String.valueOf((int) result);
                } else {
                    resultStr = String.valueOf(result);
                }
                
                // Build expression
                String expression;
                if (selectedOperator == ' ') {
                    expression = secondOperand;
                } else {
                    expression = typedValue + " " + selectedOperator + " " + secondOperand;
                }
                
                // Save to history
                historyManager.addRecord(expression, resultStr);
                historyPanel.refreshHistory();
                
                inputScreen.setText(resultStr);
                typedValue = result;
                selectedOperator = '=';
                addToDisplay = false;
            }
        });

        btnRoot = createButton("sqrt", columns[4], rows[2]);
        btnRoot.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            double value = Double.parseDouble(inputScreen.getText());
            String result = String.valueOf(Math.sqrt(value));
            if (Pattern.matches("[-]?[\\d]+[.][0]*", result)) {
                result = String.valueOf((int) Double.parseDouble(result));
            }
            inputScreen.setText(result);
            addToDisplay = false;
        });

        btnLog = createButton("log", columns[4], rows[3]);
        btnLog.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            double value = Double.parseDouble(inputScreen.getText());
            String result = String.valueOf(Math.log10(value));
            if (Pattern.matches("[-]?[\\d]+[.][0]*", result)) {
                result = String.valueOf((int) Double.parseDouble(result));
            }
            inputScreen.setText(result);
            addToDisplay = false;
        });

        btnPower = createButton("^", columns[4], rows[4]);
        btnPower.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            typedValue = Double.parseDouble(inputScreen.getText());
            selectedOperator = '^';
            addToDisplay = false;
            go = true;
        });

        // Initially hidden
        btnRoot.setVisible(false);
        btnLog.setVisible(false);
        btnPower.setVisible(false);
    }

    private JComboBox<String> createComboBox(String[] items, int x, int y, String toolTip) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBounds(x, y, 140, 25);
        combo.setToolTipText(toolTip);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calculatorPanel.add(combo);

        return combo;
    }

    private JButton createButton(String label, int x, int y) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font("Comic Sans MS", Font.PLAIN, 28));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        calculatorPanel.add(btn);

        return btn;
    }

    private void initCalculatorTypeSelector() {
        comboCalculatorType = createComboBox(new String[]{"Standard", "Scientific"}, 20, 30, "Calculator type");
        comboCalculatorType.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;

            String selectedItem = (String) event.getItem();
            switch (selectedItem) {
                case "Standard":
                    calculatorPanel.setPreferredSize(new java.awt.Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
                    btnRoot.setVisible(false);
                    btnPower.setVisible(false);
                    btnLog.setVisible(false);
                    break;
                case "Scientific":
                    calculatorPanel.setPreferredSize(new java.awt.Dimension(WINDOW_WIDTH + 80, WINDOW_HEIGHT));
                    btnRoot.setVisible(true);
                    btnPower.setVisible(true);
                    btnLog.setVisible(true);
                    break;
            }
            window.pack();
            // Reset split position
            if (splitPane != null) {
                splitPane.setDividerLocation(selectedItem.equals("Standard") ? WINDOW_WIDTH : WINDOW_WIDTH + 80);
            }
        });
    }

    private void initThemeSelector() {
        // Load all available themes
        Map<String, Theme> themes = ThemeLoader.loadThemes();
        
        // Create theme selector with available theme names
        comboTheme = createComboBox(new String[]{"Light", "Dark", "Classic"}, 170, 30, "Theme");
        comboTheme.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;

            String selectedItem = (String) event.getItem();
            String themeKey = selectedItem.toLowerCase();
            
            // Get theme from map if available, otherwise use default settings
            Theme theme = themes.getOrDefault(themeKey, new Theme());
            applyTheme(theme);
        });
    }

    private void applyTheme(Theme theme) {
        calculatorPanel.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));

        comboCalculatorType.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        comboTheme.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        inputScreen.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn0.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn1.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn2.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn3.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn4.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn5.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn6.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn7.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn8.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btn9.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnPoint.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnC.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnBack.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnMod.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnDiv.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnMul.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnSub.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnAdd.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnRoot.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnLog.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnPower.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        btnEqual.setForeground(ColorUtil.hex2Color(theme.getBtnEqualTextColor()));

        comboCalculatorType.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        comboTheme.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        inputScreen.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        btn0.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn1.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn2.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn3.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn4.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn5.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn6.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn7.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn8.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btn9.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btnPoint.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        btnC.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnBack.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnMod.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnDiv.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnMul.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnSub.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnAdd.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnRoot.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnLog.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnPower.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        btnEqual.setBackground(ColorUtil.hex2Color(theme.getBtnEqualBackground()));
    }

    public double calculate(double firstValue, double secondValue, char operation) {
        switch (operation) {
            case '+':
                return firstValue + secondValue;
            case '-':
                return firstValue - secondValue;
            case '*':
                return firstValue * secondValue;
            case '/':
                return firstValue / secondValue;
            case '%':
                return firstValue % secondValue;
            case '^':
                return Math.pow(firstValue, secondValue);
            default:
                return secondValue;
        }
    }
}