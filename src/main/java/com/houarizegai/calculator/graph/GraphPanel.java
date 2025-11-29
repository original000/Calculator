package com.houarizegai.calculator.graph;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.awt.datatransfer.*;

import java.util.*;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.*;
import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.util.ColorUtil;

public class GraphPanel extends JPanel implements MouseWheelListener, MouseListener, MouseMotionListener {
    private final List<FunctionPlot> functionPlots = new ArrayList<>();
    private final List<Color> availableColors = Arrays.asList(
            Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA, Color.ORANGE, Color.CYAN
    );
    
    private double xMin = -10;
    private double xMax = 10;
    private double yMin = -10;
    private double yMax = 10;
    private int numPoints = 2000;
    
    private boolean showGrid = true;
    private boolean showCoordinates = true;
    private boolean antiAliasing = true;
    private boolean darkBackground = false;
    
    private Point mouseStartPoint;
    private double[] startBounds;
    private Point2D.Double currentMousePos = null;
    
    // 鼠标绘图相关变量
    private boolean isDrawing = false;
    private List<Point> drawnPoints = new ArrayList<>();
    private Color drawingColor = Color.BLACK;
    private int drawingLineWidth = 2;
    
    // 主题相关颜色
    private Color textColor;
    private Color gridColor;
    private Color axisColor;
    private Color backgroundColor;
    
    public GraphPanel() {
        setPreferredSize(new Dimension(600, 400));
        addMouseWheelListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        
        // 初始化默认颜色
        updateColorsBasedOnBackground();
        
        // 设置右键菜单
        JPopupMenu popupMenu = createPopupMenu();
        setComponentPopupMenu(popupMenu);
    }
    
    // 鼠标事件处理已经在构造函数中的适配器中实现
    
    private void updateColorsBasedOnBackground() {
        if (darkBackground) {
            backgroundColor = Color.BLACK;
            textColor = Color.WHITE;
            gridColor = new Color(50, 50, 50);
            axisColor = Color.LIGHT_GRAY;
        } else {
            backgroundColor = Color.WHITE;
            textColor = Color.BLACK;
            gridColor = new Color(220, 220, 220);
            axisColor = Color.BLACK;
        }
    }
    
    // 应用主题
    public void applyTheme(Theme theme) {
        this.textColor = ColorUtil.hex2Color(theme.getTextColor());
        this.gridColor = new Color(220, 220, 220); // 可以根据主题调整
        this.axisColor = ColorUtil.hex2Color(theme.getTextColor());
        repaint();
    }
    
    private JPopupMenu createPopupMenu() {
        JPopupMenu popupMenu = new JPopupMenu();
        
        JMenuItem copyItem = new JMenuItem("复制图像到剪贴板");
        copyItem.addActionListener(e -> copyImageToClipboard());
        
        JMenuItem toggleAntiAliasing = new JMenuItem("切换抗锯齿");
        toggleAntiAliasing.addActionListener(e -> {
            antiAliasing = !antiAliasing;
            repaint();
        });
        
        JMenuItem toggleDarkBackground = new JMenuItem("切换深色背景");
        toggleDarkBackground.addActionListener(e -> {
            darkBackground = !darkBackground;
            updateColorsBasedOnBackground();
            repaint();
        });
        
        popupMenu.add(copyItem);
        popupMenu.add(toggleAntiAliasing);
        popupMenu.add(toggleDarkBackground);
        
        return popupMenu;
    }
    
