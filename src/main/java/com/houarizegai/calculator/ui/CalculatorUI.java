package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;

import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.IOException;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.datatransfer.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

public class CalculatorUI {

    private static final String FONT_NAME = "Comic Sans MS";
    private static final String DOUBLE_OR_NUMBER_REGEX = "([-]?\\d+[.]\\d*)|(\\d+)|(-\\d+)";
    private static final String APPLICATION_TITLE = "Calculator";
    private static final int WINDOW_WIDTH = 410;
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
    
    private JTabbedPane tabbedPane;
    private JPanel standardPanel, formulaPanel;
    private JTextArea latexInputArea;
    private JLabel formulaOutputLabel;
    private DefaultListModel<String> formulaHistoryModel;
    private JList<String> formulaHistoryList;
    private JButton btnCopyToClipboard, btnSendToCalculator, btnSaveAsPNG;
    private Timer renderTimer;
    private List<String> formulaHistory;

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
        
        // 初始化面板
        standardPanel = new JPanel();
        standardPanel.setLayout(null);
        
        formulaPanel = new JPanel();
        formulaPanel.setLayout(null);
        
        // 创建JTabbedPane
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Calculator", standardPanel);
        tabbedPane.addTab("Formula", formulaPanel);

        int[] columns = {MARGIN_X, MARGIN_X + 90, MARGIN_X + 90 * 2, MARGIN_X + 90 * 3, MARGIN_X + 90 * 4};
        int[] rows = {MARGIN_Y, MARGIN_Y + 100, MARGIN_Y + 100 + 80, MARGIN_Y + 100 + 80 * 2, MARGIN_Y + 100 + 80 * 3, MARGIN_Y + 100 + 80 * 4};

        // 初始化计算器组件到standardPanel
        initInputScreen(columns, rows, standardPanel);
        initButtons(columns, rows, standardPanel);
        initCalculatorTypeSelector(standardPanel);
        initThemeSelector(standardPanel);
        
        // 初始化公式编辑器组件到formulaPanel
        initFormulaEditor();

        // 将tabbedPane添加到窗口
        window.setLayout(new BorderLayout());
        window.add(tabbedPane, BorderLayout.CENTER);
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

