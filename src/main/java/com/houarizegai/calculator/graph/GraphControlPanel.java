package com.houarizegai.calculator.graph;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class GraphControlPanel extends JPanel {
    private final GraphPanel graphPanel;
    
    private JTextField functionField;
    private JTextField xMinField;
    private JTextField xMaxField;
    private JTextField yMinField;
    private JTextField yMaxField;
    private JSlider pointsSlider;
    private JTextArea functionListArea;
    private JButton addButton;
    private JButton clearButton;
    private JButton saveButton;
    private JButton applyBoundsButton;
    private JCheckBox gridCheckBox;
    private JButton colorButton;
    
    private Color selectedColor = Color.RED;
    
    public GraphControlPanel(GraphPanel graphPanel) {
        this.graphPanel = graphPanel;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(300, 500));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        layoutComponents();
        setupEventListeners();
    }
    
    private void initComponents() {
        // 函数输入区域
        functionField = new JTextField(20);
        functionField.setToolTipText("输入函数表达式，例如: sin(x), x^2, 3*x+2");
        
        addButton = new JButton("添加函数");
        colorButton = new JButton("选择颜色");
        colorButton.setBackground(selectedColor);
        
        // 坐标轴范围设置
        xMinField = new JTextField(8);
        xMinField.setText("-10");
        
        xMaxField = new JTextField(8);
        xMaxField.setText("10");
        
        yMinField = new JTextField(8);
        yMinField.setText("-10");
        
        yMaxField = new JTextField(8);
        yMaxField.setText("10");
        
        applyBoundsButton = new JButton("应用范围");
        
        // 采样点数滑块
        pointsSlider = new JSlider(JSlider.HORIZONTAL, 500, 5000, 2000);
        pointsSlider.setMajorTickSpacing(1000);
        pointsSlider.setMinorTickSpacing(500);
        pointsSlider.setPaintTicks(true);
        pointsSlider.setPaintLabels(true);
        pointsSlider.setToolTipText("调整采样点数 (500-5000)");
        
        // 函数列表
        functionListArea = new JTextArea(10, 25);
        functionListArea.setEditable(false);
        functionListArea.setBorder(BorderFactory.createTitledBorder("已添加的函数"));
        
        // 其他控制按钮
        clearButton = new JButton("清除画布");
        saveButton = new JButton("保存图像");
        gridCheckBox = new JCheckBox("显示网格", true);
    }
    
    private void layoutComponents() {
        // 函数输入面板
        JPanel functionInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        functionInputPanel.setBorder(BorderFactory.createTitledBorder("输入函数"));
        functionInputPanel.add(new JLabel("f(x) = "));
        functionInputPanel.add(functionField);
        functionInputPanel.add(colorButton);
        functionInputPanel.add(addButton);
        
        // 坐标轴范围面板
        JPanel boundsPanel = new JPanel(new GridLayout(3, 3, 5, 5));
        boundsPanel.setBorder(BorderFactory.createTitledBorder("坐标轴范围"));
        boundsPanel.add(new JLabel("X最小值:"));
        boundsPanel.add(new JLabel("X最大值:"));
        boundsPanel.add(new JLabel());
        boundsPanel.add(xMinField);
        boundsPanel.add(xMaxField);
        boundsPanel.add(new JLabel());
        boundsPanel.add(new JLabel("Y最小值:"));
        boundsPanel.add(new JLabel("Y最大值:"));
        boundsPanel.add(applyBoundsButton);
        boundsPanel.add(yMinField);
        boundsPanel.add(yMaxField);
        boundsPanel.add(new JLabel());
        
        // 采样点面板
        JPanel pointsPanel = new JPanel();
        pointsPanel.setBorder(BorderFactory.createTitledBorder("采样点数: " + pointsSlider.getValue()));
        pointsPanel.setLayout(new BoxLayout(pointsPanel, BoxLayout.Y_AXIS));
        pointsPanel.add(pointsSlider);
        
        // 选项面板
        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        optionsPanel.setBorder(BorderFactory.createTitledBorder("选项"));
        optionsPanel.add(gridCheckBox);
        
        // 操作按钮面板
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionsPanel.add(clearButton);
        actionsPanel.add(saveButton);
        
        // 图例说明
        JPanel legendPanel = new JPanel();
        legendPanel.setBorder(BorderFactory.createTitledBorder("图例说明"));
        JTextArea legendArea = new JTextArea(5, 25);
        legendArea.setEditable(false);
        legendArea.setLineWrap(true);
        legendArea.setWrapStyleWord(true);
        legendArea.setText(
            "支持的函数:\n"
            + "- sin(x), cos(x), tan(x)\n"
            + "- sqrt(x), log(x), ln(x)\n"
            + "- exp(x), pow(x,y)\n"
            + "- pi, e (常量)\n"
            + "\n操作提示:\n"
            + "- 鼠标滚轮: 缩放\n"
            + "- 鼠标拖拽: 平移\n"
            + "- 右键菜单: 更多选项"
        );
        legendPanel.add(new JScrollPane(legendArea));
        
        // 添加所有面板
        add(functionInputPanel);
        add(Box.createVerticalStrut(10));
        add(boundsPanel);
        add(Box.createVerticalStrut(10));
        add(pointsPanel);
        add(Box.createVerticalStrut(10));
        add(optionsPanel);
        add(Box.createVerticalStrut(10));
        add(actionsPanel);
        add(Box.createVerticalStrut(10));
        add(new JScrollPane(functionListArea));
        add(Box.createVerticalStrut(10));
        add(legendPanel);
        add(Box.createVerticalGlue());
    }
    
    private void setupEventListeners() {
        // 添加函数按钮
        addButton.addActionListener(e -> {
            try {
                addFunction();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "添加函数时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 确保按钮可见
        addButton.setPreferredSize(new Dimension(80, 25));
        addButton.setMinimumSize(new Dimension(80, 25));
        addButton.setToolTipText("添加函数");
        
        // 按Enter键添加函数
        functionField.addActionListener(e -> addFunction());
        
        // 颜色选择按钮
        colorButton.addActionListener(e -> {
            try {
                Color newColor = JColorChooser.showDialog(this, "选择函数颜色", selectedColor);
                if (newColor != null) {
                    selectedColor = newColor;
                    colorButton.setBackground(selectedColor);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "选择颜色时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 应用范围按钮
        applyBoundsButton.addActionListener(e -> {
            try {
                applyBounds();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "应用坐标轴范围时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 采样点数滑块
        pointsSlider.addChangeListener(e -> {
            try {
                JSlider source = (JSlider) e.getSource();
                if (!source.getValueIsAdjusting()) {
                    int numPoints = source.getValue();
                    graphPanel.setNumPoints(numPoints);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "调整采样点数时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 显示网格选项
        gridCheckBox.addActionListener(e -> {
            try {
                graphPanel.setShowGrid(gridCheckBox.isSelected());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "设置网格显示时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 清除画布按钮
        clearButton.addActionListener(e -> {
            try {
                graphPanel.clearAll();
                updateFunctionList();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "清除画布时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // 保存图像按钮
        saveButton.addActionListener(e -> {
            try {
                saveImage();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "保存图像时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    private void addFunction() {
        String expression = functionField.getText().trim();
        if (expression.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入函数表达式", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        try {
            // 预处理表达式
            String processedExpr = preprocessExpression(expression);
            
            // 验证表达式（使用多个值验证）
            try {  
                evaluateExpression(processedExpr, 0);
                evaluateExpression(processedExpr, 1);
                evaluateExpression(processedExpr, -1);
            } catch (Exception e) {
                // 尝试简化表达式验证
                try {
                    // 使用简单的正则表达式检查基本语法
                    if (!isValidBasicSyntax(processedExpr)) {
                        throw new RuntimeException("表达式语法不正确");
                    }
                    // 如果验证失败但基本语法看起来正确，可以尝试直接添加
                    System.out.println("警告: 表达式验证部分失败，但将尝试添加: " + processedExpr);
                } catch (Exception ex) {
                    throw new RuntimeException("表达式验证失败: " + e.getMessage());
                }
            }
            
            // 添加函数到绘图面板
            boolean added = graphPanel.addFunction(processedExpr);
            if (added) {
                functionField.setText("");
                updateFunctionList();
            }
        } catch (Exception e) {
            String errorMsg = "无效的函数表达式: " + e.getMessage();
            System.err.println(errorMsg); // 记录到控制台以帮助调试
            JOptionPane.showMessageDialog(this, errorMsg, "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 预处理表达式
    private String preprocessExpression(String expr) {
        String processed = expr.trim();
        // 移除多余的空格
        processed = processed.replaceAll("\\s+", "");
        // 处理常见的表达式格式
        if (!processed.contains("x") && !processed.contains("X")) {
            // 如果没有x变量，可能是常数函数
            try {
                Double.parseDouble(processed);
                return processed; // 是常数，可以直接返回
            } catch (NumberFormatException e) {
                // 不是纯数字，但也没有x变量，保持原样
            }
        }
        return processed;
    }
    
    // 基本语法检查
    private boolean isValidBasicSyntax(String expr) {
        // 检查括号匹配
        int bracketCount = 0;
        for (char c : expr.toCharArray()) {
            if (c == '(') bracketCount++;
            if (c == ')') bracketCount--;
            if (bracketCount < 0) return false;
        }
        if (bracketCount != 0) return false;
        
        // 检查是否包含非法字符
        if (expr.matches(".*[^0-9xX\\+\\-\\*/\\^\\(\\)\\.\\sEe].*")) {
            // 允许的字符：数字、x、运算符、括号、小数点、空格、E/e（科学计数法）
            return false;
        }
        
        return true;
    }
    
    private void applyBounds() {
        try {
            double xMin = Double.parseDouble(xMinField.getText());
            double xMax = Double.parseDouble(xMaxField.getText());
            double yMin = Double.parseDouble(yMinField.getText());
            double yMax = Double.parseDouble(yMaxField.getText());
            
            if (xMin >= xMax) {
                throw new IllegalArgumentException("X最小值必须小于X最大值");
            }
            if (yMin >= yMax) {
                throw new IllegalArgumentException("Y最小值必须小于Y最大值");
            }
            
            graphPanel.setBounds(xMin, xMax, yMin, yMax);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的数值", "错误", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void saveImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存图像");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG图像", "png"));
        fileChooser.setSelectedFile(new File("function_plot.png"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filePath = file.getAbsolutePath();
            
            // 确保文件扩展名为.png
            if (!filePath.toLowerCase().endsWith(".png")) {
                filePath += ".png";
            }
            
            if (graphPanel.saveImage(filePath)) {
                JOptionPane.showMessageDialog(this, "图像已成功保存", "成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "保存图像失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void updateFunctionList() {
        StringBuilder sb = new StringBuilder();
        int index = 1;
        for (GraphPanel.FunctionPlot plot : graphPanel.getFunctionPlots()) {
            sb.append(index++).append(": ").append(plot.getExpression()).append("\n");
        }
        functionListArea.setText(sb.toString());
    }
    
    // 改进的表达式验证器
    private double evaluateExpression(String expression, double x) {
        // 基本的表达式清理和转换
        String evalExpr = expression.trim();
        
        // 替换常见函数
        evalExpr = evalExpr.replaceAll("(?i)sin\\((.*?)\\)", "Math.sin($1)");
        evalExpr = evalExpr.replaceAll("(?i)cos\\((.*?)\\)", "Math.cos($1)");
        evalExpr = evalExpr.replaceAll("(?i)tan\\((.*?)\\)", "Math.tan($1)");
        evalExpr = evalExpr.replaceAll("(?i)sqrt\\((.*?)\\)", "Math.sqrt($1)");
        evalExpr = evalExpr.replaceAll("(?i)log10\\((.*?)\\)", "Math.log10($1)");
        evalExpr = evalExpr.replaceAll("(?i)log\\((.*?)\\)", "Math.log($1)");
        evalExpr = evalExpr.replaceAll("(?i)ln\\((.*?)\\)", "Math.log($1)");
        evalExpr = evalExpr.replaceAll("(?i)exp\\((.*?)\\)", "Math.exp($1)");
        evalExpr = evalExpr.replaceAll("(?i)pow\\((.*?),\\s*(.*?)\\)", "Math.pow($1, $2)");
        
        // 处理x^2这样的幂运算
        evalExpr = evalExpr.replaceAll("x\\^(\\d+)", "Math.pow(x, $1)");
        evalExpr = evalExpr.replaceAll("(\\d+)\\^(\\d+)", "Math.pow($1, $2)");
        
        // 替换常量
        evalExpr = evalExpr.replaceAll("(?i)pi", "Math.PI");
        evalExpr = evalExpr.replaceAll("(?i)e", "Math.E");
        
        // 替换变量x
        evalExpr = evalExpr.replaceAll("(?<!\\w)x(?!\\w)", Double.toString(x));
        
        // 处理隐式乘法
        evalExpr = evalExpr.replaceAll("(\\d)([A-Za-z])", "$1*$2");
        evalExpr = evalExpr.replaceAll("([A-Za-z])\\(", "$1*");
        evalExpr = evalExpr.replaceAll("\\)\\(", ")*");
        evalExpr = evalExpr.replaceAll("\\)\\d", ")*");
        evalExpr = evalExpr.replaceAll("(\\d+)x", "$1*x");
        
        // 添加基本的安全检查
        if (evalExpr.contains("eval") || evalExpr.contains("new") || evalExpr.contains("function")) {
            throw new RuntimeException("表达式包含不安全的操作");
        }
        
        // 使用JavaScript引擎计算
        try {
            javax.script.ScriptEngineManager manager = new javax.script.ScriptEngineManager();
            javax.script.ScriptEngine engine = null;
            
            // 尝试多种可能的引擎名称
            String[] engineNames = {"JavaScript", "js", "Nashorn", "Rhino"};
            for (String name : engineNames) {
                engine = manager.getEngineByName(name);
                if (engine != null) {
                    break;
                }
            }
            
            // 如果找不到JavaScript引擎，使用简单的表达式解析器
            if (engine == null) {
                System.err.println("警告: 未找到JavaScript引擎，使用简单表达式解析器");
                return simpleEvaluate(evalExpr);
            }
            
            Object result = engine.eval(evalExpr);
            return Double.parseDouble(result.toString());
        } catch (Exception e) {
            // 提供更详细的错误信息
            String errorMsg = "表达式验证失败: " + e.getMessage();
            // 常见错误的友好提示
            if (evalExpr.contains("undefined") || evalExpr.contains("NaN")) {
                errorMsg = "表达式包含无效的操作"; 
            } else if (e.getMessage() != null && e.getMessage().contains("Cannot invoke ")) {
                errorMsg = "表达式计算引擎不可用，请检查Java环境"; 
            }
            throw new RuntimeException(errorMsg, e);
        }
    }
    
    // 简单的表达式解析器，作为JavaScript引擎的降级方案
    private double simpleEvaluate(String expr) {
        try {
            // 尝试直接解析为数字（常数）
            return Double.parseDouble(expr);
        } catch (NumberFormatException e) {
            // 对于简单表达式的基本处理
            if (expr.equals("0")) return 0.0;
            if (expr.equals("1")) return 1.0;
            if (expr.equals("-1")) return -1.0;
            
            // 返回一个默认值，允许添加函数但显示警告
            System.err.println("警告: 使用简单表达式解析器，仅支持常数，返回默认值0");
            return 0.0;
        }
    }
}