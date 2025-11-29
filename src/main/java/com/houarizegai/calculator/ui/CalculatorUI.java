package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;

import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

public class CalculatorUI {

    private static final String FONT_NAME = "Microsoft YaHei";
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

    // Statistics components
    private JTabbedPane tabbedPane;
    private JPanel statisticsPanel;
    private JTextArea numbersTextArea;
    private JButton btnCalculateStats;
    private JButton btnDrawHistogram;
    private JButton btnImportCsv;
    private JButton btnExportResults;
    private JPanel resultsPanel;
    private HistogramPanel histogramPanel;
    private List<Double> data = new ArrayList<>();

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

        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);
        window.add(tabbedPane);

        // Create calculator panel
        JPanel calculatorPanel = new JPanel();
        calculatorPanel.setLayout(null);
        tabbedPane.addTab("Calculator", calculatorPanel);

        // Move existing components to calculator panel
        window.getContentPane().removeAll();
        window.add(tabbedPane);

        int[] columns = {MARGIN_X, MARGIN_X + 90, MARGIN_X + 90 * 2, MARGIN_X + 90 * 3, MARGIN_X + 90 * 4};
        int[] rows = {MARGIN_Y, MARGIN_Y + 100, MARGIN_Y + 100 + 80, MARGIN_Y + 100 + 80 * 2, MARGIN_Y + 100 + 80 * 3, MARGIN_Y + 100 + 80 * 4};

        initInputScreen(columns, rows, calculatorPanel);
        initButtons(columns, rows, calculatorPanel);
        initCalculatorTypeSelector(calculatorPanel);
        initThemeSelector(calculatorPanel);

        // Create statistics panel
        initStatisticsPanel();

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

    private void initThemeSelector(JPanel panel) {
        comboTheme = createComboBox(themesMap.keySet().toArray(new String[0]), 230, 30, "Theme", panel);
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

    private void initInputScreen(int[] columns, int[] rows, JPanel panel) {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(columns[0], rows[0], 350, 70);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        panel.add(inputScreen);
    }

    private void initCalculatorTypeSelector(JPanel panel) {
        comboCalculatorType = createComboBox(new String[]{"Standard", "Scientific"}, 20, 30, "Calculator type", panel);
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
                    window.setSize(WINDOW_WIDTH + 80, WINDOW_HEIGHT);
                    btnRoot.setVisible(true);
                    btnPower.setVisible(true);
                    btnLog.setVisible(true);
                    break;
            }
        });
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

    private JComboBox<String> createComboBox(String[] items, int x, int y, String toolTip, JPanel panel) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBounds(x, y, 140, 25);
        combo.setToolTipText(toolTip);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(combo);

        return combo;
    }

    private JButton createButton(String label, int x, int y, JPanel panel) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font(FONT_NAME, Font.PLAIN, 28));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        panel.add(btn);

        return btn;
    }

    // Statistics panel initialization
    private void initStatisticsPanel() {
        statisticsPanel = new JPanel();
        statisticsPanel.setLayout(null);
        tabbedPane.addTab("Statistics", statisticsPanel);

        // Numbers text area
        numbersTextArea = new JTextArea();
        numbersTextArea.setBounds(20, 20, 350, 400);
        numbersTextArea.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
        numbersTextArea.setLineWrap(true);
        numbersTextArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(numbersTextArea);
        scrollPane.setBounds(20, 20, 350, 400);
        statisticsPanel.add(scrollPane);

        // Buttons
        btnCalculateStats = new JButton("计算统计");
        btnCalculateStats.setBounds(20, 430, 100, 30);
        btnCalculateStats.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnCalculateStats.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCalculateStats.addActionListener(e -> calculateStatistics());
        statisticsPanel.add(btnCalculateStats);

        btnDrawHistogram = new JButton("绘制直方图");
        btnDrawHistogram.setBounds(130, 430, 100, 30);
        btnDrawHistogram.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnDrawHistogram.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDrawHistogram.addActionListener(e -> drawHistogram());
        statisticsPanel.add(btnDrawHistogram);

        btnImportCsv = new JButton("导入CSV");
        btnImportCsv.setBounds(240, 430, 100, 30);
        btnImportCsv.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnImportCsv.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnImportCsv.addActionListener(e -> importCsv());
        statisticsPanel.add(btnImportCsv);

        btnExportResults = new JButton("导出结果");
        btnExportResults.setBounds(350, 430, 100, 30);
        btnExportResults.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnExportResults.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExportResults.addActionListener(e -> exportResults());
        statisticsPanel.add(btnExportResults);

        // Results panel
        resultsPanel = new JPanel();
        resultsPanel.setBounds(390, 20, 180, 400);
        resultsPanel.setLayout(new GridLayout(12, 1, 5, 5));
        statisticsPanel.add(resultsPanel);

        // Histogram panel
        histogramPanel = new HistogramPanel();
        histogramPanel.setBounds(590, 20, 180, 400);
        statisticsPanel.add(histogramPanel);
    }

    // Calculate statistics
    private void calculateStatistics() {
        // Parse numbers from text area
        data.clear();
        String text = numbersTextArea.getText();
        String[] tokens = text.split("[\\n,\\s]+");
        for (String token : tokens) {
            if (token.trim().isEmpty()) continue;
            try {
                double num = Double.parseDouble(token.trim());
                data.add(num);
            } catch (NumberFormatException e) {
                // Ignore invalid numbers
            }
        }

        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(window, "请输入数字", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Calculate statistics
        int count = data.size();
        double sum = data.stream().mapToDouble(Double::doubleValue).sum();
        double mean = sum / count;
        double min = data.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = data.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double range = max - min;

        // Calculate median
        List<Double> sortedData = new ArrayList<>(data);
        Collections.sort(sortedData);
        double median;
        if (count % 2 == 0) {
            median = (sortedData.get(count / 2 - 1) + sortedData.get(count / 2)) / 2;
        } else {
            median = sortedData.get(count / 2);
        }

        // Calculate mode
        Map<Double, Integer> frequencyMap = new HashMap<>();
        for (double num : data) {
            frequencyMap.put(num, frequencyMap.getOrDefault(num, 0) + 1);
        }
        int maxFrequency = Collections.max(frequencyMap.values());
        List<Double> modeList = new ArrayList<>();
        for (Map.Entry<Double, Integer> entry : frequencyMap.entrySet()) {
            if (entry.getValue() == maxFrequency) {
                modeList.add(entry.getKey());
            }
        }
        String modeStr = modeList.size() == 1 ? String.valueOf(modeList.get(0)) : "多峰";

        // Calculate variance and standard deviation
        double variance = data.stream().mapToDouble(num -> Math.pow(num - mean, 2)).sum() / count;
        double stdDev = Math.sqrt(variance);

        // Calculate quartiles and IQR
        double q1, q3, iqr;
        if (count % 2 == 0) {
            List<Double> lowerHalf = sortedData.subList(0, count / 2);
            List<Double> upperHalf = sortedData.subList(count / 2, count);
            q1 = lowerHalf.size() % 2 == 0 ? (lowerHalf.get(lowerHalf.size() / 2 - 1) + lowerHalf.get(lowerHalf.size() / 2)) / 2 : lowerHalf.get(lowerHalf.size() / 2);
            q3 = upperHalf.size() % 2 == 0 ? (upperHalf.get(upperHalf.size() / 2 - 1) + upperHalf.get(upperHalf.size() / 2)) / 2 : upperHalf.get(upperHalf.size() / 2);
        } else {
            List<Double> lowerHalf = sortedData.subList(0, count / 2);
            List<Double> upperHalf = sortedData.subList(count / 2 + 1, count);
            q1 = lowerHalf.size() % 2 == 0 ? (lowerHalf.get(lowerHalf.size() / 2 - 1) + lowerHalf.get(lowerHalf.size() / 2)) / 2 : lowerHalf.get(lowerHalf.size() / 2);
            q3 = upperHalf.size() % 2 == 0 ? (upperHalf.get(upperHalf.size() / 2 - 1) + upperHalf.get(upperHalf.size() / 2)) / 2 : upperHalf.get(upperHalf.size() / 2);
        }
        iqr = q3 - q1;

        // Update results panel
        resultsPanel.removeAll();
        resultsPanel.add(new JLabel("样本数: " + count));
        resultsPanel.add(new JLabel("平均值: " + String.format("%.2f", mean)));
        resultsPanel.add(new JLabel("中位数: " + String.format("%.2f", median)));
        resultsPanel.add(new JLabel("众数: " + modeStr));
        resultsPanel.add(new JLabel("标准差: " + String.format("%.2f", stdDev)));
        resultsPanel.add(new JLabel("方差: " + String.format("%.2f", variance)));
        resultsPanel.add(new JLabel("极差: " + String.format("%.2f", range)));
        resultsPanel.add(new JLabel("四分位距: " + String.format("%.2f", iqr)));
        resultsPanel.add(new JLabel("最小值: " + String.format("%.2f", min)));
        resultsPanel.add(new JLabel("最大值: " + String.format("%.2f", max)));
        resultsPanel.add(new JLabel("总和: " + String.format("%.2f", sum)));

        // Add copy button
        JButton btnCopy = new JButton("复制结果");
        btnCopy.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
        btnCopy.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("样本数: ").append(count).append("\n");
            sb.append("平均值: ").append(String.format("%.2f", mean)).append("\n");
            sb.append("中位数: ").append(String.format("%.2f", median)).append("\n");
            sb.append("众数: ").append(modeStr).append("\n");
            sb.append("标准差: ").append(String.format("%.2f", stdDev)).append("\n");
            sb.append("方差: ").append(String.format("%.2f", variance)).append("\n");
            sb.append("极差: ").append(String.format("%.2f", range)).append("\n");
            sb.append("四分位距: ").append(String.format("%.2f", iqr)).append("\n");
            sb.append("最小值: ").append(String.format("%.2f", min)).append("\n");
            sb.append("最大值: ").append(String.format("%.2f", max)).append("\n");
            sb.append("总和: ").append(String.format("%.2f", sum)).append("\n");
            StringSelection selection = new StringSelection(sb.toString());
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(selection, null);
            JOptionPane.showMessageDialog(window, "结果已复制到剪贴板", "提示", JOptionPane.INFORMATION_MESSAGE);
        });
        resultsPanel.add(btnCopy);

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    // Draw histogram
    private void drawHistogram() {
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(window, "请先计算统计数据", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Calculate histogram data
        List<Double> sortedData = new ArrayList<>(data);
        Collections.sort(sortedData);
        double min = sortedData.get(0);
        double max = sortedData.get(sortedData.size() - 1);
        int numBins = (int) Math.ceil(Math.sqrt(data.size()));
        double binWidth = (max - min) / numBins;

        List<HistogramBin> bins = new ArrayList<>();
        for (int i = 0; i < numBins; i++) {
            double start = min + i * binWidth;
            double end = start + binWidth;
            int count = 0;
            for (double num : data) {
                if (num >= start && num < end) {
                    count++;
                }
            }
            // Include last value in last bin
            if (i == numBins - 1) {
                for (double num : data) {
                    if (num == end) {
                        count++;
                    }
                }
            }
            bins.add(new HistogramBin(start, end, count));
        }

        histogramPanel.setBins(bins);
        histogramPanel.repaint();
    }

    // Import CSV file
    private void importCsv() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        int result = fileChooser.showOpenDialog(window);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                StringBuilder sb = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    // Parse first column or all columns
                    String[] tokens = line.split(",");
                    for (String token : tokens) {
                        if (token.trim().isEmpty()) continue;
                        try {
                            Double.parseDouble(token.trim());
                            sb.append(token.trim()).append(", ");
                        } catch (NumberFormatException e) {
                            // Ignore non-numeric values
                        }
                    }
                }
                numbersTextArea.setText(sb.toString());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(window, "导入文件失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Export results
    private void exportResults() {
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(window, "请先计算统计数据", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        int result = fileChooser.showSaveDialog(window);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".txt")) {
                file = new File(file.getParent(), file.getName() + ".txt");
            }
            try (PrintWriter writer = new PrintWriter(file)) {
                // Calculate statistics again to ensure we have the latest data
                int count = data.size();
                double sum = data.stream().mapToDouble(Double::doubleValue).sum();
                double mean = sum / count;
                double min = data.stream().mapToDouble(Double::doubleValue).min().orElse(0);
                double max = data.stream().mapToDouble(Double::doubleValue).max().orElse(0);
                double range = max - min;

                List<Double> sortedData = new ArrayList<>(data);
                Collections.sort(sortedData);
                double median;
                if (count % 2 == 0) {
                    median = (sortedData.get(count / 2 - 1) + sortedData.get(count / 2)) / 2;
                } else {
                    median = sortedData.get(count / 2);
                }

                Map<Double, Integer> frequencyMap = new HashMap<>();
                for (double num : data) {
                    frequencyMap.put(num, frequencyMap.getOrDefault(num, 0) + 1);
                }
                int maxFrequency = Collections.max(frequencyMap.values());
                List<Double> modeList = new ArrayList<>();
                for (Map.Entry<Double, Integer> entry : frequencyMap.entrySet()) {
                    if (entry.getValue() == maxFrequency) {
                        modeList.add(entry.getKey());
                    }
                }
                String modeStr = modeList.size() == 1 ? String.valueOf(modeList.get(0)) : "多峰";

                double variance = data.stream().mapToDouble(num -> Math.pow(num - mean, 2)).sum() / count;
                double stdDev = Math.sqrt(variance);

                double q1, q3, iqr;
                if (count % 2 == 0) {
                    List<Double> lowerHalf = sortedData.subList(0, count / 2);
                    List<Double> upperHalf = sortedData.subList(count / 2, count);
                    q1 = lowerHalf.size() % 2 == 0 ? (lowerHalf.get(lowerHalf.size() / 2 - 1) + lowerHalf.get(lowerHalf.size() / 2)) / 2 : lowerHalf.get(lowerHalf.size() / 2);
                    q3 = upperHalf.size() % 2 == 0 ? (upperHalf.get(upperHalf.size() / 2 - 1) + upperHalf.get(upperHalf.size() / 2)) / 2 : upperHalf.get(upperHalf.size() / 2);
                } else {
                    List<Double> lowerHalf = sortedData.subList(0, count / 2);
                    List<Double> upperHalf = sortedData.subList(count / 2 + 1, count);
                    q1 = lowerHalf.size() % 2 == 0 ? (lowerHalf.get(lowerHalf.size() / 2 - 1) + lowerHalf.get(lowerHalf.size() / 2)) / 2 : lowerHalf.get(lowerHalf.size() / 2);
                    q3 = upperHalf.size() % 2 == 0 ? (upperHalf.get(upperHalf.size() / 2 - 1) + upperHalf.get(upperHalf.size() / 2)) / 2 : upperHalf.get(upperHalf.size() / 2);
                }
                iqr = q3 - q1;

                // Write results to file
                writer.println("统计分析结果");
                writer.println("================");
                writer.println("样本数: " + count);
                writer.println("平均值: " + String.format("%.2f", mean));
                writer.println("中位数: " + String.format("%.2f", median));
                writer.println("众数: " + modeStr);
                writer.println("标准差: " + String.format("%.2f", stdDev));
                writer.println("方差: " + String.format("%.2f", variance));
                writer.println("极差: " + String.format("%.2f", range));
                writer.println("四分位距: " + String.format("%.2f", iqr));
                writer.println("最小值: " + String.format("%.2f", min));
                writer.println("最大值: " + String.format("%.2f", max));
                writer.println("总和: " + String.format("%.2f", sum));

                JOptionPane.showMessageDialog(window, "结果已导出到文件", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(window, "导出文件失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Histogram bin class
    private static class HistogramBin {
        double start;
        double end;
        int count;

        public HistogramBin(double start, double end, int count) {
            this.start = start;
            this.end = end;
            this.count = count;
        }
    }

    // Histogram panel class
    private static class HistogramPanel extends JPanel {
        private List<HistogramBin> bins = new ArrayList<>();
        private int hoveredBinIndex = -1;

        public HistogramPanel() {
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (bins.isEmpty()) return;

                    int width = getWidth();
                    int height = getHeight();
                    int binWidth = (width - 40) / bins.size();

                    int x = e.getX() - 20;
                    if (x >= 0 && x < (width - 40)) {
                        hoveredBinIndex = x / binWidth;
                    } else {
                        hoveredBinIndex = -1;
                    }
                    repaint();
                }
            });
        }

        public void setBins(List<HistogramBin> bins) {
            this.bins = bins;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (bins.isEmpty()) {
                g2d.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
                FontMetrics fm = g2d.getFontMetrics();
                String text = "请先计算统计数据";
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(text, x, y);
                return;
            }

            // Draw title
            g2d.setFont(new Font(FONT_NAME, Font.BOLD, 18));
            FontMetrics fmTitle = g2d.getFontMetrics();
            String title = "数据分布直方图";
            int titleX = (getWidth() - fmTitle.stringWidth(title)) / 2;
            int titleY = 30;
            g2d.drawString(title, titleX, titleY);

            // Draw axes
            int padding = 50;
            int graphWidth = getWidth() - 2 * padding;
            int graphHeight = getHeight() - padding - 50;
            int originX = padding;
            int originY = getHeight() - padding;

            // Draw Y axis
            g2d.drawLine(originX, originY, originX, originY - graphHeight);
            // Draw X axis
            g2d.drawLine(originX, originY, originX + graphWidth, originY);

            // Draw Y axis labels
            g2d.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
            FontMetrics fmY = g2d.getFontMetrics();
            int maxCount = bins.stream().mapToInt(bin -> bin.count).max().orElse(1);
            int numYLabels = 5;
            for (int i = 0; i <= numYLabels; i++) {
                int value = (int) (maxCount * i / (double) numYLabels);
                int y = originY - (int) (graphHeight * i / (double) numYLabels);
                String label = String.valueOf(value);
                int labelWidth = fmY.stringWidth(label);
                g2d.drawString(label, originX - labelWidth - 5, y + 5);
                g2d.drawLine(originX - 5, y, originX, y);
            }

            // Draw bars
            int binWidth = graphWidth / bins.size();
            for (int i = 0; i < bins.size(); i++) {
                HistogramBin bin = bins.get(i);
                int barHeight = (int) ((bin.count / (double) maxCount) * graphHeight);
                int x = originX + i * binWidth + 5;
                int y = originY - barHeight;
                int barWidth = binWidth - 10;

                // Set color with gradient
                Color barColor;
                if (i == hoveredBinIndex) {
                    barColor = new Color(51, 153, 255); // Blue
                } else {
                    barColor = new Color(51, 204, 102); // Green
                }

                // Draw bar with border
                g2d.setColor(barColor);
                g2d.fillRect(x, y, barWidth, barHeight);
                g2d.setColor(new Color(0, 102, 51)); // Dark green border
                g2d.drawRect(x, y, barWidth, barHeight);

                // Draw count on top of bar
                if (barHeight > 20) {
                    g2d.setColor(Color.WHITE);
                    String countStr = String.valueOf(bin.count);
                    FontMetrics fmCount = g2d.getFontMetrics();
                    int countX = x + (barWidth - fmCount.stringWidth(countStr)) / 2;
                    int countY = y + 20;
                    g2d.drawString(countStr, countX, countY);
                } else if (barHeight > 0) {
                    g2d.setColor(Color.BLACK);
                    String countStr = String.valueOf(bin.count);
                    FontMetrics fmCount = g2d.getFontMetrics();
                    int countX = x + (barWidth - fmCount.stringWidth(countStr)) / 2;
                    int countY = y - 5;
                    g2d.drawString(countStr, countX, countY);
                }
            }

            // Draw X axis labels (bin ranges)
            g2d.setFont(new Font(FONT_NAME, Font.PLAIN, 10));
            FontMetrics fmX = g2d.getFontMetrics();
            for (int i = 0; i < bins.size(); i++) {
                HistogramBin bin = bins.get(i);
                String label = String.format("%.1f-%.1f", bin.start, bin.end);
                int x = originX + i * binWidth + (binWidth - fmX.stringWidth(label)) / 2;
                int y = originY + 20;
                g2d.drawString(label, x, y);
            }

            // Draw hover info
            if (hoveredBinIndex >= 0 && hoveredBinIndex < bins.size()) {
                HistogramBin bin = bins.get(hoveredBinIndex);
                String info = String.format("范围: %.2f - %.2f\n频数: %d", bin.start, bin.end, bin.count);
                String[] infoLines = info.split("\\n");
                int maxLineWidth = 0;
                for (String line : infoLines) {
                    int lineWidth = fmX.stringWidth(line);
                    if (lineWidth > maxLineWidth) {
                        maxLineWidth = lineWidth;
                    }
                }
                int boxWidth = maxLineWidth + 20;
                int boxHeight = infoLines.length * 20 + 10;
                int boxX = originX + hoveredBinIndex * binWidth + 5;
                int boxY = originY - (int) ((bins.get(hoveredBinIndex).count / (double) maxCount) * graphHeight) - boxHeight - 10;

                // Ensure tooltip is within bounds
                if (boxX + boxWidth > getWidth()) {
                    boxX = getWidth() - boxWidth;
                }
                if (boxY < 50) {
                    boxY = 50;
                }

                // Draw tooltip box
                g2d.setColor(new Color(255, 255, 204)); // Light yellow
                g2d.fillRect(boxX, boxY, boxWidth, boxHeight);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(boxX, boxY, boxWidth, boxHeight);

                // Draw tooltip text
                for (int i = 0; i < infoLines.length; i++) {
                    int textX = boxX + 10;
                    int textY = boxY + 20 + i * 20;
                    g2d.drawString(infoLines[i], textX, textY);
                }
            }
        }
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

        // Apply theme to statistics components
        if (statisticsPanel != null) {
            statisticsPanel.setBackground(hex2Color(theme.getApplicationBackground()));
            numbersTextArea.setBackground(hex2Color(theme.getNumbersBackground()));
            numbersTextArea.setForeground(hex2Color(theme.getTextColor()));
            btnCalculateStats.setBackground(hex2Color(theme.getOperatorBackground()));
            btnCalculateStats.setForeground(hex2Color(theme.getTextColor()));
            btnDrawHistogram.setBackground(hex2Color(theme.getOperatorBackground()));
            btnDrawHistogram.setForeground(hex2Color(theme.getTextColor()));
            btnImportCsv.setBackground(hex2Color(theme.getOperatorBackground()));
            btnImportCsv.setForeground(hex2Color(theme.getTextColor()));
            btnExportResults.setBackground(hex2Color(theme.getOperatorBackground()));
            btnExportResults.setForeground(hex2Color(theme.getTextColor()));
            resultsPanel.setBackground(hex2Color(theme.getApplicationBackground()));
            histogramPanel.setBackground(hex2Color(theme.getApplicationBackground()));
        }
    }
}