package com.houarizegai.calculator.converter;

import com.houarizegai.calculator.theme.properties.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;
import java.util.function.Consumer;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.Clipboard;

public class UnitCategoryPanel extends JPanel {
    
    private final String category;
    private final JPanel contentPanel;
    private JTextField inputField1;
    private JTextField inputField2;
    private JComboBox<String> unitCombo1;
    private JComboBox<String> unitCombo2;
    private final JPanel historyPanel;
    private JButton copyButton;
    private JButton sendToCalculatorButton;
    private final ConversionHistory history;
    private boolean isExpanded = false;
    private Theme currentTheme;
    private final Consumer<String> sendToCalculatorCallback;
    
    public UnitCategoryPanel(String category, Theme theme, Consumer<String> sendToCalculatorCallback) {
        this.category = category;
        this.currentTheme = theme;
        this.sendToCalculatorCallback = sendToCalculatorCallback;
        this.history = new ConversionHistory(category);
        
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(5, 5, 5, 5));
        setOpaque(false);
        
        // 创建可折叠的标题栏
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // 创建内容面板
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPanel.setOpaque(false);
        contentPanel.setVisible(false);
        
        // 创建转换区域
        JPanel conversionPanel = createConversionPanel();
        contentPanel.add(conversionPanel);
        
        // 创建历史记录区域
        historyPanel = new JPanel();
        historyPanel.setLayout(new BoxLayout(historyPanel, BoxLayout.Y_AXIS));
        historyPanel.setBorder(BorderFactory.createTitledBorder("最近转换 (点击重用)"));
        historyPanel.setOpaque(false);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(historyPanel);
        
