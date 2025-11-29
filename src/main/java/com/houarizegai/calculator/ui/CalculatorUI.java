package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;

import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import static com.houarizegai.calculator.util.ColorHelper.parseColor;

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
    private JPanel standardPanel, scientificPanel, matrixBasePanel;
    private JComboBox<String> comboTheme;
    private JComboBox<String> comboCalculatorType;
    
    // Standard & Scientific Calculator Components
    private JTextField inputScreen;
    private JButton btnC, btnBack, btnMod, btnDiv, btnMul, btnSub, btnAdd;
    private JButton btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9;
    private JButton btnPoint, btnEqual, btnRoot, btnPower, btnLog;
    
    // Matrix Calculator Components
    private JTable matrixATable, matrixBTable, matrixResultTable;
    private DefaultTableModel matrixAModel, matrixBModel, matrixResultModel;
    private JButton btnMatrixAdd, btnMatrixSub, btnMatrixMul, btnMatrixTranspose;
    private JButton btnMatrixInverse, btnMatrixDeterminant, btnMatrixRank, btnMatrixAdjoint;
    private JButton btnCopyResult, btnSendToMain;
    
    // Base Converter Components
    private JTextArea binInput, octInput, decInput, hexInput;
    private JComboBox<String> bitSizeCombo;
    private JCheckBox signedCheckBox, floatCheckBox;
    private JButton btnAnd, btnOr, btnXor, btnNot, btnLeftShift, btnRightShift;
    
    // Calculator state
    private char selectedOperator = ' ';
    private boolean go = true; // For calculate with Opt != (=)
    private boolean addToDisplay = true; // Connect numbers in display
    private double typedValue = 0;
    private boolean isUpdating = false;
    private final Map<String, Theme> themesMap;

    public CalculatorUI() {
        themesMap = ThemeLoader.loadThemes();

        window = new JFrame(APPLICATION_TITLE);
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setLocationRelativeTo(null);
        
        // Initialize tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(0, 30, WINDOW_WIDTH, WINDOW_HEIGHT - 60);
        
        // Initialize panels
        standardPanel = new JPanel();
        standardPanel.setLayout(null);
        
        scientificPanel = new JPanel();
        scientificPanel.setLayout(null);
        
        matrixBasePanel = new JPanel();
        matrixBasePanel.setLayout(new BorderLayout());
        
        // Initialize calculators
        initStandardCalculator();
        initScientificCalculator();
        initMatrixBaseCalculator();
        
        // Add panels to tabbed pane
        tabbedPane.addTab("Standard", standardPanel);
        tabbedPane.addTab("Scientific", scientificPanel);
        tabbedPane.addTab("Matrix & Base", matrixBasePanel);
        
        // Initialize theme selector
        initThemeSelector();
        
        window.add(tabbedPane);
        window.setLayout(null);
        window.setResizable(true);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);
    }
    
    private void initStandardCalculator() {
        int[] columns = {MARGIN_X, MARGIN_X + 90, MARGIN_X + 90 * 2, MARGIN_X + 90 * 3};
        int[] rows = {MARGIN_Y, MARGIN_Y + 100, MARGIN_Y + 100 + 80, MARGIN_Y + 100 + 80 * 2, MARGIN_Y + 100 + 80 * 3, MARGIN_Y + 100 + 80 * 4};
        
        inputScreen = new JTextField("0");
        inputScreen.setBounds(columns[0], rows[0], 350, 70);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        standardPanel.add(inputScreen);
        
        initButtons(columns, rows, standardPanel);
    }
    
    private void initScientificCalculator() {
        int[] columns = {MARGIN_X, MARGIN_X + 90, MARGIN_X + 90 * 2, MARGIN_X + 90 * 3, MARGIN_X + 90 * 4};
        int[] rows = {MARGIN_Y, MARGIN_Y + 100, MARGIN_Y + 100 + 80, MARGIN_Y + 100 + 80 * 2, MARGIN_Y + 100 + 80 * 3, MARGIN_Y + 100 + 80 * 4};
        
        JTextField sciInputScreen = new JTextField("0");
        sciInputScreen.setBounds(columns[0], rows[0], 440, 70);
        sciInputScreen.setEditable(false);
        sciInputScreen.setBackground(Color.WHITE);
        sciInputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        scientificPanel.add(sciInputScreen);
        
        // Clone the standard buttons and add scientific buttons
        JButton[] standardButtons = initButtons(columns, rows, scientificPanel);
        
        // Create scientific buttons with references to the scientific input screen
        JButton sciBtnRoot = createButton("√", columns[4], rows[1], scientificPanel);
        sciBtnRoot.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, sciInputScreen.getText()))
                return;

            double value = Math.sqrt(Double.parseDouble(sciInputScreen.getText()));
            if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(value))) {
                sciInputScreen.setText(String.valueOf((int) value));
            } else {
                sciInputScreen.setText(String.valueOf(value));
            }
        });
        
        JButton sciBtnPower = createButton("pow", columns[4], rows[2], scientificPanel);
        sciBtnPower.setFont(new Font(FONT_NAME, Font.PLAIN, 24));
        sciBtnPower.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, sciInputScreen.getText()))
                return;

            selectedOperator = '^';
            typedValue = Double.parseDouble(sciInputScreen.getText());
            addToDisplay = false;
        });
        
        JButton sciBtnLog = createButton("ln", columns[4], rows[3], scientificPanel);
        sciBtnLog.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, sciInputScreen.getText()))
                return;

            double value = Math.log(Double.parseDouble(sciInputScreen.getText()));
            if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(value))) {
                sciInputScreen.setText(String.valueOf((int) value));
            } else {
                sciInputScreen.setText(String.valueOf(value));
            }
        });
    }
    
    private void initMatrixBaseCalculator() {
        // Create split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        
        // Initialize matrix calculator panel
        JPanel matrixPanel = new JPanel(new BorderLayout());
        initMatrixCalculator(matrixPanel);
        
        // Initialize base converter panel
        JPanel basePanel = new JPanel(new BorderLayout());
        initBaseConverter(basePanel);
        
        splitPane.setLeftComponent(matrixPanel);
        splitPane.setRightComponent(basePanel);
        
        matrixBasePanel.add(splitPane, BorderLayout.CENTER);
    }
    
    private void initMatrixCalculator(JPanel panel) {
        // Create title
        JLabel title = new JLabel("Matrix Calculator", JLabel.CENTER);
        title.setFont(new Font(FONT_NAME, Font.BOLD, 18));
        panel.add(title, BorderLayout.NORTH);
        
        // Create main panel for matrix tables and operations
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Create matrix input panel
        JPanel matrixInputPanel = new JPanel(new GridLayout(1, 2, 20, 10));
        
        // Matrix A panel
        JPanel matrixAPanel = new JPanel(new BorderLayout());
        JLabel matrixALabel = new JLabel("Matrix A", JLabel.CENTER);
        matrixAPanel.add(matrixALabel, BorderLayout.NORTH);
        
        // Create matrix A table
        matrixAModel = new DefaultTableModel(4, 4) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }
        };
        matrixATable = new JTable(matrixAModel);
        styleMatrixTable(matrixATable);
        JScrollPane matrixAScroll = new JScrollPane(matrixATable);
        matrixAPanel.add(matrixAScroll, BorderLayout.CENTER);
        
        // Matrix B panel
        JPanel matrixBPanel = new JPanel(new BorderLayout());
        JLabel matrixBLabel = new JLabel("Matrix B", JLabel.CENTER);
        matrixBPanel.add(matrixBLabel, BorderLayout.NORTH);
        
        // Create matrix B table
        matrixBModel = new DefaultTableModel(4, 4) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }
        };
        matrixBTable = new JTable(matrixBModel);
        styleMatrixTable(matrixBTable);
        JScrollPane matrixBScroll = new JScrollPane(matrixBTable);
        matrixBPanel.add(matrixBScroll, BorderLayout.CENTER);
        
        matrixInputPanel.add(matrixAPanel);
        matrixInputPanel.add(matrixBPanel);
        
        mainPanel.add(matrixInputPanel, BorderLayout.NORTH);
        
        // Create operations panel
        JPanel operationsPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        
        btnMatrixAdd = new JButton("+");
        btnMatrixAdd.addActionListener(e -> performMatrixOperation("add"));
        
        btnMatrixSub = new JButton("-");
        btnMatrixSub.addActionListener(e -> performMatrixOperation("subtract"));
        
        btnMatrixMul = new JButton("×");
        btnMatrixMul.addActionListener(e -> performMatrixOperation("multiply"));
        
        btnMatrixTranspose = new JButton("Transpose");
        btnMatrixTranspose.addActionListener(e -> performMatrixOperation("transpose"));
        
        btnMatrixInverse = new JButton("Inverse");
        btnMatrixInverse.addActionListener(e -> performMatrixOperation("inverse"));
        
        btnMatrixDeterminant = new JButton("Determinant");
        btnMatrixDeterminant.addActionListener(e -> performMatrixOperation("determinant"));
        
        btnMatrixRank = new JButton("Rank");
        btnMatrixRank.addActionListener(e -> performMatrixOperation("rank"));
        
        btnMatrixAdjoint = new JButton("Adjoint");
        btnMatrixAdjoint.addActionListener(e -> performMatrixOperation("adjoint"));
        
        operationsPanel.add(btnMatrixAdd);
        operationsPanel.add(btnMatrixSub);
        operationsPanel.add(btnMatrixMul);
        operationsPanel.add(btnMatrixTranspose);
        operationsPanel.add(btnMatrixInverse);
        operationsPanel.add(btnMatrixDeterminant);
        operationsPanel.add(btnMatrixRank);
        operationsPanel.add(btnMatrixAdjoint);
        
        mainPanel.add(operationsPanel, BorderLayout.CENTER);
        
        // Create result panel
        JPanel resultPanel = new JPanel(new BorderLayout());
        JLabel resultLabel = new JLabel("Result", JLabel.CENTER);
        resultPanel.add(resultLabel, BorderLayout.NORTH);
        
        // Create result table
        matrixResultModel = new DefaultTableModel(4, 4) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        matrixResultTable = new JTable(matrixResultModel);
        styleMatrixTable(matrixResultTable);
        JScrollPane resultScroll = new JScrollPane(matrixResultTable);
        resultPanel.add(resultScroll, BorderLayout.CENTER);
        
        // Create action buttons panel
        JPanel actionButtonsPanel = new JPanel(new FlowLayout());
        btnCopyResult = new JButton("Copy Result");
        btnCopyResult.addActionListener(e -> copyMatrixResult());
        
        btnSendToMain = new JButton("Send to Main Calculator");
        btnSendToMain.addActionListener(e -> sendResultToMain());
        
        actionButtonsPanel.add(btnCopyResult);
        actionButtonsPanel.add(btnSendToMain);
        
        resultPanel.add(actionButtonsPanel, BorderLayout.SOUTH);
        
        // Add result panel to the main panel
        mainPanel.add(resultPanel, BorderLayout.SOUTH);
        
        // Add main panel to the container
        panel.add(mainPanel, BorderLayout.CENTER);
    }
    
    private void initBaseConverter(JPanel panel) {
        // Create title
        JLabel title = new JLabel("Base Converter", JLabel.CENTER);
        title.setFont(new Font(FONT_NAME, Font.BOLD, 18));
        panel.add(title, BorderLayout.NORTH);
        
        // Create input panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        
        // Binary input
        JPanel binPanel = new JPanel(new BorderLayout());
        JLabel binLabel = new JLabel("Binary (Bin):");
        binInput = new JTextArea(2, 20);
        binInput.setBorder(new LineBorder(Color.LIGHT_GRAY));
        binInput.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!isUpdating) updateOtherBases("bin");
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!isUpdating) updateOtherBases("bin");
            }
            @Override
            public void changedUpdate(DocumentEvent e) {}
        });
        binPanel.add(binLabel, BorderLayout.NORTH);
        binPanel.add(new JScrollPane(binInput), BorderLayout.CENTER);
        
        // Octal input
        JPanel octPanel = new JPanel(new BorderLayout());
        JLabel octLabel = new JLabel("Octal (Oct):");
        octInput = new JTextArea(2, 20);
        octInput.setBorder(new LineBorder(Color.LIGHT_GRAY));
        octInput.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!isUpdating) updateOtherBases("oct");
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!isUpdating) updateOtherBases("oct");
            }
            @Override
            public void changedUpdate(DocumentEvent e) {}
        });
        octPanel.add(octLabel, BorderLayout.NORTH);
        octPanel.add(new JScrollPane(octInput), BorderLayout.CENTER);
        
        // Decimal input
        JPanel decPanel = new JPanel(new BorderLayout());
        JLabel decLabel = new JLabel("Decimal (Dec):");
        decInput = new JTextArea(2, 20);
        decInput.setBorder(new LineBorder(Color.LIGHT_GRAY));
        decInput.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!isUpdating) updateOtherBases("dec");
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!isUpdating) updateOtherBases("dec");
            }
            @Override
            public void changedUpdate(DocumentEvent e) {}
        });
        decPanel.add(decLabel, BorderLayout.NORTH);
        decPanel.add(new JScrollPane(decInput), BorderLayout.CENTER);
        
        // Hexadecimal input
        JPanel hexPanel = new JPanel(new BorderLayout());
        JLabel hexLabel = new JLabel("Hexadecimal (Hex):");
        hexInput = new JTextArea(2, 20);
        hexInput.setBorder(new LineBorder(Color.LIGHT_GRAY));
        hexInput.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!isUpdating) updateOtherBases("hex");
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!isUpdating) updateOtherBases("hex");
            }
            @Override
            public void changedUpdate(DocumentEvent e) {}
        });
        hexPanel.add(hexLabel, BorderLayout.NORTH);
        hexPanel.add(new JScrollPane(hexInput), BorderLayout.CENTER);
        
        inputPanel.add(binPanel);
        inputPanel.add(octPanel);
        inputPanel.add(decPanel);
        inputPanel.add(hexPanel);
        
        panel.add(inputPanel, BorderLayout.CENTER);
        
        // Create options panel
        JPanel optionsPanel = new JPanel(new GridLayout(2, 1));
        
        // Bit size and type options
        JPanel typeOptionsPanel = new JPanel(new FlowLayout());
        bitSizeCombo = new JComboBox<>(new String[]{"8-bit", "16-bit", "32-bit", "64-bit"});
        signedCheckBox = new JCheckBox("Signed");
        floatCheckBox = new JCheckBox("Float");
        
        typeOptionsPanel.add(new JLabel("Bit Size:"));
        typeOptionsPanel.add(bitSizeCombo);
        typeOptionsPanel.add(signedCheckBox);
        typeOptionsPanel.add(floatCheckBox);
        
        // Bit operations
        JPanel bitOperationsPanel = new JPanel(new FlowLayout());
        btnAnd = new JButton("AND");
        btnOr = new JButton("OR");
        btnXor = new JButton("XOR");
        btnNot = new JButton("NOT");
        btnLeftShift = new JButton("<<");
        btnRightShift = new JButton(">>");
        
        btnAnd.addActionListener(e -> performBitOperation("and"));
        btnOr.addActionListener(e -> performBitOperation("or"));
        btnXor.addActionListener(e -> performBitOperation("xor"));
        btnNot.addActionListener(e -> performBitOperation("not"));
        btnLeftShift.addActionListener(e -> performBitOperation("leftShift"));
        btnRightShift.addActionListener(e -> performBitOperation("rightShift"));
        
        bitOperationsPanel.add(btnAnd);
        bitOperationsPanel.add(btnOr);
        bitOperationsPanel.add(btnXor);
        bitOperationsPanel.add(btnNot);
        bitOperationsPanel.add(btnLeftShift);
        bitOperationsPanel.add(btnRightShift);
        
        optionsPanel.add(typeOptionsPanel);
        optionsPanel.add(bitOperationsPanel);
        
        panel.add(optionsPanel, BorderLayout.SOUTH);
    }
    
    private void styleMatrixTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(true);
        
        // Set column widths
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(60);
        }
    }
    
    private JButton[] initButtons(int[] columns, int[] rows, JPanel panel) {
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
        
        return new JButton[]{btnC, btnBack, btnMod, btnDiv, btn7, btn8, btn9, btnMul, btn4, btn5, btn6, btnSub, btn1, btn2, btn3, btnAdd, btnPoint, btn0, btnEqual};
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
        comboTheme = new JComboBox<>(themesMap.keySet().toArray(new String[0]));
        comboTheme.setBounds(230, 5, 140, 25);
        comboTheme.setToolTipText("Theme");
        comboTheme.setCursor(new Cursor(Cursor.HAND_CURSOR));
        window.add(comboTheme);
        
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
                    window.setSize(WINDOW_WIDTH + 80, WINDOW_HEIGHT);
                    btnRoot.setVisible(true);
                    btnPower.setVisible(true);
                    btnLog.setVisible(true);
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

    private JButton createButton(String label, int x, int y, Container panel) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font("Comic Sans MS", Font.PLAIN, 28));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        panel.add(btn);

        return btn;
    }
    
    private JButton createButton(String label, int x, int y) {
        return createButton(label, x, y, window.getContentPane());
    }

    private void applyTheme(Theme theme) {
        Color bgColor = parseColor(theme.getApplicationBackground());
        Color textColor = parseColor(theme.getTextColor());
        Color numbersBg = parseColor(theme.getNumbersBackground());
        Color operatorBg = parseColor(theme.getOperatorBackground());
        Color equalBg = parseColor(theme.getBtnEqualBackground());
        Color equalText = parseColor(theme.getBtnEqualTextColor());
        
        // Apply theme to main window and tabbed pane
        window.getContentPane().setBackground(bgColor);
        tabbedPane.setBackground(bgColor);
        tabbedPane.setForeground(textColor);
        
        // Apply theme to panels
        standardPanel.setBackground(bgColor);
        scientificPanel.setBackground(bgColor);
        matrixBasePanel.setBackground(bgColor);
        
        // Apply theme to theme selector
        comboTheme.setForeground(textColor);
        comboTheme.setBackground(bgColor);
        
        // Apply theme to standard calculator components
        inputScreen.setForeground(textColor);
        inputScreen.setBackground(Color.WHITE);
        
        // Apply theme to buttons
        JButton[] buttons = {btnC, btnBack, btnMod, btnDiv, btnMul, btnSub, btnAdd, 
                            btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, 
                            btnPoint, btnEqual, btnRoot, btnPower, btnLog};
        
        for (JButton btn : buttons) {
            if (btn == null) continue;
            
            if (btn == btnC || btn == btnBack || btn == btnMod || btn == btnDiv || 
                btn == btnMul || btn == btnSub || btn == btnAdd || btn == btnRoot || 
                btn == btnPower || btn == btnLog) {
                btn.setBackground(operatorBg);
            } else if (btn == btnEqual) {
                btn.setBackground(equalBg);
                btn.setForeground(equalText);
                continue; // Skip the text color setting below
            } else {
                btn.setBackground(numbersBg);
            }
            btn.setForeground(textColor);
        }
        
        // Apply theme to matrix calculator components
        if (matrixATable != null) {
            applyThemeToTable(matrixATable, bgColor, textColor);
            applyThemeToTable(matrixBTable, bgColor, textColor);
            applyThemeToTable(matrixResultTable, bgColor, textColor);
            
            JButton[] matrixButtons = {btnMatrixAdd, btnMatrixSub, btnMatrixMul, btnMatrixTranspose,
                                      btnMatrixInverse, btnMatrixDeterminant, btnMatrixRank, btnMatrixAdjoint,
                                      btnCopyResult, btnSendToMain};
            
            for (JButton btn : matrixButtons) {
                if (btn != null) {
                    btn.setBackground(operatorBg);
                    btn.setForeground(textColor);
                }
            }
        }
        
        // Apply theme to base converter components
        if (binInput != null) {
            JTextArea[] textAreas = {binInput, octInput, decInput, hexInput};
            for (JTextArea area : textAreas) {
                area.setBackground(Color.WHITE);
                area.setForeground(textColor);
            }
            
            if (bitSizeCombo != null) {
                bitSizeCombo.setBackground(bgColor);
                bitSizeCombo.setForeground(textColor);
            }
            
            if (signedCheckBox != null) {
                signedCheckBox.setBackground(bgColor);
                signedCheckBox.setForeground(textColor);
            }
            
            if (floatCheckBox != null) {
                floatCheckBox.setBackground(bgColor);
                floatCheckBox.setForeground(textColor);
            }
            
            JButton[] baseButtons = {btnAnd, btnOr, btnXor, btnNot, btnLeftShift, btnRightShift};
            for (JButton btn : baseButtons) {
                if (btn != null) {
                    btn.setBackground(operatorBg);
                    btn.setForeground(textColor);
                }
            }
        }
    }
    
    private void applyThemeToTable(JTable table, Color bgColor, Color textColor) {
        table.setBackground(Color.WHITE);
        table.setForeground(textColor);
        table.getTableHeader().setBackground(bgColor);
        table.getTableHeader().setForeground(textColor);
        table.setGridColor(Color.LIGHT_GRAY);
    }
    
    // Matrix operations implementation
    private void performMatrixOperation(String operation) {
        try {
            // Get matrix A values
            double[][] matrixA = getMatrixValues(matrixATable);
            
            // Clear result matrix
            clearMatrix(matrixResultModel);
            
            switch (operation) {
                case "add":
                    double[][] matrixB = getMatrixValues(matrixBTable);
                    double[][] sumResult = addMatrices(matrixA, matrixB);
                    setMatrixValues(matrixResultTable, sumResult);
                    break;
                case "subtract":
                    matrixB = getMatrixValues(matrixBTable);
                    double[][] subResult = subtractMatrices(matrixA, matrixB);
                    setMatrixValues(matrixResultTable, subResult);
                    break;
                case "multiply":
                    matrixB = getMatrixValues(matrixBTable);
                    double[][] mulResult = multiplyMatrices(matrixA, matrixB);
                    setMatrixValues(matrixResultTable, mulResult);
                    break;
                case "transpose":
                    double[][] transposeResult = transposeMatrix(matrixA);
                    setMatrixValues(matrixResultTable, transposeResult);
                    break;
                case "inverse":
                    double[][] inverseResult = inverseMatrix(matrixA);
                    if (inverseResult != null) {
                        setMatrixValues(matrixResultTable, inverseResult);
                    } else {
                        JOptionPane.showMessageDialog(window, "Matrix is singular and cannot be inverted.", 
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    break;
                case "determinant":
                    double determinant = calculateDeterminant(matrixA);
                    matrixResultModel.setValueAt(String.format("%.4f", determinant), 0, 0);
                    break;
                case "rank":
                    int rank = calculateRank(matrixA);
                    matrixResultModel.setValueAt(String.valueOf(rank), 0, 0);
                    break;
                case "adjoint":
                    double[][] adjointResult = calculateAdjoint(matrixA);
                    setMatrixValues(matrixResultTable, adjointResult);
                    break;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(window, "Please enter valid numbers in the matrix.", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private double[][] getMatrixValues(JTable table) {
        double[][] matrix = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                Object value = table.getValueAt(i, j);
                if (value != null && !value.toString().trim().isEmpty()) {
                    matrix[i][j] = Double.parseDouble(value.toString());
                } else {
                    matrix[i][j] = 0;
                }
            }
        }
        return matrix;
    }
    
    private void setMatrixValues(JTable table, double[][] matrix) {
        DecimalFormat df = new DecimalFormat("0.####");
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                if (i < matrix.length && j < matrix[i].length) {
                    table.setValueAt(df.format(matrix[i][j]), i, j);
                } else {
                    table.setValueAt("", i, j);
                }
            }
        }
    }
    
    private void clearMatrix(DefaultTableModel model) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                model.setValueAt("", i, j);
            }
        }
    }
    
    private double[][] addMatrices(double[][] a, double[][] b) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i][j] = a[i][j] + b[i][j];
            }
        }
        return result;
    }
    
    private double[][] subtractMatrices(double[][] a, double[][] b) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i][j] = a[i][j] - b[i][j];
            }
        }
        return result;
    }
    
    private double[][] multiplyMatrices(double[][] a, double[][] b) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i][j] = 0;
                for (int k = 0; k < 4; k++) {
                    result[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return result;
    }
    
    private double[][] transposeMatrix(double[][] matrix) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i][j] = matrix[j][i];
            }
        }
        return result;
    }
    
    private double calculateDeterminant(double[][] matrix) {
        // For simplicity, we'll use a basic implementation for 4x4 matrices
        // This is a simplified version and may not be optimal
        // Create a 4x4 submatrix for calculation
        double[][] m = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                m[i][j] = matrix[i][j];
            }
        }
        
        // Implement determinant calculation for 4x4 matrix
        // This is a simplified approach
        return m[0][0] * m[1][1] * m[2][2] * m[3][3] +
               m[0][1] * m[1][2] * m[2][3] * m[3][0] +
               m[0][2] * m[1][3] * m[2][0] * m[3][1] +
               m[0][3] * m[1][0] * m[2][1] * m[3][2] -
               m[0][3] * m[1][2] * m[2][1] * m[3][0] -
               m[0][2] * m[1][1] * m[2][0] * m[3][3] -
               m[0][1] * m[1][0] * m[2][3] * m[3][2] -
               m[0][0] * m[1][3] * m[2][2] * m[3][1];
    }
    
    private double[][] inverseMatrix(double[][] matrix) {
        double determinant = calculateDeterminant(matrix);
        if (Math.abs(determinant) < 1e-10) {
            return null; // Singular matrix
        }
        
        double[][] adjoint = calculateAdjoint(matrix);
        double[][] inverse = new double[4][4];
        
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                inverse[i][j] = adjoint[i][j] / determinant;
            }
        }
        
        return inverse;
    }
    
    private double[][] calculateAdjoint(double[][] matrix) {
        // For a 4x4 matrix, the adjoint is the transpose of the cofactor matrix
        double[][] cofactor = new double[4][4];
        
        // Simplified cofactor calculation
        // In a real application, you would implement a proper minor calculation
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                // Create a 3x3 minor matrix
                double[][] minor = new double[3][3];
                int minorRow = 0, minorCol = 0;
                
                for (int row = 0; row < 4; row++) {
                    if (row == i) continue;
                    minorCol = 0;
                    for (int col = 0; col < 4; col++) {
                        if (col == j) continue;
                        minor[minorRow][minorCol] = matrix[row][col];
                        minorCol++;
                    }
                    minorRow++;
                }
                
                // Calculate 3x3 determinant for minor
                double minorDet = minor[0][0] * (minor[1][1] * minor[2][2] - minor[1][2] * minor[2][1]) -
                                 minor[0][1] * (minor[1][0] * minor[2][2] - minor[1][2] * minor[2][0]) +
                                 minor[0][2] * (minor[1][0] * minor[2][1] - minor[1][1] * minor[2][0]);
                
                // Apply sign
                cofactor[i][j] = Math.pow(-1, i + j) * minorDet;
            }
        }
        
        // Transpose to get adjoint
        return transposeMatrix(cofactor);
    }
    
    private int calculateRank(double[][] matrix) {
        // Simplified rank calculation using Gaussian elimination
        double[][] m = new double[4][4];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(matrix[i], 0, m[i], 0, 4);
        }
        
        int rank = 0;
        boolean[] rowSelected = new boolean[4];
        
        for (int col = 0; col < 4 && rank < 4; col++) {
            int pivot = -1;
            for (int row = 0; row < 4; row++) {
                if (!rowSelected[row] && Math.abs(m[row][col]) > 1e-10) {
                    pivot = row;
                    break;
                }
            }
            
            if (pivot == -1) {
                continue;
            }
            
            rowSelected[pivot] = true;
            rank++;
            
            // Normalize the pivot row
            double pivotValue = m[pivot][col];
            for (int j = col; j < 4; j++) {
                m[pivot][j] /= pivotValue;
            }
            
            // Eliminate other rows
            for (int row = 0; row < 4; row++) {
                if (row != pivot && Math.abs(m[row][col]) > 1e-10) {
                    double factor = m[row][col];
                    for (int j = col; j < 4; j++) {
                        m[row][j] -= factor * m[pivot][j];
                    }
                }
            }
        }
        
        return rank;
    }
    
    private void copyMatrixResult() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                Object value = matrixResultTable.getValueAt(i, j);
                if (value != null && !value.toString().trim().isEmpty()) {
                    result.append(value.toString());
                }
                if (j < 3) result.append("\t");
            }
            if (i < 3) result.append("\n");
        }
        
        StringSelection selection = new StringSelection(result.toString());
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, null);
        
        JOptionPane.showMessageDialog(window, "Matrix result copied to clipboard.");
    }
    
    private void sendResultToMain() {
        // Get the first non-empty value from the result matrix
        String value = "";
        for (int i = 0; i < 4 && value.isEmpty(); i++) {
            for (int j = 0; j < 4; j++) {
                Object cellValue = matrixResultTable.getValueAt(i, j);
                if (cellValue != null && !cellValue.toString().trim().isEmpty()) {
                    value = cellValue.toString();
                    break;
                }
            }
        }
        
        if (!value.isEmpty()) {
            inputScreen.setText(value);
            tabbedPane.setSelectedIndex(0); // Switch to Standard tab
        }
    }
    
    // Base converter implementation
    private void updateOtherBases(String sourceBase) {
        try {
            isUpdating = true;
            String value = "";
            long decimalValue = 0;
            
            switch (sourceBase) {
                case "bin":
                    value = binInput.getText().trim();
                    if (!value.isEmpty()) {
                        decimalValue = Long.parseLong(value, 2);
                    }
                    break;
                case "oct":
                    value = octInput.getText().trim();
                    if (!value.isEmpty()) {
                        decimalValue = Long.parseLong(value, 8);
                    }
                    break;
                case "dec":
                    value = decInput.getText().trim();
                    if (!value.isEmpty()) {
                        decimalValue = Long.parseLong(value);
                    }
                    break;
                case "hex":
                    value = hexInput.getText().trim();
                    if (!value.isEmpty()) {
                        decimalValue = Long.parseLong(value, 16);
                    }
                    break;
            }
            
            // Update other bases
            if (!sourceBase.equals("bin")) binInput.setText(value.isEmpty() ? "" : Long.toBinaryString(decimalValue));
            if (!sourceBase.equals("oct")) octInput.setText(value.isEmpty() ? "" : Long.toOctalString(decimalValue));
            if (!sourceBase.equals("dec")) decInput.setText(value.isEmpty() ? "" : String.valueOf(decimalValue));
            if (!sourceBase.equals("hex")) hexInput.setText(value.isEmpty() ? "" : Long.toHexString(decimalValue).toUpperCase());
            
        } catch (NumberFormatException e) {
            // Handle invalid input gracefully
        } finally {
            isUpdating = false;
        }
    }
    
    private void performBitOperation(String operation) {
        try {
            String decText = decInput.getText().trim();
            if (decText.isEmpty()) return;
            
            long value = Long.parseLong(decText);
            long result = 0;
            
            switch (operation) {
                case "not":
                    result = ~value;
                    break;
                case "and":
                    // For binary operations, we need another value
                    String secondValue = JOptionPane.showInputDialog(window, "Enter second value:");
                    if (secondValue != null && !secondValue.isEmpty()) {
                        long val2 = Long.parseLong(secondValue);
                        result = value & val2;
                    }
                    break;
                case "or":
                    secondValue = JOptionPane.showInputDialog(window, "Enter second value:");
                    if (secondValue != null && !secondValue.isEmpty()) {
                        long val2 = Long.parseLong(secondValue);
                        result = value | val2;
                    }
                    break;
                case "xor":
                    secondValue = JOptionPane.showInputDialog(window, "Enter second value:");
                    if (secondValue != null && !secondValue.isEmpty()) {
                        long val2 = Long.parseLong(secondValue);
                        result = value ^ val2;
                    }
                    break;
                case "leftShift":
                    String shiftAmount = JOptionPane.showInputDialog(window, "Enter shift amount:");
                    if (shiftAmount != null && !shiftAmount.isEmpty()) {
                        int amount = Integer.parseInt(shiftAmount);
                        result = value << amount;
                    }
                    break;
                case "rightShift":
                    shiftAmount = JOptionPane.showInputDialog(window, "Enter shift amount:");
                    if (shiftAmount != null && !shiftAmount.isEmpty()) {
                        int amount = Integer.parseInt(shiftAmount);
                        result = value >> amount;
                    }
                    break;
            }
            
            // Update all bases with the result
            isUpdating = true;
            decInput.setText(String.valueOf(result));
            binInput.setText(Long.toBinaryString(result));
            octInput.setText(Long.toOctalString(result));
            hexInput.setText(Long.toHexString(result).toUpperCase());
            isUpdating = false;
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(window, "Invalid number format.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}