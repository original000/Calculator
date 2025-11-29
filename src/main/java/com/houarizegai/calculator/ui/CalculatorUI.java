package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

public class CalculatorUI {

    private static final String FONT_NAME = "Comic Sans MS";
    private static final String DOUBLE_OR_NUMBER_REGEX = "([-]?\\d+[.]\\d*)|(\\d+)|(-\\d+)";
    private static final String APPLICATION_TITLE = "Calculator";
    private static final int WINDOW_WIDTH = 410;
    private static final int WINDOW_HEIGHT = 600;
    private static final int STATISTICS_WIDTH = 900;
    private static final int STATISTICS_HEIGHT = 700;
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
    
    // Statistics components
    private JPanel statisticsPanel;
    private JTextArea inputNumbersArea;
    private JButton btnCalculateStats;
    private JButton btnDrawHistogram;
    private JButton btnImportCSV;
    private JButton btnExportResults;
    private JPanel resultsPanel;
    private Map<String, JTextField> resultFields;
    private HistogramPanel histogramPanel;
    private List<Double> currentData;
    private Theme currentTheme;

    private char selectedOperator = ' ';
    private boolean go = true; // For calculate with Opt != (=)
    private boolean addToDisplay = true; // Connect numbers in display
    private double typedValue = 0;

    private final Map<String, Theme> themesMap;

    public CalculatorUI() {
        themesMap = ThemeLoader.loadThemes();

        window = new JFrame(APPLICATION_TITLE);
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setLocationRelativeTo(null);

        int[] columns = {MARGIN_X, MARGIN_X + 90, MARGIN_X + 90 * 2, MARGIN_X + 90 * 3, MARGIN_X + 90 * 4};
        int[] rows = {MARGIN_Y, MARGIN_Y + 100, MARGIN_Y + 100 + 80, MARGIN_Y + 100 + 80 * 2, MARGIN_Y + 100 + 80 * 3, MARGIN_Y + 100 + 80 * 4};

        initInputScreen(columns, rows);
        initButtons(columns, rows);
        initCalculatorTypeSelector();
        initStatisticsPanel();

        initThemeSelector();

        window.setLayout(null);
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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

    private void initThemeSelector() {
        comboTheme = createComboBox(themesMap.keySet().toArray(new String[0]), 230, 30, "Theme");
        comboTheme.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;

            String selectedTheme = (String) event.getItem();
            applyTheme(themesMap.get(selectedTheme));
        });