        // 添加历史记录监听器
        history.addListener(this::updateHistoryPanel);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // 应用主题
        applyTheme(theme);
    }
    
    // 创建标题栏
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));
        header.setOpaque(false);
        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel titleLabel = new JLabel(category);
        titleLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        titleLabel.setBorder(new EmptyBorder(8, 10, 8, 10));
        
        JLabel expandIcon = new JLabel("+");
        expandIcon.setBorder(new EmptyBorder(0, 0, 0, 10));
        
        header.add(titleLabel, BorderLayout.CENTER);
        header.add(expandIcon, BorderLayout.EAST);
        
        header.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleExpand();
                expandIcon.setText(isExpanded ? "-" : "+");
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                header.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                header.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));
            }
        });
        
        return header;
    }
    
    // 创建转换区域面板
    private JPanel createConversionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 第一个输入区域
        inputField1 = new JTextField(10);
        inputField1.setHorizontalAlignment(JTextField.RIGHT);
        inputField1.setFocusable(true);
        inputField1.setEditable(true);
        inputField1.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                convertFromField1();
            }
        });
        // 添加KeyListener以在按下Enter键时进行转换
        inputField1.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    convertFromField1();
                    e.consume();
                }
            }
        });
        
        // 第一个单位选择器
        Set<String> units = ConversionEngine.getUnitsByCategory(category);
        String[] unitArray = units.toArray(new String[0]);
        Arrays.sort(unitArray, Comparator.naturalOrder());
        
        unitCombo1 = new JComboBox<>(unitArray);
        unitCombo1.addActionListener(e -> convertFromField1());
        
        // 交换按钮
        JButton swapButton = new JButton("← →");
        swapButton.addActionListener(e -> swapUnits());
        
        // 第二个输入区域
        inputField2 = new JTextField(10);
        inputField2.setHorizontalAlignment(JTextField.RIGHT);
        inputField2.setFocusable(true);
        inputField2.setEditable(true);
        inputField2.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                convertFromField2();
            }
        });
        // 添加KeyListener以在按下Enter键时进行转换
        inputField2.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    convertFromField2();
                    e.consume();
                }
            }
        });
        
        // 第二个单位选择器
        unitCombo2 = new JComboBox<>(unitArray);
        if (unitArray.length > 1) {
            unitCombo2.setSelectedIndex(1); // 默认选择第二个单位
        }
        unitCombo2.addActionListener(e -> convertFromField1());
        
        // 复制和发送按钮
        JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionButtonsPanel.setOpaque(false);
        
        copyButton = new JButton("复制结果");
        copyButton.addActionListener(e -> copyResult());
        
        sendToCalculatorButton = new JButton("发送到计算器");
        sendToCalculatorButton.addActionListener(e -> sendToCalculator());
        
        actionButtonsPanel.add(copyButton);
        actionButtonsPanel.add(sendToCalculatorButton);
        
        // 添加组件到面板
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        panel.add(inputField1, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        panel.add(unitCombo1, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(swapButton, gbc);
        
        gbc.gridy = 2;
        panel.add(inputField2, gbc);
        
        gbc.gridx = 1;
        panel.add(unitCombo2, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(actionButtonsPanel, gbc);
        
        return panel;
    }
    
    // 切换展开/收起状态
    private void toggleExpand() {
        isExpanded = !isExpanded;
        contentPanel.setVisible(isExpanded);
        revalidate();
        repaint();
    }
    
    // 从第一个输入框转换到第二个
    private void convertFromField1() {
        String text = inputField1.getText().trim();
        if (text.isEmpty()) return;
        
        try {
            double value = Double.parseDouble(text);
            String fromUnit = (String) unitCombo1.getSelectedItem();
            String toUnit = (String) unitCombo2.getSelectedItem();
            
            double result = ConversionEngine.convert(category, fromUnit, toUnit, value);
            inputField2.setText(formatResult(result));
            
            // 添加到历史记录
            history.addRecord(value, fromUnit, result, toUnit);
        } catch (NumberFormatException e) {
            // 输入不是有效数字，清空第二个输入框
            inputField2.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "转换错误: " + e.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 从第二个输入框转换到第一个
    private void convertFromField2() {
        String text = inputField2.getText().trim();
        if (text.isEmpty()) return;
        
        try {
            double value = Double.parseDouble(text);
            String fromUnit = (String) unitCombo2.getSelectedItem();
            String toUnit = (String) unitCombo1.getSelectedItem();
            
            double result = ConversionEngine.convert(category, fromUnit, toUnit, value);
            inputField1.setText(formatResult(result));
            
            // 添加到历史记录
            history.addRecord(value, fromUnit, result, toUnit);
        } catch (NumberFormatException e) {
            inputField1.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "转换错误: " + e.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 交换单位和值
    private void swapUnits() {
        // 保存当前状态
        String tempText = inputField1.getText();
        String tempUnit = (String) unitCombo1.getSelectedItem();
        
        // 交换值和单位
        inputField1.setText(inputField2.getText());
        unitCombo1.setSelectedItem(unitCombo2.getSelectedItem());
        
        inputField2.setText(tempText);
        unitCombo2.setSelectedItem(tempUnit);
        
        // 触发转换
        if (!inputField1.getText().trim().isEmpty()) {
            convertFromField1();
        } else if (!inputField2.getText().trim().isEmpty()) {
            convertFromField2();
        }
    }
    
    // 格式化转换结果
    private String formatResult(double value) {
        // 使用DecimalFormat避免科学计数法并合理控制小数位
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator('.');
        
        if (Math.abs(value - Math.round(value)) < 1e-10) {
            return String.valueOf((long) value);
        }
        
        DecimalFormat format = new DecimalFormat("0.##########", symbols);
        return format.format(value);
    }
    
    // 更新历史记录面板
    private void updateHistoryPanel(java.util.List<ConversionHistory.ConversionRecord> records) {
        historyPanel.removeAll();
        
        if (records.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无转换记录");
            emptyLabel.setForeground(new Color(150, 150, 150));
            emptyLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
            historyPanel.add(emptyLabel);
        } else {
            // 倒序显示，最新的在上面
            for (int i = records.size() - 1; i >= 0; i--) {
                ConversionHistory.ConversionRecord record = records.get(i);
                JLabel historyItem = new JLabel(record.toString());
                historyItem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                historyItem.setBorder(new EmptyBorder(3, 3, 3, 3));
                historyItem.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        // 点击历史记录时填充输入
                        inputField1.setText(formatResult(record.getFromValue()));
                        unitCombo1.setSelectedItem(record.getFromUnit());
                        unitCombo2.setSelectedItem(record.getToUnit());
                        convertFromField1();
                    }
                    
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        historyItem.setBackground(Color.LIGHT_GRAY);
                        historyItem.setOpaque(true);
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        historyItem.setOpaque(false);
                    }
                });
                historyPanel.add(historyItem);
            }
        }
        
        historyPanel.revalidate();
        historyPanel.repaint();
    }
    
    // 复制结果到剪贴板
    private void copyResult() {
        String result = inputField2.getText();
        if (!result.isEmpty()) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new StringSelection(result), null);
            
            // 显示复制成功提示
            JDialog toast = new JDialog((Frame) SwingUtilities.getWindowAncestor(this));
            toast.setUndecorated(true);
            toast.setOpacity(0.8f);  // 修改为float类型
            toast.add(new JLabel("已复制到剪贴板"));
            toast.pack();
            toast.setLocationRelativeTo(this);
            toast.setVisible(true);
            
            // 2秒后自动关闭
            Timer timer = new Timer(2000, e -> toast.dispose());
            timer.setRepeats(false);
            timer.start();
        }
    }
    
    // 发送结果到主计算器
    private void sendToCalculator() {
        String result = inputField2.getText();
        if (!result.isEmpty() && sendToCalculatorCallback != null) {
            sendToCalculatorCallback.accept(result);
        }
    }
    
    // 应用主题
    public void applyTheme(Theme theme) {
        this.currentTheme = theme;
        Color bgColor = convertHexToColor(theme.getApplicationBackground());
        Color textColor = convertHexToColor(theme.getTextColor());
        
        // 设置面板和组件颜色
        setForeground(textColor);
        
        // 更新所有文本组件颜色
        Component[] components = contentPanel.getComponents();
        for (Component component : components) {
            updateComponentColors(component, bgColor, textColor);
        }
        
        revalidate();
        repaint();
    }
    
    // 递归更新组件颜色
    private void updateComponentColors(Component component, Color bgColor, Color textColor) {
        if (component instanceof JComponent) {
            JComponent jComponent = (JComponent) component;
            
            // 设置边框颜色
            Border border = jComponent.getBorder();
            if (border instanceof TitledBorder) {
                TitledBorder titledBorder = (TitledBorder) border;
                titledBorder.setTitleColor(textColor);
            }
            
            // 递归处理子组件
            Component[] children = jComponent.getComponents();
            for (Component child : children) {
                updateComponentColors(child, bgColor, textColor);
            }
        }
        
        // 设置文本颜色
        if (component instanceof JLabel || component instanceof JTextField || 
            component instanceof JComboBox || component instanceof JButton) {
            component.setForeground(textColor);
        }
        
        // 设置按钮背景
        if (component instanceof JButton) {
            JButton button = (JButton) component;
            Color buttonBgColor = new Color(Math.min(255, bgColor.getRed() + 20), 
                                           Math.min(255, bgColor.getGreen() + 20), 
                                           Math.min(255, bgColor.getBlue() + 20));
            button.setBackground(buttonBgColor);
        }
        
        // 设置输入框背景
        if (component instanceof JTextField) {
            JTextField textField = (JTextField) component;
            Color fieldBgColor = new Color(Math.min(255, bgColor.getRed() + 30), 
                                          Math.min(255, bgColor.getGreen() + 30), 
                                          Math.min(255, bgColor.getBlue() + 30));
            textField.setBackground(fieldBgColor);
        }
    }
    
    // 辅助方法：将十六进制颜色字符串转换为Color对象
    private Color convertHexToColor(String hex) {
        try {
            // 验证十六进制字符串格式
            if (hex == null || hex.length() < 6) {
                return Color.WHITE;
            }
            
            // 确保提取的子字符串有效
            int r = Math.min(255, Math.max(0, Integer.valueOf(hex.substring(0, 2), 16)));
            int g = Math.min(255, Math.max(0, Integer.valueOf(hex.substring(2, 4), 16)));
            int b = Math.min(255, Math.max(0, Integer.valueOf(hex.substring(4, 6), 16)));
            
            return new Color(r, g, b);
        } catch (Exception e) {
            return Color.WHITE;
        }
    }
    
    // 字符串选择内容类，用于剪贴板操作
    private static class StringSelection implements Transferable, ClipboardOwner {
        private final String data;
        
        public StringSelection(String data) {
            this.data = data;
        }
        
        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[] { DataFlavor.stringFlavor };
        }
        
        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return flavor.equals(DataFlavor.stringFlavor);
        }
        
        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return data;
        }
        
        @Override
        public void lostOwnership(Clipboard clipboard, Transferable contents) {
            // 不需要实现
        }
    }
}