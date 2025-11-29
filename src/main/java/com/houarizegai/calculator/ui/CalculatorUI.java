package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;
import com.houarizegai.calculator.util.ScriptEngine;

import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.regex.Pattern;
import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Dimension;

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
    private JTabbedPane tabbedPane;
    private JPanel standardPanel;
    private JPanel scientificPanel;
    private JPanel scriptPanel;
    private JComboBox<String> comboTheme;
    
    // Standard & Scientific Calculator Components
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
    
    // Script Calculator Components
    private JTextArea scriptTextArea;
    private JTextArea resultTextArea;
    private JTable variablesTable;
    private DefaultTableModel variablesModel;
    private JButton btnRun;
    private JButton btnSave;
    private JButton btnLoad;
    private JButton btnClear;
    private JButton btnCopyResult;
    private ScriptEngine scriptEngine;
    
    private JLabel errorLabel;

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
        window.setLayout(new BorderLayout());
        
        // Initialize tabbed pane
        tabbedPane = new JTabbedPane();
        window.add(tabbedPane, BorderLayout.CENTER);
        
        // Create panels for different calculator types
        standardPanel = new JPanel();
        standardPanel.setLayout(null);
        
        scientificPanel = new JPanel();
        scientificPanel.setLayout(null);
        
        scriptPanel = new JPanel();
        scriptPanel.setLayout(new BorderLayout());
        
        // Add tabs
        tabbedPane.addTab("Standard", standardPanel);
        tabbedPane.addTab("Scientific", scientificPanel);
        tabbedPane.addTab("Script", scriptPanel);
        
        // Initialize theme selector
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        window.add(topPanel, BorderLayout.NORTH);
        
        initThemeSelector(topPanel);
        
        // Initialize calculator components
        initCalculatorComponents();
        initScriptComponents();
        
        // Apply initial theme
        if (themesMap.entrySet().iterator().hasNext()) {
            applyTheme(themesMap.entrySet().iterator().next().getValue());
        }

        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);
    }
    
    private void initCalculatorComponents() {
        int[] columns = {MARGIN_X, MARGIN_X + 90, MARGIN_X + 90 * 2, MARGIN_X + 90 * 3, MARGIN_X + 90 * 4};
        int[] rows = {MARGIN_Y, MARGIN_Y + 100, MARGIN_Y + 100 + 80, MARGIN_Y + 100 + 80 * 2, MARGIN_Y + 100 + 80 * 3, MARGIN_Y + 100 + 80 * 4};
        
        // Initialize for standard panel
        initInputScreen(standardPanel, columns, rows);
        initButtons(standardPanel, columns, rows);
        
        // Clone components for scientific panel
        cloneComponentsToScientificPanel(columns, rows);
    }
    
    private void cloneComponentsToScientificPanel(int[] columns, int[] rows) {
        // Clone input screen
        JTextField scientificInputScreen = new JTextField("0");
        scientificInputScreen.setBounds(columns[0], rows[0], 430, 70);
        scientificInputScreen.setEditable(false);
        scientificInputScreen.setBackground(Color.WHITE);
        scientificInputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        scientificPanel.add(scientificInputScreen);
        
        // Clone all buttons with the same actions but in scientific panel
        // Numbers and basic operators
        JButton[] buttons = {btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, 
                           btnPoint, btnEqual, btnC, btnBack, btnMod, btnDiv, btnMul, btnSub, btnAdd};
        
        for (JButton btn : buttons) {
            JButton clonedBtn = createButton(btn.getText(), btn.getX(), btn.getY());
            for (ActionListener listener : btn.getActionListeners()) {
                clonedBtn.addActionListener(listener);
            }
            scientificPanel.add(clonedBtn);
        }
        
        // Scientific buttons
        btnRoot = createButton("sqrt", columns[4], rows[1]);
        btnRoot.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, scientificInputScreen.getText()))
                return;

            if (go) {
                typedValue = Math.sqrt(Double.parseDouble(scientificInputScreen.getText()));
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    scientificInputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    scientificInputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = 'r'; // Using 'r' to represent square root operation
                addToDisplay = false;
            }
        });
        scientificPanel.add(btnRoot);

        btnPower = createButton("pow", columns[4], rows[2]);
        btnPower.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, scientificInputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(scientificInputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    scientificInputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    scientificInputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '^';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '^';
            }
        });
        btnPower.setFont(new Font("Comic Sans MS", Font.PLAIN, 24));
        scientificPanel.add(btnPower);

        btnLog = createButton("ln", columns[4], rows[3]);
        btnLog.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, scientificInputScreen.getText()))
                return;

            if (go) {
                typedValue = Math.log(Double.parseDouble(scientificInputScreen.getText()));
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    scientificInputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    scientificInputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = 'l';
                addToDisplay = false;
            }
        });
        scientificPanel.add(btnLog);
    }
    
    private void initScriptComponents() {
        scriptEngine = new ScriptEngine();
        
        // Main split pane
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setResizeWeight(0.5);
        scriptPanel.add(mainSplitPane, BorderLayout.CENTER);
        
        // Left panel with script editor and buttons
        JPanel leftPanel = new JPanel(new BorderLayout());
        mainSplitPane.setLeftComponent(leftPanel);
        
        scriptTextArea = new JTextArea();
        scriptTextArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        scriptTextArea.setLineWrap(false);
        scriptTextArea.setWrapStyleWord(true);
        JScrollPane scriptScrollPane = new JScrollPane(scriptTextArea);
        leftPanel.add(scriptScrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.add(buttonPanel, BorderLayout.NORTH);
        
        btnRun = new JButton("Run");
        btnRun.addActionListener(e -> runScript());
        buttonPanel.add(btnRun);
        
        btnSave = new JButton("Save Script");
        btnSave.addActionListener(e -> saveScript());
        buttonPanel.add(btnSave);
        
        btnLoad = new JButton("Load Script");
        btnLoad.addActionListener(e -> loadScript());
        buttonPanel.add(btnLoad);
        
        btnClear = new JButton("Clear");
        btnClear.addActionListener(e -> {
            scriptTextArea.setText("");
            resultTextArea.setText("");
            variablesModel.setRowCount(0);
            errorLabel.setText("");
        });
        buttonPanel.add(btnClear);
        
        // Error label
        errorLabel = new JLabel();
        errorLabel.setForeground(Color.RED);
        leftPanel.add(errorLabel, BorderLayout.SOUTH);
        
        // Right panel with results and variables
        JPanel rightPanel = new JPanel(new BorderLayout());
        mainSplitPane.setRightComponent(rightPanel);
        
        // Results panel
        JPanel resultsSubPanel = new JPanel(new BorderLayout());
        rightPanel.add(resultsSubPanel, BorderLayout.NORTH);
        
        JLabel resultLabel = new JLabel("Results:");
        resultsSubPanel.add(resultLabel, BorderLayout.NORTH);
        
        resultTextArea = new JTextArea(5, 20);
        resultTextArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultTextArea.setEditable(false);
        JScrollPane resultScrollPane = new JScrollPane(resultTextArea);
        resultsSubPanel.add(resultScrollPane, BorderLayout.CENTER);
        
        btnCopyResult = new JButton("Copy Result");
        btnCopyResult.addActionListener(e -> {
            resultTextArea.selectAll();
            resultTextArea.copy();
        });
        resultsSubPanel.add(btnCopyResult, BorderLayout.SOUTH);
        
        // Variables table
        JLabel variablesLabel = new JLabel("Variables:");
        rightPanel.add(variablesLabel, BorderLayout.CENTER, 0);
        
        variablesModel = new DefaultTableModel(new String[]{"Name", "Value"}, 0);
        variablesTable = new JTable(variablesModel);
        JScrollPane variablesScrollPane = new JScrollPane(variablesTable);
        rightPanel.add(variablesScrollPane, BorderLayout.CENTER, 1);
    }
    
    private void runScript() {
        String script = scriptTextArea.getText();
        errorLabel.setText("");
        
        boolean success = scriptEngine.executeScript(script);
        
        if (success) {
            // Update variables table
            variablesModel.setRowCount(0);
            for (Map.Entry<String, Double> entry : scriptEngine.getVariables().entrySet()) {
                variablesModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
            
            // Add function names to the table
            for (String funcName : scriptEngine.getFunctions().keySet()) {
                variablesModel.addRow(new Object[]{funcName, "[Function]"});
            }
            
            // Display results
            StringBuilder result = new StringBuilder();
            result.append("Variables:\n");
            for (Map.Entry<String, Double> entry : scriptEngine.getVariables().entrySet()) {
                result.append(entry.getKey()).append(" = ").append(entry.getValue()).append("\n");
            }
            
            result.append("\nFunctions:\n");
            for (String funcName : scriptEngine.getFunctions().keySet()) {
                result.append(funcName).append("\n");
            }
            
            resultTextArea.setText(result.toString());
        } else {
            // Display error
            StringBuilder errorMsg = new StringBuilder("Error at line ");
            errorMsg.append(scriptEngine.getErrorLine()).append(": ");
            errorMsg.append(String.join(", ", scriptEngine.getErrorMessages()));
            errorLabel.setText(errorMsg.toString());
        }
    }
    
    private void saveScript() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Calculator Script Files", "calc"));
        
        int result = fileChooser.showSaveDialog(window);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".calc")) {
                file = new File(file.getAbsolutePath() + ".calc");
            }
            
            try {
                java.nio.file.Files.writeString(file.toPath(), scriptTextArea.getText());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(window, "Error saving file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadScript() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Calculator Script Files", "calc"));
        
        int result = fileChooser.showOpenDialog(window);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                String content = java.nio.file.Files.readString(file.toPath());
                scriptTextArea.setText(content);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(window, "Error loading file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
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

    private void initThemeSelector(JPanel parent) {
        comboTheme = new JComboBox<>(themesMap.keySet().toArray(new String[0]));
        comboTheme.setPreferredSize(new Dimension(150, 25));
        comboTheme.setToolTipText("Theme");
        comboTheme.setCursor(new Cursor(Cursor.HAND_CURSOR));
        parent.add(comboTheme);
        
        comboTheme.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;

            String selectedTheme = (String) event.getItem();
            applyTheme(themesMap.get(selectedTheme));
        });
    }
    
    private void initInputScreen(JPanel panel, int[] columns, int[] rows) {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(columns[0], rows[0], 350, 70);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        panel.add(inputScreen);
    }

    private void initButtons(JPanel panel, int[] columns, int[] rows) {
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

        btnRoot = createButton("sqrt", columns[4], rows[1]);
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
                selectedOperator = 'r'; // Using 'r' to represent square root operation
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

    private JButton createButton(String label, int x, int y) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font(FONT_NAME, Font.PLAIN, 28));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        
        return btn;
    }

    private void applyTheme(Theme theme) {
        Color bgColor = hex2Color(theme.getApplicationBackground());
        Color textColor = hex2Color(theme.getTextColor());
        Color numbersBg = hex2Color(theme.getNumbersBackground());
        Color operatorBg = hex2Color(theme.getOperatorBackground());
        Color equalBtnBg = hex2Color(theme.getBtnEqualBackground());
        Color equalBtnText = hex2Color(theme.getBtnEqualTextColor());
        
        // Set background for all panels
        window.getContentPane().setBackground(bgColor);
        standardPanel.setBackground(bgColor);
        scientificPanel.setBackground(bgColor);
        scriptPanel.setBackground(bgColor);
        
        // Theme combo box
        comboTheme.setForeground(textColor);
        comboTheme.setBackground(bgColor);
        
        // Standard calculator components
        inputScreen.setForeground(textColor);
        inputScreen.setBackground(bgColor);
        
        // Button theming
        JButton[] buttons = {btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, btnPoint};
        for (JButton btn : buttons) {
            btn.setForeground(textColor);
            btn.setBackground(numbersBg);
        }
        
        JButton[] operatorButtons = {btnC, btnBack, btnMod, btnDiv, btnMul, btnSub, btnAdd, btnRoot, btnLog, btnPower};
        for (JButton btn : operatorButtons) {
            btn.setForeground(textColor);
            btn.setBackground(operatorBg);
        }
        
        btnEqual.setForeground(equalBtnText);
        btnEqual.setBackground(equalBtnBg);
        
        // Script components theming
        scriptTextArea.setForeground(textColor);
        scriptTextArea.setBackground(bgColor);
        resultTextArea.setForeground(textColor);
        resultTextArea.setBackground(bgColor);
        
        // Script buttons
        JButton[] scriptButtons = {btnRun, btnSave, btnLoad, btnClear, btnCopyResult};
        for (JButton btn : scriptButtons) {
            btn.setForeground(textColor);
            btn.setBackground(operatorBg);
        }
        
        // Variables table
        variablesTable.setForeground(textColor);
        variablesTable.setBackground(bgColor);
        variablesTable.getTableHeader().setForeground(textColor);
        variablesTable.getTableHeader().setBackground(operatorBg);
    }
}