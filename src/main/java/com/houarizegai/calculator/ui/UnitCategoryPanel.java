package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.util.ColorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.List;

public class UnitCategoryPanel extends JPanel {
    private static final int MAX_HISTORY_SIZE = 5;
    
    private String categoryName;
    private String[] units;
    private boolean isExpanded;
    
    private JPanel headerPanel;
    private JPanel contentPanel;
    private JComboBox<String> unit1Combo;
    private JComboBox<String> unit2Combo;
    private JTextField value1Field;
    private JTextField value2Field;
    private JButton swapButton;
    private JButton copyButton;
    private JButton sendToCalculatorButton;
    private JPanel historyPanel;
    
    private ConversionEngine conversionEngine;
    private ConversionHistory conversionHistory;
    
    private Theme currentTheme;

    public UnitCategoryPanel(String categoryName, String[] units, Theme theme) {
        this.categoryName = categoryName;
        this.units = units;
        this.isExpanded = true;
        this.currentTheme = theme;
        
        this.conversionEngine = new ConversionEngine();
        this.conversionHistory = new ConversionHistory(MAX_HISTORY_SIZE);
        
        initComponents();
        applyTheme(theme);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        
        // Header Panel
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
        headerPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel categoryLabel = new JLabel(categoryName);
        categoryLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        
        JLabel expandIcon = new JLabel("▼");
        
        headerPanel.add(categoryLabel, BorderLayout.WEST);
        headerPanel.add(expandIcon, BorderLayout.EAST);
        
        headerPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                toggleExpand();
                expandIcon.setText(isExpanded ? "▼" : "▶");
            }
        });
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Content Panel
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Conversion Panel
        JPanel conversionPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Unit 1
        unit1Combo = new JComboBox<>(units);
        unit1Combo.setPreferredSize(new Dimension(120, 30));
        gbc.gridx = 0;
        gbc.gridy = 0;
        conversionPanel.add(unit1Combo, gbc);
        
        value1Field = new JTextField(10);
        value1Field.setText("0");
        gbc.gridx = 1;
        gbc.gridy = 0;
        conversionPanel.add(value1Field, gbc);
        
        // Swap Button
        swapButton = new JButton("← →");
        swapButton.setPreferredSize(new Dimension(60, 30));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        conversionPanel.add(swapButton, gbc);
        gbc.gridwidth = 1;
        
        // Unit 2
        unit2Combo = new JComboBox<>(units);
        if (units.length > 1) {
            unit2Combo.setSelectedIndex(1);
        }
        unit2Combo.setPreferredSize(new Dimension(120, 30));
        gbc.gridx = 0;
        gbc.gridy = 2;
        conversionPanel.add(unit2Combo, gbc);
        
        value2Field = new JTextField(10);
        value2Field.setText("0");
        value2Field.setEditable(false);
        gbc.gridx = 1;
        gbc.gridy = 2;
        conversionPanel.add(value2Field, gbc);
        
        // Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        copyButton = new JButton("Copy");
        copyButton.setPreferredSize(new Dimension(80, 25));
        
        sendToCalculatorButton = new JButton("Send to Calc");
        sendToCalculatorButton.setPreferredSize(new Dimension(100, 25));
        
        actionPanel.add(copyButton);
        actionPanel.add(sendToCalculatorButton);
        
        // History Panel
        historyPanel = new JPanel();
        historyPanel.setLayout(new BoxLayout(historyPanel, BoxLayout.Y_AXIS));
        historyPanel.setBorder(BorderFactory.createTitledBorder("Recent Conversions"));
        
        // Add all components to content panel
        contentPanel.add(conversionPanel);
        contentPanel.add(actionPanel);
        contentPanel.add(historyPanel);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Add listeners
        addConversionListeners();
        addSwapListener();
        addActionButtonListeners();
    }

    private void addConversionListeners() {
        // Listen to value1 changes
        value1Field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                convertFromValue1();
            }
        });
        
        value1Field.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                convertFromValue1();
            }
        });
        
        // Listen to unit1 changes
        unit1Combo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                convertFromValue1();
            }
        });
        
        // Listen to unit2 changes
        unit2Combo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                convertFromValue1();
            }
        });
    }

    private void addSwapListener() {
        swapButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                swapUnits();
            }
        });
    }

    private void addActionButtonListeners() {
        copyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String result = value2Field.getText();
                if (!result.isEmpty()) {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(result), null);
                    JOptionPane.showMessageDialog(UnitCategoryPanel.this, "Result copied to clipboard!");
                }
            }
        });
        
        sendToCalculatorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String result = value2Field.getText();
                if (!result.isEmpty()) {
                    // This will be implemented in CalculatorUI to send result to main calculator
                    JOptionPane.showMessageDialog(UnitCategoryPanel.this, "Result sent to calculator!");
                }
            }
        });
    }

    private void convertFromValue1() {
        try {
            double value1 = Double.parseDouble(value1Field.getText());
            String unit1 = (String) unit1Combo.getSelectedItem();
            String unit2 = (String) unit2Combo.getSelectedItem();
            
            double value2 = conversionEngine.convert(categoryName, value1, unit1, unit2);
            value2Field.setText(String.format("%.6g", value2));
            
            // Add to history
            conversionHistory.addConversion(categoryName, value1, unit1, value2, unit2);
            updateHistoryPanel();
        } catch (NumberFormatException e) {
            value2Field.setText("");
        }
    }

    private void swapUnits() {
        // Swap values
        String tempValue = value1Field.getText();
        value1Field.setText(value2Field.getText());
        value2Field.setText(tempValue);
        
        // Swap units
        int tempIndex = unit1Combo.getSelectedIndex();
        unit1Combo.setSelectedIndex(unit2Combo.getSelectedIndex());
        unit2Combo.setSelectedIndex(tempIndex);
    }

    private void toggleExpand() {
        isExpanded = !isExpanded;
        contentPanel.setVisible(isExpanded);
        revalidate();
        repaint();
    }

    private void updateHistoryPanel() {
        historyPanel.removeAll();
        
        List<ConversionHistory.ConversionRecord> records = conversionHistory.getRecords();
        for (ConversionHistory.ConversionRecord record : records) {
            JButton historyButton = new JButton(record.toString());
            historyButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            historyButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, historyButton.getPreferredSize().height));
            historyButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Fill back the values from history
                    value1Field.setText(String.valueOf(record.getValue1()));
                    unit1Combo.setSelectedItem(record.getUnit1());
                    unit2Combo.setSelectedItem(record.getUnit2());
                    convertFromValue1();
                }
            });
            
            historyPanel.add(historyButton);
            historyPanel.add(Box.createVerticalStrut(3));
        }
        
        historyPanel.revalidate();
        historyPanel.repaint();
    }

    public void applyTheme(Theme theme) {
        this.currentTheme = theme;
        
        setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        
        // Header panel
        headerPanel.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        ((JLabel) headerPanel.getComponent(0)).setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        ((JLabel) headerPanel.getComponent(1)).setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        
        // Content panel
        contentPanel.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        
        // Conversion panel components
        unit1Combo.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        unit1Combo.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        unit2Combo.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        unit2Combo.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        
        value1Field.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        value1Field.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        value2Field.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        value2Field.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        
        swapButton.setBackground(ColorUtil.hex2Color(theme.getOperatorBackground()));
        swapButton.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        
        // Action buttons
        copyButton.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        copyButton.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        sendToCalculatorButton.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        sendToCalculatorButton.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        
        // History panel
        historyPanel.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        for (Component comp : historyPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                btn.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
                btn.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
            }
        }
    }

    public String getCategoryName() {
        return categoryName;
    }

    public boolean hasMatchingUnit(String searchText) {
        for (String unit : units) {
            if (unit.toLowerCase().contains(searchText)) {
                return true;
            }
        }
        return false;
    }

    // Helper class for StringSelection
    private static class StringSelection implements Transferable {
        private String data;

        public StringSelection(String data) {
            this.data = data;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.stringFlavor};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.stringFlavor.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException { 
            if (DataFlavor.stringFlavor.equals(flavor)) {
                return data;
            }
            throw new UnsupportedFlavorException(flavor);
        }
    }
}