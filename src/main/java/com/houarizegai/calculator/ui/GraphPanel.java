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
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.imageio.ImageIO;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;

public class GraphPanel extends JPanel {
    private static final int MAX_FUNCTIONS = 5;
    private static final Color[] DEFAULT_COLORS = {
            Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE, new Color(128, 0, 128) // Purple
    };

    private JFreeChart chart;
    private ChartPanel chartPanel;
    private XYSeriesCollection dataset;
    private List<Function<Double, Double>> functions;
    private List<String> expressions;
    private List<Color> colors;

    // Control components
    private JTextField txtXRangeStart;
    private JTextField txtXRangeEnd;
    private JTextField txtYRangeStart;
    private JTextField txtYRangeEnd;
    private JSlider sliderSamples;
    private JButton btnAddFunction;
    private JButton btnClear;
    private JButton btnSaveImage;
    private JColorChooser colorChooser;

    // State variables
    private double xRangeStart = -10.0;
    private double xRangeEnd = 10.0;
    private double yRangeStart = -10.0;
    private double yRangeEnd = 10.0;
    private int samples = 2000;
    private boolean antiAliasing = true;
    private boolean darkBackground = false;

    public GraphPanel() {
        functions = new ArrayList<>();
        expressions = new ArrayList<>();
        colors = new ArrayList<>();
        dataset = new XYSeriesCollection();

        setLayout(new BorderLayout());
        initChart();
        initControls();
        initRightClickMenu();
    }

    private void initChart() {
        // Create chart
        chart = ChartFactory.createXYLineChart(
                "Function Graph",
                "X",
                "Y",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        // Configure plot
        XYPlot plot = chart.getXYPlot();
        plot.setDomainGridlinesVisible(true);
        plot.setRangeGridlinesVisible(true);
        plot.setBackgroundPaint(Color.WHITE);

        // Configure axes
        NumberAxis domainAxis = (NumberAxis) plot.getDomainAxis();
        domainAxis.setRange(xRangeStart, xRangeEnd);
        domainAxis.setAutoRange(false);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setRange(yRangeStart, yRangeEnd);
        rangeAxis.setAutoRange(false);

        // Configure renderer
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesShapesVisible(0, false);
        plot.setRenderer(renderer);

        // Create chart panel
        chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);
        chartPanel.setPreferredSize(new Dimension(600, 400));

        add(chartPanel, BorderLayout.CENTER);
    }

    private void initControls() {
        JPanel controlPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Range controls
        JPanel rangePanel = new JPanel(new GridLayout(2, 3, 5, 5));
        rangePanel.add(new JLabel("X Range:"));
        txtXRangeStart = new JTextField(String.valueOf(xRangeStart));
        txtXRangeEnd = new JTextField(String.valueOf(xRangeEnd));
        rangePanel.add(txtXRangeStart);
        rangePanel.add(txtXRangeEnd);

        rangePanel.add(new JLabel("Y Range:"));
        txtYRangeStart = new JTextField(String.valueOf(yRangeStart));
        txtYRangeEnd = new JTextField(String.valueOf(yRangeEnd));
        rangePanel.add(txtYRangeStart);
        rangePanel.add(txtYRangeEnd);

        // Sample controls
        JPanel samplePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        samplePanel.add(new JLabel("Samples:"));
        sliderSamples = new JSlider(500, 5000, samples);
        sliderSamples.setMajorTickSpacing(500);
        sliderSamples.setMinorTickSpacing(100);
        sliderSamples.setPaintTicks(true);
        sliderSamples.setPaintLabels(true);
        samplePanel.add(sliderSamples);

        // Button controls
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAddFunction = new JButton("Add Function");
        btnClear = new JButton("Clear");
        btnSaveImage = new JButton("Save Image");
        buttonPanel.add(btnAddFunction);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnSaveImage);

        controlPanel.add(rangePanel);
        controlPanel.add(samplePanel);
        controlPanel.add(buttonPanel);

        add(controlPanel, BorderLayout.SOUTH);

