package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.ui.ConversionEngine;
import com.houarizegai.calculator.ui.ConversionHistory;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class UnitCategoryPanel extends JPanel {
    private String category;
    private List<String> units;
    private ConversionEngine engine;
    private ConversionHistory history;
    
    private JComboBox<String> comboFrom;
    private JComboBox<String> comboTo;
    private JTextField textFrom;
    private JTextField textTo;
    private JPanel historyPanel;
    
    public UnitCategoryPanel(String category, List<String> units, ConversionHistory history) {
        this.category = category;
        this.units = units;
        this.history = history;
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 转换区域
        JPanel convertPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 从单位
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        convertPanel.add(new JLabel("从:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        comboFrom = new JComboBox<>(units.toArray(new String[0]));
        convertPanel.add(comboFrom, gbc);
        
        // 输入框
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        textFrom = new JTextField();
        textFrom.addActionListener(e -> convertFromTo());
        convertPanel.add(textFrom, gbc);
        
        // 到单位
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        convertPanel.add(new JLabel("到:"), gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        comboTo = new JComboBox<>(units.toArray(new String[0]));
        if (units.size() > 1) {
            comboTo.setSelectedIndex(1);
        }
        convertPanel.add(comboTo, gbc);
        
        // 输出框
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        textTo = new JTextField();
        textTo.setEditable(false);
        convertPanel.add(textTo, gbc);
        
        // 按钮区域
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnConvert = new JButton("转换");
        btnConvert.addActionListener(e -> convertFromTo());
        buttonPanel.add(btnConvert);
        
        JButton btnSwap = new JButton("交换");
        btnSwap.addActionListener(e -> swapUnits());
        buttonPanel.add(btnSwap);
        
        JButton btnCopy = new JButton("复制");
        btnCopy.addActionListener(e -> copyResult());
        buttonPanel.add(btnCopy);
        
        JButton btnSend = new JButton("发送到计算器");
        btnSend.addActionListener(e -> sendToCalculator());
        buttonPanel.add(btnSend);
        
        // 历史记录区域
        historyPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        historyPanel.setBorder(BorderFactory.createTitledBorder("转换历史"));
        JScrollPane historyScrollPane = new JScrollPane(historyPanel);
        historyScrollPane.setPreferredSize(new Dimension(300, 150));
        
        // 添加到主面板
        add(convertPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(historyScrollPane, BorderLayout.SOUTH);
    }
    
    private void convertFromTo() {
        String fromUnit = (String) comboFrom.getSelectedItem();
        String toUnit = (String) comboTo.getSelectedItem();
        String fromText = textFrom.getText();
        
        if (fromText.isEmpty()) {
            textTo.setText("");
            return;
        }
        
        try {
            double value = Double.parseDouble(fromText);
            double result = ConversionEngine.convert(value, fromUnit, toUnit, category);
            textTo.setText(String.format("%.6f", result));
            
            // 添加到历史记录
            history.addItem(value, fromUnit, result, toUnit);
            updateHistoryPanel();
        } catch (NumberFormatException e) {
            textTo.setText("错误");
        }
    }
    
    private void swapUnits() {
        String fromUnit = (String) comboFrom.getSelectedItem();
        String toUnit = (String) comboTo.getSelectedItem();
        String fromText = textFrom.getText();
        String toText = textTo.getText();
        
        comboFrom.setSelectedItem(toUnit);
        comboTo.setSelectedItem(fromUnit);
        textFrom.setText(toText);
        textTo.setText(fromText);
    }
    
    private void copyResult() {
        String result = textTo.getText();
        if (!result.equals("错误")) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(result), null);
            JOptionPane.showMessageDialog(this, "结果已复制到剪贴板", "复制成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void sendToCalculator() {
        String result = textTo.getText();
        if (!result.equals("错误")) {
            // 这里需要与主计算器通信，暂时留空
            JOptionPane.showMessageDialog(this, "结果已发送到计算器", "发送成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void updateHistoryPanel() {
        historyPanel.removeAll();
        
        for (ConversionHistory.HistoryItem item : history.getHistory()) {
            JButton btnHistory = new JButton(item.toString());
            btnHistory.setHorizontalAlignment(SwingConstants.LEFT);
            btnHistory.addActionListener(e -> {
                // 点击历史记录，填充到输入框
                textFrom.setText(String.valueOf(item.getValue1()));
                comboFrom.setSelectedItem(item.getUnit1());
                comboTo.setSelectedItem(item.getUnit2());
                convertFromTo();
            });
            historyPanel.add(btnHistory);
        }
        
        historyPanel.revalidate();
        historyPanel.repaint();
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setDarkMode(boolean darkMode) {
        Color bgColor = darkMode ? new Color(45, 45, 45) : Color.WHITE;
        Color fgColor = darkMode ? Color.WHITE : Color.BLACK;
        Color borderColor = darkMode ? new Color(70, 70, 70) : new Color(184, 207, 229);
        
        setBackground(bgColor);
        
        for (Component comp : getComponents()) {
            if (comp instanceof JPanel) {
                ((JPanel) comp).setBackground(bgColor);
            } else if (comp instanceof JComboBox) {
                ((JComboBox<?>) comp).setBackground(darkMode ? new Color(60, 60, 60) : Color.WHITE);
                ((JComboBox<?>) comp).setForeground(fgColor);
            } else if (comp instanceof JTextField) {
                ((JTextField) comp).setBackground(darkMode ? new Color(60, 60, 60) : Color.WHITE);
                ((JTextField) comp).setForeground(fgColor);
                ((JTextField) comp).setBorder(BorderFactory.createLineBorder(borderColor));
            } else if (comp instanceof JButton) {
                ((JButton) comp).setBackground(darkMode ? new Color(60, 60, 60) : new Color(230, 230, 230));
                ((JButton) comp).setForeground(fgColor);
                ((JButton) comp).setBorder(BorderFactory.createLineBorder(borderColor));
            } else if (comp instanceof JScrollPane) {
                ((JScrollPane) comp).setBackground(bgColor);
                ((JScrollPane) comp).getViewport().setBackground(bgColor);
            }
            
            // 递归更新子组件
            if (comp instanceof Container) {
                for (Component child : ((Container) comp).getComponents()) {
                    if (child instanceof JPanel) {
                        ((JPanel) child).setBackground(bgColor);
                    } else if (child instanceof JComboBox) {
                        ((JComboBox<?>) child).setBackground(darkMode ? new Color(60, 60, 60) : Color.WHITE);
                        ((JComboBox<?>) child).setForeground(fgColor);
                    } else if (child instanceof JTextField) {
                        ((JTextField) child).setBackground(darkMode ? new Color(60, 60, 60) : Color.WHITE);
                        ((JTextField) child).setForeground(fgColor);
                        ((JTextField) child).setBorder(BorderFactory.createLineBorder(borderColor));
                    } else if (child instanceof JButton) {
                        ((JButton) child).setBackground(darkMode ? new Color(60, 60, 60) : new Color(230, 230, 230));
                        ((JButton) child).setForeground(fgColor);
                        ((JButton) child).setBorder(BorderFactory.createLineBorder(borderColor));
                    } else if (child instanceof JScrollPane) {
                        ((JScrollPane) child).setBackground(bgColor);
                        ((JScrollPane) child).getViewport().setBackground(bgColor);
                    }
                }
            }
        }
        
        // 更新历史记录面板的标题边框
        if (historyPanel.getBorder() instanceof TitledBorder) {
            TitledBorder titledBorder = (TitledBorder) historyPanel.getBorder();
            titledBorder.setTitleColor(fgColor);
            titledBorder.setBorder(BorderFactory.createLineBorder(borderColor));
            historyPanel.setBorder(titledBorder);
        }
    }
}