    private void copyImageToClipboard() {
        try {
            BufferedImage image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            paint(g2d);
            g2d.dispose();
            
            ImageTransferable transferable = new ImageTransferable(image);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(transferable, null);
            JOptionPane.showMessageDialog(this, "图像已复制到剪贴板", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "复制图像失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public boolean addFunction(String expression) {
        if (functionPlots.size() >= 5) {
            JOptionPane.showMessageDialog(this, "最多只能绘制5条函数曲线", "提示", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        Color color = availableColors.get(functionPlots.size() % availableColors.size());
        FunctionPlot plot = new FunctionPlot(expression, color);
        functionPlots.add(plot);
        repaint();
        return true;
    }
    
    public void clearAll() {
        functionPlots.clear();
        drawnPoints.clear();
        repaint();
    }
    
    public void clearDrawnContent() {
        drawnPoints.clear();
        repaint();
    }
    
    public void setBounds(double xMin, double xMax, double yMin, double yMax) {
        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;
        repaint();
    }
    
    public void setNumPoints(int numPoints) {
        this.numPoints = Math.max(100, Math.min(5000, numPoints));
        repaint();
    }
    
    public void setShowGrid(boolean showGrid) {
        this.showGrid = showGrid;
        repaint();
    }
    
    public List<FunctionPlot> getFunctionPlots() {
        return functionPlots;
    }
    
    private Point toScreenCoordinates(Point2D.Double point) {
        int x = (int) ((point.x - xMin) / (xMax - xMin) * getWidth());
        int y = (int) ((yMax - point.y) / (yMax - yMin) * getHeight());
        return new Point(x, y);
    }
    
    private Point2D.Double toWorldCoordinates(Point point) {
        double x = xMin + (double) point.x / getWidth() * (xMax - xMin);
        double y = yMax - (double) point.y / getHeight() * (yMax - yMin);
        return new Point2D.Double(x, y);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // 设置背景
        g2d.setColor(backgroundColor);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // 设置抗锯齿
        if (antiAliasing) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        }
        
        // 绘制网格
        if (showGrid) {
            drawGrid(g2d);
        }
        
        // 绘制坐标轴
        drawAxes(g2d);
        
        // 绘制函数
        for (FunctionPlot plot : functionPlots) {
            drawFunction(g2d, plot);
        }
        
        // 绘制用户鼠标绘制的线条
        if (!drawnPoints.isEmpty()) {
            g2d.setColor(drawingColor);
            g2d.setStroke(new BasicStroke(drawingLineWidth));
            
            for (int i = 1; i < drawnPoints.size(); i++) {
                Point p1 = drawnPoints.get(i - 1);
                Point p2 = drawnPoints.get(i);
                g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
        }
        
        // 显示鼠标坐标
        if (showCoordinates && currentMousePos != null) {
            drawMouseCoordinates(g2d);
        }
    }
    
    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(gridColor);
        
        // 计算合适的网格间距
        double xRange = xMax - xMin;
        double yRange = yMax - yMin;
        
        double xStep = Math.pow(10, Math.floor(Math.log10(xRange / 10)));
        double yStep = Math.pow(10, Math.floor(Math.log10(yRange / 10)));
        
        // 绘制垂直网格线
        for (double x = Math.ceil(xMin / xStep) * xStep; x <= xMax; x += xStep) {
            if (Math.abs(x) < 1e-10) continue; // 跳过坐标轴位置
            Point p1 = toScreenCoordinates(new Point2D.Double(x, yMin));
            Point p2 = toScreenCoordinates(new Point2D.Double(x, yMax));
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
        
        // 绘制水平网格线
        for (double y = Math.ceil(yMin / yStep) * yStep; y <= yMax; y += yStep) {
            if (Math.abs(y) < 1e-10) continue; // 跳过坐标轴位置
            Point p1 = toScreenCoordinates(new Point2D.Double(xMin, y));
            Point p2 = toScreenCoordinates(new Point2D.Double(xMax, y));
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }
    
    private void drawAxes(Graphics2D g2d) {
        g2d.setColor(axisColor);
        g2d.setStroke(new BasicStroke(2));
        
        // X轴
        if (yMin <= 0 && yMax >= 0) {
            Point origin = toScreenCoordinates(new Point2D.Double(xMin, 0));
            Point end = toScreenCoordinates(new Point2D.Double(xMax, 0));
            g2d.drawLine(origin.x, origin.y, end.x, end.y);
            
            // X轴箭头
            int arrowSize = 10;
            g2d.drawLine(end.x, end.y, end.x - arrowSize, end.y - arrowSize / 2);
            g2d.drawLine(end.x, end.y, end.x - arrowSize, end.y + arrowSize / 2);
        }
        
        // Y轴
        if (xMin <= 0 && xMax >= 0) {
            Point origin = toScreenCoordinates(new Point2D.Double(0, yMin));
            Point end = toScreenCoordinates(new Point2D.Double(0, yMax));
            g2d.drawLine(origin.x, origin.y, end.x, end.y);
            
            // Y轴箭头
            int arrowSize = 10;
            g2d.drawLine(end.x, end.y, end.x - arrowSize / 2, end.y - arrowSize);
            g2d.drawLine(end.x, end.y, end.x + arrowSize / 2, end.y - arrowSize);
        }
        
        // 绘制刻度和标签
        drawAxisLabels(g2d);
    }
    
    private void drawAxisLabels(Graphics2D g2d) {
        FontMetrics metrics = g2d.getFontMetrics();
        g2d.setColor(textColor);
        
        // X轴刻度
        double xRange = xMax - xMin;
        double xStep = Math.pow(10, Math.floor(Math.log10(xRange / 8)));
        
        for (double x = Math.ceil(xMin / xStep) * xStep; x <= xMax; x += xStep) {
            if (Math.abs(x) < 1e-10) continue;
            Point p = toScreenCoordinates(new Point2D.Double(x, 0));
            
            // 绘制刻度线
            g2d.drawLine(p.x, p.y - 5, p.x, p.y + 5);
            
            // 绘制标签
            String label = String.format("%.1f", x);
            int labelWidth = metrics.stringWidth(label);
            g2d.drawString(label, p.x - labelWidth / 2, p.y + 20);
        }
        
        // Y轴刻度
        double yRange = yMax - yMin;
        double yStep = Math.pow(10, Math.floor(Math.log10(yRange / 8)));
        
        for (double y = Math.ceil(yMin / yStep) * yStep; y <= yMax; y += yStep) {
            if (Math.abs(y) < 1e-10) continue;
            Point p = toScreenCoordinates(new Point2D.Double(0, y));
            
            // 绘制刻度线
            g2d.drawLine(p.x - 5, p.y, p.x + 5, p.y);
            
            // 绘制标签
            String label = String.format("%.1f", y);
            int labelWidth = metrics.stringWidth(label);
            g2d.drawString(label, p.x - labelWidth - 5, p.y + 5);
        }
    }
    
    private void drawFunction(Graphics2D g2d, FunctionPlot plot) {
        g2d.setColor(plot.getColor());
        g2d.setStroke(new BasicStroke(2));
        
        List<Point> points = new ArrayList<>();
        double step = (xMax - xMin) / numPoints;
        
        for (int i = 0; i <= numPoints; i++) {
            double x = xMin + i * step;
            try {
                double y = evaluateExpression(plot.getExpression(), x);
                if (!Double.isNaN(y) && !Double.isInfinite(y) && y >= yMin && y <= yMax) {
                    points.add(toScreenCoordinates(new Point2D.Double(x, y)));
                } else if (!points.isEmpty()) {
                    // 断开不连续点
                    drawPolyline(g2d, points);
                    points.clear();
                }
            } catch (Exception e) {
                // 忽略计算错误，断开绘制
                if (!points.isEmpty()) {
                    drawPolyline(g2d, points);
                    points.clear();
                }
            }
        }
        
        if (!points.isEmpty()) {
            drawPolyline(g2d, points);
        }
    }
    
    private void drawPolyline(Graphics2D g2d, List<Point> points) {
        if (points.size() < 2) return;
        
        int[] xPoints = new int[points.size()];
        int[] yPoints = new int[points.size()];
        
        for (int i = 0; i < points.size(); i++) {
            xPoints[i] = points.get(i).x;
            yPoints[i] = points.get(i).y;
        }
        
        g2d.drawPolyline(xPoints, yPoints, points.size());
    }
    
    private void drawMouseCoordinates(Graphics2D g2d) {
        if (currentMousePos == null) return;
        
        String text = String.format("(%.2f, %.2f)", currentMousePos.x, currentMousePos.y);
        
        // 绘制半透明背景
        FontMetrics metrics = g2d.getFontMetrics();
        int width = metrics.stringWidth(text) + 10;
        int height = metrics.getHeight() + 4;
        
        g2d.setColor(new Color(255, 255, 255, 200));
        g2d.fillRect(10, 10, width, height);
        
        // 绘制文本
        g2d.setColor(textColor);
        g2d.drawString(text, 15, 25);
    }
    
    // 简单的表达式计算器
    private double evaluateExpression(String expression, double x) {
        // 替换常见函数
        expression = expression.replaceAll("(?i)sin\\((.*?)\\)", "Math.sin($1)");
        expression = expression.replaceAll("(?i)cos\\((.*?)\\)", "Math.cos($1)");
        expression = expression.replaceAll("(?i)tan\\((.*?)\\)", "Math.tan($1)");
        expression = expression.replaceAll("(?i)sqrt\\((.*?)\\)", "Math.sqrt($1)");
        expression = expression.replaceAll("(?i)log\\((.*?)\\)", "Math.log($1)");
        expression = expression.replaceAll("(?i)ln\\((.*?)\\)", "Math.log($1)");
        expression = expression.replaceAll("(?i)exp\\((.*?)\\)", "Math.exp($1)");
        expression = expression.replaceAll("(?i)pow\\((.*?),\\s*(.*?)\\)", "Math.pow($1, $2)");
        
        // 处理隐式乘法
        expression = expression.replaceAll("(\\d)([a-zA-Z])", "$1*$2");
        expression = expression.replaceAll("([a-zA-Z])\\(", "$1*");
        expression = expression.replaceAll("\\)\\(", ")*");
        expression = expression.replaceAll("\\)\\d", ")*");
        
        // 替换变量x
        expression = expression.replaceAll("(?<!\\w)x(?!\\w)", "(" + x + ")");
        
        // 处理常量
        expression = expression.replaceAll("(?i)pi", "Math.PI");
        expression = expression.replaceAll("(?i)e", "Math.E");
        
        // 使用JavaScript引擎计算表达式
        try {
            javax.script.ScriptEngineManager manager = new javax.script.ScriptEngineManager();
            javax.script.ScriptEngine engine = manager.getEngineByName("JavaScript");
            Object result = engine.eval(expression);
            return Double.parseDouble(result.toString());
        } catch (Exception e) {
            throw new RuntimeException("表达式计算错误: " + expression, e);
        }
    }
    
    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        // 计算鼠标位置对应的世界坐标
        Point2D.Double mouseWorldPos = toWorldCoordinates(e.getPoint());
        
        // 缩放因子
        double zoomFactor = e.getWheelRotation() > 0 ? 1.2 : 0.8;
        
        // 以鼠标位置为中心进行缩放
        double newXRange = (xMax - xMin) * zoomFactor;
        double newYRange = (yMax - yMin) * zoomFactor;
        
        double mouseXRatio = (mouseWorldPos.x - xMin) / (xMax - xMin);
        double mouseYRatio = (mouseWorldPos.y - yMin) / (yMax - yMin);
        
        xMin = mouseWorldPos.x - newXRange * mouseXRatio;
        xMax = mouseWorldPos.x + newXRange * (1 - mouseXRatio);
        yMin = mouseWorldPos.y - newYRange * mouseYRatio;
        yMax = mouseWorldPos.y + newYRange * (1 - mouseYRatio);
        
        repaint();
    }
    
    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) { // 左键拖拽
            mouseStartPoint = e.getPoint();
            startBounds = new double[]{xMin, xMax, yMin, yMax};
        }
    }
    
    @Override
    public void mouseReleased(MouseEvent e) {
        mouseStartPoint = null;
        startBounds = null;
    }
    
    @Override
    public void mouseDragged(MouseEvent e) {
        if (mouseStartPoint == null || startBounds == null) return;
        
        double dx = e.getX() - mouseStartPoint.x;
        double dy = e.getY() - mouseStartPoint.y;
        
        double xRange = startBounds[1] - startBounds[0];
        double yRange = startBounds[3] - startBounds[2];
        
        double worldDx = -dx * xRange / getWidth();
        double worldDy = dy * yRange / getHeight();
        
        xMin = startBounds[0] + worldDx;
        xMax = startBounds[1] + worldDx;
        yMin = startBounds[2] + worldDy;
        yMax = startBounds[3] + worldDy;
        
        repaint();
    }
    
    @Override
    public void mouseMoved(MouseEvent e) {
        currentMousePos = toWorldCoordinates(e.getPoint());
        repaint();
    }
    
    @Override
    public void mouseClicked(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {
        currentMousePos = null;
        repaint();
    }
    
    // 保存图像到文件
    public boolean saveImage(String filePath) {
        try {
            BufferedImage image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            paint(g2d);
            g2d.dispose();
            
            javax.imageio.ImageIO.write(image, "png", new java.io.File(filePath));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 内部类：函数绘图信息
    public static class FunctionPlot {
        private final String expression;
        private final Color color;
        
        public FunctionPlot(String expression, Color color) {
            this.expression = expression;
            this.color = color;
        }
        
        public String getExpression() {
            return expression;
        }
        
        public Color getColor() {
            return color;
        }
    }
    
    // 内部类：图像传输
    private static class ImageTransferable implements Transferable {
        private final Image image;
        
        public ImageTransferable(Image image) {
            this.image = image;
        }
        
        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }
        
        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return flavor.equals(DataFlavor.imageFlavor);
        }
        
        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return image;
        }
    }
}