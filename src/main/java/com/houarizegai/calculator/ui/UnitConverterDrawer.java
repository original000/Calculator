package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.ui.ConversionEngine;
import com.houarizegai.calculator.ui.ConversionHistory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UnitConverterDrawer extends JPanel {
    private static final int DRAWER_WIDTH = 320;
    private static final int ANIMATION_DURATION = 300; // 动画持续时间（毫秒）
    
    private boolean isExpanded = false;
    private ConversionHistory history;
    private Map<String, UnitCategoryPanel> categoryPanels;
    private PlaceholderTextField searchField;
    private JPanel categoriesPanel;
    
    public UnitConverterDrawer(ConversionHistory history) {
        this.history = history;
        this.categoryPanels = new HashMap<>();
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(DRAWER_WIDTH, 0));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // 搜索框
        searchField = new PlaceholderTextField(20);
        searchField.setPlaceholder("搜索单位...");
        searchField.addActionListener(e -> filterCategories());
        add(searchField, BorderLayout.NORTH);
        
        // 分类面板
        categoriesPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        JScrollPane scrollPane = new JScrollPane(categoriesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);
        
        // 初始化所有单位分类
        initUnitCategories();
    }
    
    private void initUnitCategories() {
        // 所有单位分类
        String[] categories = {"长度", "面积", "体积", "重量", "温度", "速度", "压力", "能量", "功率", "时间", "数据存储", "角度"};
        
        for (String category : categories) {
            // 获取该分类下的所有单位
            java.util.Map<String, Double> unitsMap = ConversionEngine.getUnitsByCategory(category);
            java.util.List<String> units = new java.util.ArrayList<>(unitsMap.keySet());
            UnitCategoryPanel panel = new UnitCategoryPanel(category, units, history);
            categoryPanels.put(category, panel);
            categoriesPanel.add(panel);
        }
    }
    
    private void filterCategories() {
        String searchText = searchField.getText().toLowerCase();
        
        // 显示匹配搜索条件的分类
        for (Map.Entry<String, UnitCategoryPanel> entry : categoryPanels.entrySet()) {
            String category = entry.getKey();
            UnitCategoryPanel panel = entry.getValue();
            
            if (category.toLowerCase().contains(searchText) || 
                entry.getValue().getCategory().toLowerCase().contains(searchText)) {
                panel.setVisible(true);
            } else {
                panel.setVisible(false);
            }
        }
        
        // 重新布局
        categoriesPanel.revalidate();
        categoriesPanel.repaint();
    }
    
    public void toggleDrawer() {
        isExpanded = !isExpanded;
        
        // 这里可以添加动画效果
        if (isExpanded) {
            setPreferredSize(new Dimension(DRAWER_WIDTH, getParent().getHeight()));
        } else {
            setPreferredSize(new Dimension(DRAWER_WIDTH, 0));
        }
        
        getParent().revalidate();
        getParent().repaint();
    }
    
    public boolean isExpanded() {
        return isExpanded;
    }
    
    public void setDarkMode(boolean darkMode) {
        Color bgColor = darkMode ? new Color(45, 45, 45) : Color.WHITE;
        Color fgColor = darkMode ? Color.WHITE : Color.BLACK;
        Color borderColor = darkMode ? new Color(70, 70, 70) : new Color(184, 207, 229);
        
        setBackground(bgColor);
        
        // 更新搜索框
        searchField.setBackground(darkMode ? new Color(60, 60, 60) : Color.WHITE);
        searchField.setForeground(fgColor);
        searchField.setBorder(BorderFactory.createLineBorder(borderColor));
        
        // 更新分类面板
        categoriesPanel.setBackground(bgColor);
        
        // 更新所有单位分类面板
        for (UnitCategoryPanel panel : categoryPanels.values()) {
            panel.setDarkMode(darkMode);
        }
    }
    
    private static class PlaceholderTextField extends JTextField {
        private String placeholder;
        
        public PlaceholderTextField(int columns) {
            super(columns);
        }
        
        public void setPlaceholder(String placeholder) {
            this.placeholder = placeholder;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            if (placeholder != null && getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.GRAY);
                g2.setFont(getFont().deriveFont(Font.ITALIC));
                g2.drawString(placeholder, getInsets().left, g.getFontMetrics().getAscent() + getInsets().top);
                g2.dispose();
            }
        }
    }
}