        if (themesMap.entrySet().iterator().hasNext()) {
            applyTheme(themesMap.entrySet().iterator().next().getValue());
        }
    }

    private void initInputScreen(int[] columns, int[] rows) {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(columns[0], rows[0], 350, 70);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        window.add(inputScreen);
    }

    private void initCalculatorTypeSelector() {
        comboCalculatorType = createComboBox(new String[]{"Standard", "Scientific", "Statistics"}, 20, 30, "Calculator type");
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
                    inputScreen.setVisible(true);
                    btnC.setVisible(true);
                    btnBack.setVisible(true);
                    btnMod.setVisible(true);
                    btnDiv.setVisible(true);
                    btnMul.setVisible(true);
                    btnSub.setVisible(true);
                    btnAdd.setVisible(true);
                    btn0.setVisible(true);
                    btn1.setVisible(true);
                    btn2.setVisible(true);
                    btn3.setVisible(true);
                    btn4.setVisible(true);
                    btn5.setVisible(true);
                    btn6.setVisible(true);
                    btn7.setVisible(true);
                    btn8.setVisible(true);
                    btn9.setVisible(true);
                    btnPoint.setVisible(true);
                    btnEqual.setVisible(true);
                    statisticsPanel.setVisible(false);
                    break;
                case "Scientific":
                    window.setSize(WINDOW_WIDTH + 80, WINDOW_HEIGHT);
                    btnRoot.setVisible(true);
                    btnPower.setVisible(true);
                    btnLog.setVisible(true);
                    inputScreen.setVisible(true);
                    btnC.setVisible(true);
                    btnBack.setVisible(true);
                    btnMod.setVisible(true);
                    btnDiv.setVisible(true);
                    btnMul.setVisible(true);
                    btnSub.setVisible(true);
                    btnAdd.setVisible(true);
                    btn0.setVisible(true);
                    btn1.setVisible(true);
                    btn2.setVisible(true);
                    btn3.setVisible(true);
                    btn4.setVisible(true);
                    btn5.setVisible(true);
                    btn6.setVisible(true);
                    btn7.setVisible(true);
                    btn8.setVisible(true);
                    btn9.setVisible(true);
                    btnPoint.setVisible(true);
                    btnEqual.setVisible(true);
                    statisticsPanel.setVisible(false);
                    break;
                case "Statistics":
                    window.setSize(STATISTICS_WIDTH, STATISTICS_HEIGHT);
                    btnRoot.setVisible(false);
                    btnPower.setVisible(false);
                    btnLog.setVisible(false);
                    inputScreen.setVisible(false);
                    btnC.setVisible(false);
                    btnBack.setVisible(false);
                    btnMod.setVisible(false);
                    btnDiv.setVisible(false);
                    btnMul.setVisible(false);
                    btnSub.setVisible(false);
                    btnAdd.setVisible(false);
                    btn0.setVisible(false);
                    btn1.setVisible(false);
                    btn2.setVisible(false);
                    btn3.setVisible(false);
                    btn4.setVisible(false);
                    btn5.setVisible(false);
                    btn6.setVisible(false);
                    btn7.setVisible(false);
                    btn8.setVisible(false);
                    btn9.setVisible(false);
                    btnPoint.setVisible(false);
                    btnEqual.setVisible(false);
                    statisticsPanel.setVisible(true);
                    applyThemeToStatisticsPanel(currentTheme);
                    break;
            }
        });
    }

    private void initButtons(int[] columns, int[] rows) {
        btnC = createButton("C", columns[0], rows[1]);
        btnC.addActionListener(event -> {
            inputScreen.setText("0");
            selectedOperator = ' ';
            typedValue = 0;
        });

        btnBack = createButton("<-", columns[1], rows[1]);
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

        btnMod = createButton("%", columns[2], rows[1]);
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

        btnDiv = createButton("/", columns[3], rows[1]);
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

        btn7 = createButton("7", columns[0], rows[2]);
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

        btn8 = createButton("8", columns[1], rows[2]);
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

        btn9 = createButton("9", columns[2], rows[2]);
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

        btnMul = createButton("*", columns[3], rows[2]);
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

        btn4 = createButton("4", columns[0], rows[3]);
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

        btn5 = createButton("5", columns[1], rows[3]);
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

        btn6 = createButton("6", columns[2], rows[3]);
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

        btnSub = createButton("-", columns[3], rows[3]);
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

        btn1 = createButton("1", columns[0], rows[4]);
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

        btn2 = createButton("2", columns[1], rows[4]);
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

        btn3 = createButton("3", columns[2], rows[4]);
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

        btnAdd = createButton("+", columns[3], rows[4]);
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

        btnPoint = createButton(".", columns[0], rows[5]);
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

        btn0 = createButton("0", columns[1], rows[5]);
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

        btnEqual = createButton("=", columns[2], rows[5]);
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

        btnRoot = createButton("√", columns[4], rows[1]);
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

        btnPower = createButton("pow", columns[4], rows[2]);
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

        btnLog = createButton("ln", columns[4], rows[3]);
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
        window.add(combo);

        return combo;
    }

    private JButton createButton(String label, int x, int y) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font("Comic Sans MS", Font.PLAIN, 28));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        window.add(btn);

        return btn;
    }

    private void applyTheme(Theme theme) {
        currentTheme = theme;
        window.getContentPane().setBackground(hex2Color(theme.getApplicationBackground()));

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
        
        // Apply theme to statistics panel if it's visible
        if (statisticsPanel != null && statisticsPanel.isVisible()) {
            applyThemeToStatisticsPanel(theme);
        }
    }
    
    private void applyThemeToStatisticsPanel(Theme theme) {
        Color bgColor = hex2Color(theme.getApplicationBackground());
        Color textColor = hex2Color(theme.getTextColor());
        Color buttonBgColor = hex2Color(theme.getOperatorBackground());
        
        statisticsPanel.setBackground(bgColor);
        inputNumbersArea.setBackground(bgColor);
        inputNumbersArea.setForeground(textColor);
        
        btnCalculateStats.setBackground(buttonBgColor);
        btnCalculateStats.setForeground(textColor);
        btnDrawHistogram.setBackground(buttonBgColor);
        btnDrawHistogram.setForeground(textColor);
        btnImportCSV.setBackground(buttonBgColor);
        btnImportCSV.setForeground(textColor);
        btnExportResults.setBackground(buttonBgColor);
        btnExportResults.setForeground(textColor);
        
        resultsPanel.setBackground(bgColor);
        for (JTextField field : resultFields.values()) {
            field.setBackground(bgColor);
            field.setForeground(textColor);
        }
        
        histogramPanel.setBackground(bgColor);
        histogramPanel.setForegroundColor(textColor);
        histogramPanel.repaint();
    }
    
    private void initStatisticsPanel() {
        statisticsPanel = new JPanel();
        statisticsPanel.setBounds(0, 60, STATISTICS_WIDTH, STATISTICS_HEIGHT - 100);
        statisticsPanel.setLayout(null);
        statisticsPanel.setVisible(false);
        
        // Input area
        inputNumbersArea = new JTextArea();
        inputNumbersArea.setLineWrap(true);
        inputNumbersArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(inputNumbersArea);
        scrollPane.setBounds(20, 20, 400, 150);
        statisticsPanel.add(scrollPane);
        
        // Buttons
        btnCalculateStats = new JButton("计算统计");
        btnCalculateStats.setBounds(440, 20, 150, 30);
        btnCalculateStats.addActionListener(e -> calculateStatistics());
        statisticsPanel.add(btnCalculateStats);
        
        btnDrawHistogram = new JButton("绘制直方图");
        btnDrawHistogram.setBounds(610, 20, 150, 30);
        btnDrawHistogram.addActionListener(e -> drawHistogram());
        statisticsPanel.add(btnDrawHistogram);
        
        btnImportCSV = new JButton("导入CSV");
        btnImportCSV.setBounds(440, 60, 150, 30);
        btnImportCSV.addActionListener(e -> importCSV());
        statisticsPanel.add(btnImportCSV);
        
        btnExportResults = new JButton("导出结果");
        btnExportResults.setBounds(610, 60, 150, 30);
        btnExportResults.addActionListener(e -> exportResults());
        statisticsPanel.add(btnExportResults);
        
        // Results panel
        resultsPanel = new JPanel();
        resultsPanel.setBounds(20, 190, 400, 400);
        resultsPanel.setLayout(new GridLayout(12, 1, 10, 10));
        resultsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        resultFields = new LinkedHashMap<>();
        String[] resultLabels = {
            "样本数: ", "平均值: ", "中位数: ", "众数: ", 
            "标准差: ", "方差: ", "极差: ", "四分位距: ", 
            "最大值: ", "最小值: ", "总和: "
        };
        
        for (String label : resultLabels) {
            JPanel rowPanel = new JPanel(new BorderLayout());
            JLabel jLabel = new JLabel(label);
            JTextField textField = new JTextField();
            textField.setEditable(false);
            textField.setFocusable(false);
            textField.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
            
            // Add copy functionality
            textField.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        textField.selectAll();
                        textField.copy();
                        JOptionPane.showMessageDialog(window, "已复制到剪贴板");
                    }
                }
            });
            
            rowPanel.add(jLabel, BorderLayout.WEST);
            rowPanel.add(textField, BorderLayout.CENTER);
            resultsPanel.add(rowPanel);
            resultFields.put(label.substring(0, label.length() - 2), textField);
        }
        
        statisticsPanel.add(resultsPanel);
        
        // Histogram panel
        histogramPanel = new HistogramPanel();
        histogramPanel.setBounds(440, 100, 400, 490);
        statisticsPanel.add(histogramPanel);
        
        window.add(statisticsPanel);
    }
    
    private List<Double> parseInputData() {
        List<Double> data = new ArrayList<>();
        String text = inputNumbersArea.getText().trim();
        if (text.isEmpty()) {
            return data;
        }
        
        // Split by commas, newlines, or spaces
        String[] tokens = text.split("[,\\n\\s]+");
        for (String token : tokens) {
            token = token.trim();
            if (!token.isEmpty()) {
                try {
                    data.add(Double.parseDouble(token));
                } catch (NumberFormatException e) {
                    // Ignore non-numeric values
                }
            }
        }
        
        return data;
    }
    
    private void calculateStatistics() {
        List<Double> data = parseInputData();
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(window, "请输入有效的数字数据", "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        currentData = data;
        Collections.sort(data);
        
        DecimalFormat df = new DecimalFormat("0.######");
        
        // Sample count
        resultFields.get("样本数").setText(String.valueOf(data.size()));
        
        // Mean
        double mean = calculateMean(data);
        resultFields.get("平均值").setText(df.format(mean));
        
        // Median
        double median = calculateMedian(data);
        resultFields.get("中位数").setText(df.format(median));
        
        // Mode
        List<Double> modes = calculateMode(data);
        StringBuilder modeStr = new StringBuilder();
        for (int i = 0; i < modes.size(); i++) {
            modeStr.append(df.format(modes.get(i)));
            if (i < modes.size() - 1) modeStr.append(", ");
        }
        resultFields.get("众数").setText(modeStr.toString());
        
        // Standard Deviation
        double stdDev = calculateStandardDeviation(data, mean);
        resultFields.get("标准差").setText(df.format(stdDev));
        
        // Variance
        double variance = stdDev * stdDev;
        resultFields.get("方差").setText(df.format(variance));
        
        // Range
        double range = data.get(data.size() - 1) - data.get(0);
        resultFields.get("极差").setText(df.format(range));
        
        // IQR
        double q1 = calculatePercentile(data, 25);
        double q3 = calculatePercentile(data, 75);
        double iqr = q3 - q1;
        resultFields.get("四分位距").setText(df.format(iqr));
        
        // Min and Max
        resultFields.get("最大值").setText(df.format(data.get(data.size() - 1)));
        resultFields.get("最小值").setText(df.format(data.get(0)));
        
        // Sum
        double sum = data.stream().mapToDouble(Double::doubleValue).sum();
        resultFields.get("总和").setText(df.format(sum));
        
        // Draw histogram automatically
        drawHistogram();
    }
    
    private double calculateMean(List<Double> data) {
        return data.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
    
    private double calculateMedian(List<Double> data) {
        int size = data.size();
        if (size % 2 == 0) {
            return (data.get(size / 2 - 1) + data.get(size / 2)) / 2;
        } else {
            return data.get(size / 2);
        }
    }
    
    private List<Double> calculateMode(List<Double> data) {
        Map<Double, Integer> frequencyMap = new HashMap<>();
        int maxFreq = 0;
        
        for (Double value : data) {
            int freq = frequencyMap.getOrDefault(value, 0) + 1;
            frequencyMap.put(value, freq);
            maxFreq = Math.max(maxFreq, freq);
        }
        
        List<Double> modes = new ArrayList<>();
        for (Map.Entry<Double, Integer> entry : frequencyMap.entrySet()) {
            if (entry.getValue() == maxFreq) {
                modes.add(entry.getKey());
            }
        }
        
        return modes;
    }
    
    private double calculateStandardDeviation(List<Double> data, double mean) {
        double sumSquaredDiff = 0;
        for (Double value : data) {
            double diff = value - mean;
            sumSquaredDiff += diff * diff;
        }
        return Math.sqrt(sumSquaredDiff / data.size());
    }
    
    private double calculatePercentile(List<Double> data, double percentile) {
        int size = data.size();
        double index = percentile / 100.0 * (size - 1);
        
        int lowerIndex = (int) Math.floor(index);
        int upperIndex = (int) Math.ceil(index);
        
        if (lowerIndex == upperIndex) {
            return data.get(lowerIndex);
        }
        
        double fraction = index - lowerIndex;
        return data.get(lowerIndex) * (1 - fraction) + data.get(upperIndex) * fraction;
    }
    
    private void drawHistogram() {
        if (currentData == null || currentData.isEmpty()) {
            JOptionPane.showMessageDialog(window, "请先计算统计数据", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Auto-calculate bins using Scott's normal reference rule
        int binCount = calculateOptimalBins(currentData);
        histogramPanel.setData(currentData, binCount);
        histogramPanel.repaint();
    }
    
    private int calculateOptimalBins(List<Double> data) {
        int n = data.size();
        if (n <= 1) return 1;
        
        // Calculate standard deviation
        double mean = calculateMean(data);
        double stdDev = calculateStandardDeviation(data, mean);
        
        // Scott's rule: bin width = 3.5 * σ / n^(1/3)
        double binWidth = 3.5 * stdDev / Math.pow(n, 1.0 / 3.0);
        
        // Calculate range
        double min = data.get(0);
        double max = data.get(data.size() - 1);
        double range = max - min;
        
        // Calculate bins
        int bins = Math.max(5, (int) Math.ceil(range / binWidth));
        bins = Math.min(bins, 50); // Limit maximum bins
        
        return bins;
    }
    
    private void importCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        int result = fileChooser.showOpenDialog(window);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                List<String> lines = Files.readAllLines(Paths.get(file.getPath()));
                StringBuilder sb = new StringBuilder();
                
                for (String line : lines) {
                    // Try to parse first column or whole line
                    String[] parts = line.split(",");
                    for (String part : parts) {
                        try {
                            Double.parseDouble(part.trim());
                            sb.append(part.trim()).append("\n");
                            break; // Take only the first valid number in each line
                        } catch (NumberFormatException e) {
                            // Continue to next part
                        }
                    }
                }
                
                inputNumbersArea.setText(sb.toString());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(window, "导入CSV文件失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportResults() {
        if (currentData == null || currentData.isEmpty()) {
            JOptionPane.showMessageDialog(window, "请先计算统计数据", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        int result = fileChooser.showSaveDialog(window);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("统计分析结果\n\n");
                
                for (Map.Entry<String, JTextField> entry : resultFields.entrySet()) {
                    sb.append(entry.getKey()).append(": ").append(entry.getValue().getText()).append("\n");
                }
                
                sb.append("\n原始数据 (前20个):\n");
                for (int i = 0; i < Math.min(20, currentData.size()); i++) {
                    sb.append(currentData.get(i)).append("\n");
                }
                if (currentData.size() > 20) {
                    sb.append("... 等")
                        .append(currentData.size() - 20)
                        .append(" 个更多数据\n");
                }
                
                Files.write(Paths.get(file.getPath()), sb.toString().getBytes());
                JOptionPane.showMessageDialog(window, "结果已成功导出", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(window, "导出结果失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Inner class for histogram panel
    private class HistogramPanel extends JPanel {
        private List<Double> data;
        private int binCount;
        private Map<Integer, Integer> histogramData;
        private double[] binEdges;
        private int hoveredBin = -1;
        private Color foregroundColor = Color.BLACK;
        
        public HistogramPanel() {
            setBorder(BorderFactory.createLineBorder(Color.GRAY));
            
            // Add mouse listener for hover effects
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (histogramData != null && !histogramData.isEmpty()) {
                        int width = getWidth();
                        int binWidth = width / binCount;
                        hoveredBin = e.getX() / binWidth;
                        if (hoveredBin >= binCount) hoveredBin = binCount - 1;
                        repaint();
                    }
                }
                
                // Mouse exit handler
                public void mouseExited(MouseEvent e) {
                    hoveredBin = -1;
                    repaint();
                }
            });
        }
        
        public void setData(List<Double> data, int binCount) {
            this.data = data;
            this.binCount = binCount;
            calculateHistogram();
        }
        
        public void setForegroundColor(Color color) {
            this.foregroundColor = color;
        }
        
        private void calculateHistogram() {
            if (data == null || data.isEmpty()) return;
            
            double min = Collections.min(data);
            double max = Collections.max(data);
            double range = max - min;
            
            // Calculate bin edges
            binEdges = new double[binCount + 1];
            for (int i = 0; i <= binCount; i++) {
                binEdges[i] = min + (range * i) / binCount;
            }
            
            // Initialize histogram data
            histogramData = new HashMap<>();
            for (int i = 0; i < binCount; i++) {
                histogramData.put(i, 0);
            }
            
            // Count frequencies
            for (Double value : data) {
                for (int i = 0; i < binCount; i++) {
                    if (i == binCount - 1 && value == max) {
                        histogramData.put(i, histogramData.get(i) + 1);
                        break;
                    }
                    if (value >= binEdges[i] && value < binEdges[i + 1]) {
                        histogramData.put(i, histogramData.get(i) + 1);
                        break;
                    }
                }
            }
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            if (histogramData == null || histogramData.isEmpty() || binEdges == null) {
                return;
            }
            
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            int margin = 40;
            int chartWidth = width - 2 * margin;
            int chartHeight = height - 2 * margin;
            
            // Draw axes
            g2d.setColor(foregroundColor);
            g2d.drawLine(margin, margin, margin, height - margin);
            g2d.drawLine(margin, height - margin, width - margin, height - margin);
            
            // Draw labels
            g2d.drawString("频率", 10, margin / 2);
            g2d.drawString("数值", width / 2 - 15, height - 10);
            
            // Find max frequency for scaling
            int maxFreq = Collections.max(histogramData.values());
            int binWidth = chartWidth / binCount;
            
            DecimalFormat df = new DecimalFormat("0.##");
            
            // Draw bins
            for (int i = 0; i < binCount; i++) {
                int freq = histogramData.get(i);
                int barHeight = (int) ((double) freq / maxFreq * chartHeight);
                int x = margin + i * binWidth;
                int y = height - margin - barHeight;
                
                // Set color (highlight hovered bin)
                if (i == hoveredBin) {
                    g2d.setColor(new Color(100, 149, 237, 200));
                } else {
                    g2d.setColor(new Color(70, 130, 180, 150));
                }
                
                // Draw bar
                g2d.fillRect(x + 1, y, binWidth - 2, barHeight);
                
                // Draw bin border
                g2d.setColor(foregroundColor);
                g2d.drawRect(x + 1, y, binWidth - 2, barHeight);
                
                // Draw x-axis labels (only for some bins to avoid clutter)
                if (binCount <= 15 || i % Math.max(1, binCount / 15) == 0) {
                    String label = df.format(binEdges[i]);
                    g2d.drawString(label, x, height - margin + 15);
                }
            }
            
            // Draw y-axis labels
            for (int i = 0; i <= 5; i++) {
                int y = height - margin - (i * chartHeight / 5);
                int value = (int) ((double) i / 5 * maxFreq);
                g2d.drawLine(margin - 5, y, margin, y);
                g2d.drawString(String.valueOf(value), margin - 30, y + 5);
            }
            
            // Draw tooltip for hovered bin
            if (hoveredBin != -1 && hoveredBin < binCount) {
                int freq = histogramData.get(hoveredBin);
                String tooltip = String.format("区间: [%.2f, %.2f)\n频数: %d", 
                    binEdges[hoveredBin], binEdges[hoveredBin + 1], freq);
                
                FontMetrics metrics = g2d.getFontMetrics();
                int tooltipWidth = 150;
                int tooltipHeight = 60;
                int tooltipX = margin + hoveredBin * binWidth;
                int tooltipY = height - margin - 70;
                
                // Ensure tooltip is within bounds
                if (tooltipX + tooltipWidth > width - margin) {
                    tooltipX = width - margin - tooltipWidth;
                }
                if (tooltipY < margin) {
                    tooltipY = margin;
                }
                
                // Draw tooltip background
                g2d.setColor(Color.WHITE);
                g2d.fillRect(tooltipX, tooltipY, tooltipWidth, tooltipHeight);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(tooltipX, tooltipY, tooltipWidth, tooltipHeight);
                
                // Draw tooltip text
                String[] lines = tooltip.split("\\n");
                for (int i = 0; i < lines.length; i++) {
                    g2d.drawString(lines[i], tooltipX + 10, tooltipY + 20 + i * 20);
                }
            }
        }
    }
    
    public static void main(String[] args) {
        System.out.println("Starting Calculator application...");
        // Launch the calculator application
        SwingUtilities.invokeLater(() -> {
            System.out.println("Creating CalculatorUI instance...");
            try {
                CalculatorUI calculator = new CalculatorUI();
                System.out.println("CalculatorUI created successfully.");
            } catch (Exception e) {
                System.out.println("Error creating CalculatorUI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}