        // Add listeners
        addListeners();
    }

    private void addListeners() {
        // Add function button
        btnAddFunction.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (functions.size() >= MAX_FUNCTIONS) {
                    JOptionPane.showMessageDialog(GraphPanel.this,
                            "Maximum number of functions reached (" + MAX_FUNCTIONS + ")",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String expression = JOptionPane.showInputDialog(GraphPanel.this,
                        "Enter function expression (e.g., sin(x)+2*cos(3x)):",
                        "Add Function", JOptionPane.PLAIN_MESSAGE);

                if (expression == null || expression.trim().isEmpty()) {
                    return;
                }

                try {
                    Function<Double, Double> function = parseExpression(expression);
                    Color color = DEFAULT_COLORS[functions.size() % DEFAULT_COLORS.length];
                    addFunction(function, expression, color);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GraphPanel.this,
                            "Invalid function expression: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Clear button
        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clear();
            }
        });

        // Save image button
        btnSaveImage.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveImage();
            }
        });

        // Slider listener
        sliderSamples.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                samples = sliderSamples.getValue();
                redrawAllFunctions();
            }
        });
    }

    private void initRightClickMenu() {
        JPopupMenu popupMenu = new JPopupMenu();

        // Copy image to clipboard
        JMenuItem copyItem = new JMenuItem("Copy Image to Clipboard");
        copyItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                copyImageToClipboard();
            }
        });
        popupMenu.add(copyItem);

        // Toggle anti-aliasing
        JCheckBoxMenuItem antiAliasingItem = new JCheckBoxMenuItem("Anti-aliasing", antiAliasing);
        antiAliasingItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                antiAliasing = antiAliasingItem.isSelected();
                chart.setAntiAlias(antiAliasing);
                chartPanel.repaint();
            }
        });
        popupMenu.add(antiAliasingItem);

        // Toggle dark background
        JCheckBoxMenuItem darkBackgroundItem = new JCheckBoxMenuItem("Dark Background", darkBackground);
        darkBackgroundItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                darkBackground = darkBackgroundItem.isSelected();
                toggleDarkBackground();
            }
        });
        popupMenu.add(darkBackgroundItem);

        // Add popup menu to chart panel
        chartPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showPopup(e);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showPopup(e);
                }
            }

            private void showPopup(MouseEvent e) {
                popupMenu.show(e.getComponent(), e.getX(), e.getY());
            }
        });
    }

    private Function<Double, Double> parseExpression(String expression) throws Exception {
        // Simple expression parser - handles basic arithmetic and trigonometric functions
        final String processedExpression = expression.trim().toLowerCase().replaceAll("\\s+", "");

        return x -> {
            try {
                // Replace x with actual value
                String expr = processedExpression.replaceAll("x", String.valueOf(x));

                // Evaluate using JavaScript engine for simplicity
                javax.script.ScriptEngineManager manager = new javax.script.ScriptEngineManager();
                javax.script.ScriptEngine engine = manager.getEngineByName("JavaScript");
                Object result = engine.eval(expr);

                if (result instanceof Number) {
                    return ((Number) result).doubleValue();
                } else {
                    throw new IllegalArgumentException("Expression did not evaluate to a number");
                }
            } catch (Exception e) {
                throw new RuntimeException("Error evaluating expression: " + e.getMessage());
            }
        };
    }

    private void addFunction(Function<Double, Double> function, String expression, Color color) {
        functions.add(function);
        expressions.add(expression);
        colors.add(color);

        // Create new series and add to dataset
        XYSeries series = new XYSeries(expression);
        for (int i = 0; i < samples; i++) {
            double x = xRangeStart + (xRangeEnd - xRangeStart) * i / (samples - 1);
            double y = function.apply(x);
            series.add(x, y);
        }
        dataset.addSeries(series);

        // Update renderer with new color
        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = (XYLineAndShapeRenderer) plot.getRenderer();
        int seriesIndex = dataset.getSeriesCount() - 1;
        renderer.setSeriesPaint(seriesIndex, color);
        renderer.setSeriesShapesVisible(seriesIndex, false);

        chartPanel.repaint();
    }

    private void redrawAllFunctions() {
        dataset.removeAllSeries();

        for (int i = 0; i < functions.size(); i++) {
            Function<Double, Double> function = functions.get(i);
            String expression = expressions.get(i);
            XYSeries series = new XYSeries(expression);

            for (int j = 0; j < samples; j++) {
                double x = xRangeStart + (xRangeEnd - xRangeStart) * j / (samples - 1);
                double y = function.apply(x);
                series.add(x, y);
            }
            dataset.addSeries(series);
        }

        chartPanel.repaint();
    }

    private void clear() {
        functions.clear();
        expressions.clear();
        colors.clear();
        dataset.removeAllSeries();
        chartPanel.repaint();
    }

    private void saveImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Image");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG Files", "png"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getAbsolutePath() + ".png");
            }

            try {
                BufferedImage image = chart.createBufferedImage(800, 600);
                ImageIO.write(image, "png", file);
                JOptionPane.showMessageDialog(this, "Image saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving image: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void copyImageToClipboard() {
        try {
            BufferedImage image = chart.createBufferedImage(800, 600);
            java.awt.datatransfer.Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(new ImageTransferable(image), null);
            JOptionPane.showMessageDialog(this, "Image copied to clipboard!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error copying image: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Custom ImageTransferable class since ImageTransferable is not available in all Java versions
    private static class ImageTransferable implements Transferable {
        private final BufferedImage image;

        public ImageTransferable(BufferedImage image) {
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

    private void toggleDarkBackground() {
        XYPlot plot = chart.getXYPlot();
        if (darkBackground) {
            plot.setBackgroundPaint(Color.DARK_GRAY);
            plot.setDomainGridlinePaint(Color.GRAY);
            plot.setRangeGridlinePaint(Color.GRAY);
            chart.getTitle().setPaint(Color.WHITE);
            chart.getLegend().setItemPaint(Color.WHITE);
            NumberAxis domainAxis = (NumberAxis) plot.getDomainAxis();
            domainAxis.setLabelPaint(Color.WHITE);
            domainAxis.setTickLabelPaint(Color.WHITE);
            NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
            rangeAxis.setLabelPaint(Color.WHITE);
            rangeAxis.setTickLabelPaint(Color.WHITE);
        } else {
            plot.setBackgroundPaint(Color.WHITE);
            plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
            plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
            chart.getTitle().setPaint(Color.BLACK);
            chart.getLegend().setItemPaint(Color.BLACK);
            NumberAxis domainAxis = (NumberAxis) plot.getDomainAxis();
            domainAxis.setLabelPaint(Color.BLACK);
            domainAxis.setTickLabelPaint(Color.BLACK);
            NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
            rangeAxis.setLabelPaint(Color.BLACK);
            rangeAxis.setTickLabelPaint(Color.BLACK);
        }
        chartPanel.repaint();
    }
}