    private void initFormulaEditor() {
        // 初始化LaTeX输入区域
        JLabel latexInputLabel = new JLabel("LaTeX输入:");
        latexInputLabel.setBounds(20, 20, 100, 25);
        formulaPanel.add(latexInputLabel);
        
        latexInputArea = new JTextArea();
        latexInputArea.setBounds(20, 50, 200, 100);
        latexInputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        latexInputArea.setLineWrap(true);
        JScrollPane latexInputScroll = new JScrollPane(latexInputArea);
        latexInputScroll.setBounds(20, 50, 200, 100);
        formulaPanel.add(latexInputScroll);
        
        // 初始化公式渲染区域
        JLabel formulaOutputTitleLabel = new JLabel("渲染结果:");
        formulaOutputTitleLabel.setBounds(230, 20, 100, 25);
        formulaPanel.add(formulaOutputTitleLabel);
        
        formulaOutputLabel = new JLabel();
        formulaOutputLabel.setBounds(230, 50, 200, 150);
        formulaOutputLabel.setBorder(BorderFactory.createEtchedBorder());
        formulaOutputLabel.setHorizontalAlignment(SwingConstants.CENTER);
        formulaOutputLabel.setVerticalAlignment(SwingConstants.CENTER);
        formulaPanel.add(formulaOutputLabel);
        
        // 初始化历史公式列表
        JLabel historyLabel = new JLabel("历史公式:");
        historyLabel.setBounds(20, 170, 100, 25);
        formulaPanel.add(historyLabel);
        
        formulaHistoryModel = new DefaultListModel<>();
        formulaHistory = new ArrayList<>();
        formulaHistoryList = new JList<>(formulaHistoryModel);
        formulaHistoryList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane historyScroll = new JScrollPane(formulaHistoryList);
        historyScroll.setBounds(20, 200, 300, 150);
        formulaPanel.add(historyScroll);
        
        // 添加双击历史记录的事件
        formulaHistoryList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int index = formulaHistoryList.locationToIndex(e.getPoint());
                    if (index != -1) {
                        latexInputArea.setText(formulaHistory.get(index));
                        renderLatexFormula(latexInputArea.getText());
                    }
                }
            }
        });
        
        // 初始化功能按钮
        int buttonY = 200;
        btnCopyToClipboard = new JButton("复制图片");
        btnCopyToClipboard.setBounds(330, buttonY, 100, 30);
        btnCopyToClipboard.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCopyToClipboard.addActionListener(e -> copyFormulaToClipboard());
        formulaPanel.add(btnCopyToClipboard);
        
        buttonY += 40;
        btnSendToCalculator = new JButton("发送结果");
        btnSendToCalculator.setBounds(330, buttonY, 100, 30);
        btnSendToCalculator.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSendToCalculator.addActionListener(e -> sendResultToCalculator());
        formulaPanel.add(btnSendToCalculator);
        
        buttonY += 40;
        btnSaveAsPNG = new JButton("保存PNG");
        btnSaveAsPNG.setBounds(330, buttonY, 100, 30);
        btnSaveAsPNG.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSaveAsPNG.addActionListener(e -> saveFormulaAsPNG());
        formulaPanel.add(btnSaveAsPNG);
        
        // 添加LaTeX输入变化监听器，实现实时渲染
        latexInputArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                scheduleRendering();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                scheduleRendering();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                scheduleRendering();
            }
        });
        
        // 初始化定时器，用于延迟渲染，避免频繁更新
        renderTimer = new Timer(300, e -> renderLatexFormula(latexInputArea.getText()));
        renderTimer.setRepeats(false);
    }
    
    private void scheduleRendering() {
        renderTimer.restart();
    }
    
    private void renderLatexFormula(String latexCode) {
        try {
            if (latexCode.trim().isEmpty()) {
                formulaOutputLabel.setIcon(null);
                formulaOutputLabel.setText("请输入LaTeX代码");
                return;
            }
            
            // 使用JLaTeXMath渲染公式
            org.scilab.forge.jlatexmath.TeXFormula formula = new org.scilab.forge.jlatexmath.TeXFormula(latexCode);
            org.scilab.forge.jlatexmath.TeXIcon icon = formula.createTeXIcon(2, 20);
            icon.setInsets(new java.awt.Insets(5, 5, 5, 5));
            
            // 创建BufferedImage
            BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, icon.getIconWidth(), icon.getIconHeight());
            icon.paintIcon(new JLabel(), g2, 0, 0);
            g2.dispose();
            
            // 设置到标签
            formulaOutputLabel.setIcon(new ImageIcon(image));
            formulaOutputLabel.setText("");
            
            // 添加到历史记录（如果是新公式）
            if (!formulaHistory.contains(latexCode)) {
                formulaHistory.add(0, latexCode);
                formulaHistoryModel.clear();
                for (String formulaStr : formulaHistory) {
                    formulaHistoryModel.addElement(formulaStr);
                }
            }
        } catch (Exception e) {
            formulaOutputLabel.setIcon(null);
            formulaOutputLabel.setText("渲染错误: " + e.getMessage());
        }
    }
    
    private void copyFormulaToClipboard() {
        try {
            JLabel label = formulaOutputLabel;
            if (label.getIcon() instanceof ImageIcon) {
                ImageIcon icon = (ImageIcon) label.getIcon();
                Image image = icon.getImage();
                
                ImageTransferable imageSelection = new ImageTransferable(image);
                Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                clipboard.setContents(imageSelection, null);
                
                JOptionPane.showMessageDialog(window, "公式图片已复制到剪贴板！");
            } else {
                JOptionPane.showMessageDialog(window, "没有可复制的公式图片！");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(window, "复制失败: " + e.getMessage());
        }
    }
    
    private void sendResultToCalculator() {
        // 简单的实现，将输入的内容发送到计算器输入框
        String latexCode = latexInputArea.getText().trim();
        if (!latexCode.isEmpty()) {
            // 这里可以添加解析逻辑，尝试提取计算结果
            // 目前简化为直接发送LaTeX代码
            inputScreen.setText(latexCode);
            // 切换到计算器标签页
            tabbedPane.setSelectedIndex(0);
            JOptionPane.showMessageDialog(window, "已将内容发送到计算器！");
        } else {
            JOptionPane.showMessageDialog(window, "请先输入LaTeX公式！");
        }
    }
    
    private void saveFormulaAsPNG() {
        try {
            JLabel label = formulaOutputLabel;
            if (label.getIcon() instanceof ImageIcon) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("保存公式图片");
                fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG图片", "png"));
                fileChooser.setSelectedFile(new File("formula.png"));
                
                if (fileChooser.showSaveDialog(window) == JFileChooser.APPROVE_OPTION) {
                    File file = fileChooser.getSelectedFile();
                    if (!file.getName().toLowerCase().endsWith(".png")) {
                        file = new File(file.getAbsolutePath() + ".png");
                    }
                    
                    ImageIcon icon = (ImageIcon) label.getIcon();
                    BufferedImage image = new BufferedImage(
                            icon.getIconWidth(), 
                            icon.getIconHeight(), 
                            BufferedImage.TYPE_INT_ARGB);
                    Graphics g = image.createGraphics();
                    g.setColor(Color.WHITE);
                    g.fillRect(0, 0, icon.getIconWidth(), icon.getIconHeight());
                    icon.paintIcon(null, g, 0, 0);
                    g.dispose();
                    
                    ImageIO.write(image, "png", file);
                    JOptionPane.showMessageDialog(window, "公式图片已保存！");
                }
            } else {
                JOptionPane.showMessageDialog(window, "没有可保存的公式图片！");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(window, "保存失败: " + e.getMessage());
        }
    }
    
    // 用于复制图片到剪贴板的辅助类
    private static class ImageTransferable implements Transferable {
        private final Image image;
        
        public ImageTransferable(Image image) {
            this.image = image;
        }
        
        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[] { DataFlavor.imageFlavor };
        }
        
        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }
        
        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
            if (!DataFlavor.imageFlavor.equals(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return image;
        }
    }
    
    private void initThemeSelector(Container panel) {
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

    private void initInputScreen(int[] columns, int[] rows, Container panel) {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(columns[0], rows[0], 350, 70);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        panel.add(inputScreen);
    }
    
    // 为了兼容性保留旧方法，内部调用新方法
    private void initInputScreen(int[] columns, int[] rows) {
        initInputScreen(columns, rows, window.getContentPane());
    }

    private void initCalculatorTypeSelector(Container panel) {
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

    private void initButtons(int[] columns, int[] rows, Container panel) {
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

        btnRoot = createButton("sqrt", columns[4], rows[1], panel);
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
                selectedOperator = ' '; // Using space instead of special character to avoid encoding issues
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

        btnLog = createButton("log", columns[4], rows[3], panel);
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

    private JComboBox<String> createComboBox(String[] items, int x, int y, String toolTip, Container panel) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBounds(x, y, 140, 25);
        combo.setToolTipText(toolTip);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(combo);

        return combo;
    }
    
    // 为了兼容性保留旧方法，内部调用新方法
    private JComboBox<String> createComboBox(String[] items, int x, int y, String toolTip) {
        return createComboBox(items, x, y, toolTip, window.getContentPane());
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
    
    // 为了兼容性保留旧方法，内部调用新方法
    private JButton createButton(String label, int x, int y) {
        return createButton(label, x, y, window.getContentPane());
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
    }
}