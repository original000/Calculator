package com.houarizegai.calculator.converter;

import com.houarizegai.calculator.theme.properties.Theme;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class UnitConverterDrawer extends JPanel {
    
    private final JPanel categoriesPanel;
    private final List<UnitCategoryPanel> categoryPanels = new ArrayList<>();
    private Theme currentTheme;
    private final Consumer<String> sendToCalculatorCallback;
    
    public UnitConverterDrawer(Theme theme, Consumer<String> sendToCalculatorCallback) {
        this.currentTheme = theme;
        this.sendToCalculatorCallback = sendToCalculatorCallback;
        
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(350, 700));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // 创建搜索框
        JTextField searchField = new JTextField(20);
        searchField.setBorder(BorderFactory.createTitledBorder("搜索单位..."));
        searchField.setMargin(new Insets(5, 5, 5, 5));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterCategories(searchField.getText().toLowerCase());
            }
        });
        
        // 添加搜索框到顶部
        add(searchField, BorderLayout.NORTH);
        
        // 创建类别面板容器
        categoriesPanel = new JPanel();
        categoriesPanel.setLayout(new BoxLayout(categoriesPanel, BoxLayout.Y_AXIS));
        categoriesPanel.setOpaque(false);
        
        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(categoriesPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // 设置滚动速度
        
        // 添加滚动面板到中心
        add(scrollPane, BorderLayout.CENTER);
        
        // 初始化所有单位类别面板
        initializeCategoryPanels();
        
        // 应用主题
        applyTheme(theme);
        
        // 设置半透明磨砂效果
        setOpaque(false);
    }
    
    // 初始化所有单位类别面板
    private void initializeCategoryPanels() {
        Set<String> categories = ConversionEngine.getCategories();
        List<String> sortedCategories = new ArrayList<>(categories);
        
        // 按特定顺序排序单位类别
        sortedCategories.sort((cat1, cat2) -> {
            // 定义优先顺序
            List<String> priorityOrder = Arrays.asList(
                "长度", "面积", "体积", "重量", "温度", "速度",
                "压力", "能量", "功率", "时间", "数据存储", "角度"
            );
            
            int index1 = priorityOrder.indexOf(cat1);
            int index2 = priorityOrder.indexOf(cat2);
            
            if (index1 != -1 && index2 != -1) {
                return Integer.compare(index1, index2);
            } else if (index1 != -1) {
                return -1;
            } else if (index2 != -1) {
                return 1;
            } else {
                return cat1.compareTo(cat2);
            }
        });
        
        // 创建并添加每个类别的面板
        for (String category : sortedCategories) {
            UnitCategoryPanel panel = new UnitCategoryPanel(category, currentTheme, sendToCalculatorCallback);
            categoryPanels.add(panel);
            categoriesPanel.add(panel);
            categoriesPanel.add(Box.createVerticalStrut(5));
        }
        
        // 添加一个弹性空间，确保最后一个面板不会被底部遮挡
        categoriesPanel.add(Box.createVerticalGlue());
    }
    
    // 根据搜索文本过滤类别
    private void filterCategories(String searchText) {
        if (searchText.trim().isEmpty()) {
            // 显示所有类别
            for (UnitCategoryPanel panel : categoryPanels) {
                panel.setVisible(true);
            }
        } else {
            // 过滤显示匹配的类别
            for (UnitCategoryPanel panel : categoryPanels) {
                String categoryName = panel.getName();
                boolean matchesCategory = categoryName.toLowerCase().contains(searchText);
                
                // 检查单位名称是否匹配
                Set<String> units = ConversionEngine.getUnitsByCategory(categoryName);
                boolean matchesUnit = units != null && units.stream()
                        .anyMatch(unit -> unit.toLowerCase().contains(searchText));
                
                panel.setVisible(matchesCategory || matchesUnit);
            }
        }
        
        categoriesPanel.revalidate();
        categoriesPanel.repaint();
    }
    
    // 应用主题
    public void applyTheme(Theme theme) {
        this.currentTheme = theme;
        Color bgColor = convertHexToColor(theme.getApplicationBackground());
        Color textColor = convertHexToColor(theme.getTextColor());
        
        // 设置面板颜色
        setForeground(textColor);
        
        // 更新所有子组件颜色
        Component[] components = getComponents();
        for (Component component : components) {
            updateComponentColors(component, bgColor, textColor);
        }
        
        // 更新每个类别面板的主题
        for (UnitCategoryPanel panel : categoryPanels) {
            panel.applyTheme(theme);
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
            
            // 处理滚动面板特殊情况
            if (component instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) component;
                JViewport viewport = scrollPane.getViewport();
                viewport.setBackground(new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), 200));
                
                // 设置滚动条颜色
                JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                Color scrollBarBg = new Color(bgColor.getRed() - 20, 
                                            bgColor.getGreen() - 20, 
                                            bgColor.getBlue() - 20);
                verticalScrollBar.setBackground(scrollBarBg);
                verticalScrollBar.setForeground(textColor);
            }
            
            // 递归处理子组件
            Component[] children = jComponent.getComponents();
            for (Component child : children) {
                updateComponentColors(child, bgColor, textColor);
            }
        }
        
        // 设置文本颜色
        if (component instanceof JLabel || component instanceof JTextField) {
            component.setForeground(textColor);
        }
        
        // 设置输入框背景
        if (component instanceof JTextField) {
            JTextField textField = (JTextField) component;
            Color fieldBgColor = new Color(Math.min(255, bgColor.getRed() + 30), 
                                          Math.min(255, bgColor.getGreen() + 30), 
                                          Math.min(255, bgColor.getBlue() + 30), 220);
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
    
    // 重写paintComponent方法实现半透明磨砂效果
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // 获取当前主题的背景颜色
        Color bgColor = convertHexToColor(currentTheme.getApplicationBackground());
        
        // 创建半透明背景
        Graphics2D g2d = (Graphics2D) g;
        Composite oldComposite = g2d.getComposite();
        
        // 设置半透明效果
        AlphaComposite composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f);
        g2d.setComposite(composite);
        
        // 绘制背景
        g2d.setColor(new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), 220));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // 恢复原始合成模式
        g2d.setComposite(oldComposite);
        
        // 绘制边框阴影效果
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight() - 1);
    }
}