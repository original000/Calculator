package com.houarizegai.calculator.ui;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import javax.swing.colorchooser.AbstractColorChooserPanel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class GraphPanel extends JPanel {
    private JFreeChart chart;
    private XYPlot plot;
    private XYSeriesCollection dataset;
    private ChartPanel chartPanel;
    private List<FunctionData> functions;
    private int maxFunctions = 5;
    
    // UI components
    private JTextField tfXMin, tfXMax, tfYMin, tfYMax;
    private JSlider sliderSamples;
    private JColorChooser colorChooser;
    private JButton btnAddFunction, btnClear, btnSaveImage;
    private JTextField tfFunctionInput;
    private JLabel lblStatus;
    
    // Plot settings
    private boolean antiAliasEnabled = true;
    private boolean darkBackground = false;
    private double xMin = -10.0, xMax = 10.0, yMin = -10.0, yMax = 10.0;
    private int samples = 2000;
    
    public GraphPanel() {
        functions = new ArrayList<>();
        initUI();
        initChart();
        initListeners();
    }
    
    private void initUI() {
        setLayout(new BorderLayout());
        
        // Create control panel
        JPanel controlPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // X axis range
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        controlPanel.add(new JLabel("X Min:"), gbc);
        tfXMin = new JTextField(String.valueOf(xMin), 10);
        gbc.gridx = 1; controlPanel.add(tfXMin, gbc);
        
        gbc.gridx = 2; controlPanel.add(new JLabel("X Max:"), gbc);
        tfXMax = new JTextField(String.valueOf(xMax), 10);
        gbc.gridx = 3; controlPanel.add(tfXMax, gbc);
        
        // Y axis range
        gbc.gridx = 0; gbc.gridy = 1;
        controlPanel.add(new JLabel("Y Min:"), gbc);
        tfYMin = new JTextField(String.valueOf(yMin), 10);
        gbc.gridx = 1; controlPanel.add(tfYMin, gbc);
        
        gbc.gridx = 2; controlPanel.add(new JLabel("Y Max:"), gbc);
        tfYMax = new JTextField(String.valueOf(yMax), 10);
        gbc.gridx = 3; controlPanel.add(tfYMax, gbc);
        
        // Samples slider
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        controlPanel.add(new JLabel("Samples: "), gbc);
        sliderSamples = new JSlider(500, 5000, samples);
        sliderSamples.setMajorTickSpacing(1000);
        sliderSamples.setMinorTickSpacing(200);
        sliderSamples.setPaintTicks(true);
        sliderSamples.setPaintLabels(true);
        gbc.gridx = 2; gbc.gridwidth = 2; controlPanel.add(sliderSamples, gbc);
        
        // Function input
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        controlPanel.add(new JLabel("Function:"), gbc);
        tfFunctionInput = new JTextField("sin(x)", 20);
        gbc.gridx = 2; gbc.gridwidth = 2; controlPanel.add(tfFunctionInput, gbc);
        
        // Color chooser
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        controlPanel.add(new JLabel("Color:"), gbc);
        colorChooser = new JColorChooser(Color.BLUE);
        // Remove unnecessary panels from color chooser
        AbstractColorChooserPanel[] panels = colorChooser.getChooserPanels();
        for (AbstractColorChooserPanel panel : panels) {
            if (!panel.getDisplayName().equals("Swatches")) {
                colorChooser.removeChooserPanel(panel);
            }
        }
        gbc.gridx = 2; gbc.gridwidth = 2; controlPanel.add(colorChooser, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 1;
        btnAddFunction = new JButton("Add Function");
        controlPanel.add(btnAddFunction, gbc);
        
        btnClear = new JButton("Clear");
        gbc.gridx = 1; controlPanel.add(btnClear, gbc);
        
        btnSaveImage = new JButton("Save Image");
        gbc.gridx = 2; controlPanel.add(btnSaveImage, gbc);
        
        // Status label
        lblStatus = new JLabel("Ready");
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 4; controlPanel.add(lblStatus, gbc);
        
        add(controlPanel, BorderLayout.NORTH);
    }
    
    private void initChart() {
        dataset = new XYSeriesCollection();
        
        chart = ChartFactory.createXYLineChart(
                "Function Graph",
                "X",
                "Y",
                dataset,
                PlotOrientation.VERTICAL,
                true, // include legend
                true, // tooltips
                false // urls
        );
        
        plot = chart.getXYPlot();
        plot.setDomainGridlinesVisible(true);
        plot.setRangeGridlinesVisible(true);
        
        // Enable anti-aliasing
        chart.setAntiAlias(antiAliasEnabled);
        
        // Set background
        updateBackground();
        
        chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);
        chartPanel.setDomainZoomable(true);
        chartPanel.setRangeZoomable(true);
        
        // Add mouse listener for coordinate display
        chartPanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Point2D p = chartPanel.translateScreenToJava2D(e.getPoint());
                double x = plot.getDomainAxis().java2DToValue(p.getX(), chartPanel.getScreenDataArea(), plot.getDomainAxisEdge());
                double y = plot.getRangeAxis().java2DToValue(p.getY(), chartPanel.getScreenDataArea(), plot.getRangeAxisEdge());
                lblStatus.setText(String.format("X: %.4f, Y: %.4f", x, y));
            }
        });
        
        // Add right-click menu
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem mnuCopyImage = new JMenuItem("Copy Image to Clipboard");
        mnuCopyImage.addActionListener(e -> copyImageToClipboard());
        
        JMenuItem mnuToggleAntiAlias = new JMenuItem("Toggle Anti-Aliasing");
        mnuToggleAntiAlias.addActionListener(e -> toggleAntiAlias());
        
        JMenuItem mnuToggleBackground = new JMenuItem("Toggle Dark Background");
        mnuToggleBackground.addActionListener(e -> toggleBackground());
        
        popupMenu.add(mnuCopyImage);
        popupMenu.add(mnuToggleAntiAlias);
        popupMenu.add(mnuToggleBackground);
        
        chartPanel.setComponentPopupMenu(popupMenu);
        
        add(chartPanel, BorderLayout.CENTER);
    }
    
    private void initListeners() {
        btnAddFunction.addActionListener(e -> addFunction());
        btnClear.addActionListener(e -> clearChart());
        btnSaveImage.addActionListener(e -> saveImage());
        
        sliderSamples.addChangeListener(e -> {
            samples = sliderSamples.getValue();
            updateAllFunctions();
        });
        
        // Update axis range when text fields change
        ActionListener rangeListener = e -> updateAxisRange();
        tfXMin.addActionListener(rangeListener);
        tfXMax.addActionListener(rangeListener);
        tfYMin.addActionListener(rangeListener);
        tfYMax.addActionListener(rangeListener);
    }
    
    private void addFunction() {
        if (functions.size() >= maxFunctions) {
            JOptionPane.showMessageDialog(this, "Maximum 5 functions allowed!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String expression = tfFunctionInput.getText().trim();
        if (expression.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a function expression!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Color color = colorChooser.getColor();
        
        try {
            FunctionData funcData = new FunctionData(expression, color);
            functions.add(funcData);
            
            XYSeries series = new XYSeries(expression);
            calculateFunction(series, expression);
            dataset.addSeries(series);
            
            // Update renderer
            XYLineAndShapeRenderer renderer = (XYLineAndShapeRenderer) plot.getRenderer();
            renderer.setSeriesPaint(dataset.getSeriesCount() - 1, color);
            renderer.setSeriesShapesVisible(dataset.getSeriesCount() - 1, false);
            
            lblStatus.setText("Function added: " + expression);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid function expression!", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void calculateFunction(XYSeries series, String expression) {
        series.clear();
        double step = (xMax - xMin) / samples;
        
        for (int i = 0; i <= samples; i++) {
            double x = xMin + i * step;
            try {
                double y = evaluateExpression(expression, x);
                if (!Double.isNaN(y) && !Double.isInfinite(y)) {
                    series.add(x, y);
                }
            } catch (Exception e) {
                // Skip points where function is undefined
            }
        }
    }
    
    private double evaluateExpression(String expression, double x) {
        // Simple expression evaluator for mathematical functions
        // Replace x with actual value
        String expr = expression.replaceAll("(?i)x", String.valueOf(x));
        
        // Replace common functions with Java Math equivalents
        expr = expr.replaceAll("(?i)sin\\(", "Math.sin(");
        expr = expr.replaceAll("(?i)cos\\(", "Math.cos(");
        expr = expr.replaceAll("(?i)tan\\(", "Math.tan(");
        expr = expr.replaceAll("(?i)sqrt\\(", "Math.sqrt(");
        expr = expr.replaceAll("(?i)log\\(", "Math.log(");
        expr = expr.replaceAll("(?i)log10\\(", "Math.log10(");
        expr = expr.replaceAll("(?i)exp\\(", "Math.exp(");
        expr = expr.replaceAll("(?i)pow\\(", "Math.pow(");
        
        // Use ScriptEngine to evaluate the expression
        javax.script.ScriptEngineManager manager = new javax.script.ScriptEngineManager();
        javax.script.ScriptEngine engine = manager.getEngineByName("JavaScript");
        try {
            return (double) engine.eval(expr);
        } catch (javax.script.ScriptException e) {
            throw new RuntimeException("Invalid expression: " + expression, e);
        }
    }
    
    private void updateAllFunctions() {
        dataset.removeAllSeries();
        
        for (FunctionData funcData : functions) {
            XYSeries series = new XYSeries(funcData.expression);
            calculateFunction(series, funcData.expression);
            dataset.addSeries(series);
            
            XYLineAndShapeRenderer renderer = (XYLineAndShapeRenderer) plot.getRenderer();
            renderer.setSeriesPaint(dataset.getSeriesCount() - 1, funcData.color);
            renderer.setSeriesShapesVisible(dataset.getSeriesCount() - 1, false);
        }
    }
    
    private void updateAxisRange() {
        try {
            double newXMin = Double.parseDouble(tfXMin.getText());
            double newXMax = Double.parseDouble(tfXMax.getText());
            double newYMin = Double.parseDouble(tfYMin.getText());
            double newYMax = Double.parseDouble(tfYMax.getText());
            
            if (newXMin >= newXMax || newYMin >= newYMax) {
                JOptionPane.showMessageDialog(this, "Invalid range! Min must be less than Max.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            xMin = newXMin;
            xMax = newXMax;
            yMin = newYMin;
            yMax = newYMax;
            
            NumberAxis domainAxis = (NumberAxis) plot.getDomainAxis();
            domainAxis.setRange(xMin, xMax);
            
            NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
            rangeAxis.setRange(yMin, yMax);
            
            updateAllFunctions();
            lblStatus.setText("Axis range updated");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearChart() {
        functions.clear();
        dataset.removeAllSeries();
        lblStatus.setText("Chart cleared");
    }
    
    private void saveImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Graph Image");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG Images", "png"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".png")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".png");
            }
            
            try {
                BufferedImage image = chart.createBufferedImage(800, 600);
                ImageIO.write(image, "png", fileToSave);
                lblStatus.setText("Image saved to: " + fileToSave.getAbsolutePath());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving image!", "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    private void copyImageToClipboard() {
        BufferedImage image = chart.createBufferedImage(800, 600);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                new ImageTransferable(image), null);
        lblStatus.setText("Image copied to clipboard");
    }
    
    private void toggleAntiAlias() {
        antiAliasEnabled = !antiAliasEnabled;
        chart.setAntiAlias(antiAliasEnabled);
        chartPanel.repaint();
        lblStatus.setText("Anti-aliasing " + (antiAliasEnabled ? "enabled" : "disabled"));
    }
    
    private void toggleBackground() {
        darkBackground = !darkBackground;
        updateBackground();
        chartPanel.repaint();
        lblStatus.setText("Dark background " + (darkBackground ? "enabled" : "disabled"));
    }
    
    private void updateBackground() {
        if (darkBackground) {
            chart.setBackgroundPaint(Color.DARK_GRAY);
            plot.setBackgroundPaint(Color.BLACK);
            plot.setDomainGridlinePaint(Color.GRAY);
            plot.setRangeGridlinePaint(Color.GRAY);
            NumberAxis domainAxis = (NumberAxis) plot.getDomainAxis();
            NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
            domainAxis.setTickLabelPaint(Color.WHITE);
            domainAxis.setLabelPaint(Color.WHITE);
            rangeAxis.setTickLabelPaint(Color.WHITE);
            rangeAxis.setLabelPaint(Color.WHITE);
        } else {
            chart.setBackgroundPaint(Color.WHITE);
            plot.setBackgroundPaint(Color.LIGHT_GRAY);
            plot.setDomainGridlinePaint(Color.WHITE);
            plot.setRangeGridlinePaint(Color.WHITE);
            NumberAxis domainAxis = (NumberAxis) plot.getDomainAxis();
            NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
            domainAxis.setTickLabelPaint(Color.BLACK);
            domainAxis.setLabelPaint(Color.BLACK);
            rangeAxis.setTickLabelPaint(Color.BLACK);
            rangeAxis.setLabelPaint(Color.BLACK);
        }
    }
    
    private static class FunctionData {
        String expression;
        Color color;
        
        FunctionData(String expression, Color color) {
            this.expression = expression;
            this.color = color;
        }
    }
    
    private static class ImageTransferable implements Transferable {
        private final BufferedImage image;
        
        ImageTransferable(BufferedImage image) {
            this.image = image;
        }
        
        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }
        
        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }
        
        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
            if (!isDataFlavorSupported(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return image;
        }
    }
}