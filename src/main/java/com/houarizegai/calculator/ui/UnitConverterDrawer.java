package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.util.ColorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class UnitConverterDrawer extends JPanel {
    private static final int DRAWER_WIDTH = 320;
    private static final int ANIMATION_DURATION = 300; // milliseconds
    
    private boolean isExpanded;
    private JSplitPane splitPane;
    private JTextField searchField;
    private JPanel categoriesPanel;
    private List<UnitCategoryPanel> categoryPanels;
    
    private Theme currentTheme;

    public UnitConverterDrawer(JSplitPane splitPane, Theme initialTheme) {
        this.splitPane = splitPane;
        this.currentTheme = initialTheme;
        this.isExpanded = false;
        this.categoryPanels = new ArrayList<>();
        
        initComponents();
        applyTheme(initialTheme);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(DRAWER_WIDTH, getHeight()));
        
        // Search Panel
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        searchField = new JTextFieldPlaceholder();
        searchField.setPlaceholder("Search units...");
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filterUnits(searchField.getText());
            }
        });
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        add(searchPanel, BorderLayout.NORTH);
        
        // Categories Panel
        categoriesPanel = new JPanel();
        categoriesPanel.setLayout(new BoxLayout(categoriesPanel, BoxLayout.Y_AXIS));
        
        JScrollPane scrollPane = new JScrollPane(categoriesPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        add(scrollPane, BorderLayout.CENTER);
        
        // Initialize all unit categories
        initUnitCategories();
    }

    private void initUnitCategories() {
        // Length
        String[] lengthUnits = {"Meter", "Kilometer", "Centimeter", "Millimeter", "Inch", "Foot", "Yard", "Mile"};
        categoryPanels.add(new UnitCategoryPanel("Length", lengthUnits, currentTheme));
        
        // Area
        String[] areaUnits = {"Square Meter", "Square Kilometer", "Square Centimeter", "Square Inch", "Square Foot", "Acre", "Hectare"};
        categoryPanels.add(new UnitCategoryPanel("Area", areaUnits, currentTheme));
        
        // Volume
        String[] volumeUnits = {"Cubic Meter", "Liter", "Milliliter", "Cubic Inch", "Cubic Foot", "Gallon (US)", "Pint (US)"};
        categoryPanels.add(new UnitCategoryPanel("Volume", volumeUnits, currentTheme));
        
        // Weight
        String[] weightUnits = {"Kilogram", "Gram", "Milligram", "Pound", "Ounce", "Ton (Metric)", "Ton (US)"};
        categoryPanels.add(new UnitCategoryPanel("Weight", weightUnits, currentTheme));
        
        // Temperature
        String[] temperatureUnits = {"Celsius", "Fahrenheit", "Kelvin"};
        categoryPanels.add(new UnitCategoryPanel("Temperature", temperatureUnits, currentTheme));
        
        // Speed
        String[] speedUnits = {"Meter/Second", "Kilometer/Hour", "Mile/Hour", "Knot", "Foot/Second"};
        categoryPanels.add(new UnitCategoryPanel("Speed", speedUnits, currentTheme));
        
        // Pressure
        String[] pressureUnits = {"Pascal", "Bar", "Atmosphere", "Pound/Inch²", "Torr"};
        categoryPanels.add(new UnitCategoryPanel("Pressure", pressureUnits, currentTheme));
        
        // Energy
        String[] energyUnits = {"Joule", "Kilojoule", "Calorie", "Kilocalorie", "British Thermal Unit", "Electronvolt"};
        categoryPanels.add(new UnitCategoryPanel("Energy", energyUnits, currentTheme));
        
        // Power
        String[] powerUnits = {"Watt", "Kilowatt", "Horsepower", "BTU/Hour"};
        categoryPanels.add(new UnitCategoryPanel("Power", powerUnits, currentTheme));
        
        // Time
        String[] timeUnits = {"Second", "Minute", "Hour", "Day", "Week", "Month", "Year"};
        categoryPanels.add(new UnitCategoryPanel("Time", timeUnits, currentTheme));
        
        // Data Storage
        String[] dataUnits = {"Byte", "Kilobyte", "Megabyte", "Gigabyte", "Terabyte", "Petabyte"};
        categoryPanels.add(new UnitCategoryPanel("Data Storage", dataUnits, currentTheme));
        
        // Angle
        String[] angleUnits = {"Degree", "Radian", "Gradian", "Minute of Arc", "Second of Arc"};
        categoryPanels.add(new UnitCategoryPanel("Angle", angleUnits, currentTheme));
        
        // Add all category panels to the container
        for (UnitCategoryPanel panel : categoryPanels) {
            categoriesPanel.add(panel);
            categoriesPanel.add(Box.createVerticalStrut(5));
        }
        
        categoriesPanel.add(Box.createVerticalGlue());
    }

    private void filterUnits(String searchText) {
        for (UnitCategoryPanel panel : categoryPanels) {
            boolean matches = panel.getCategoryName().toLowerCase().contains(searchText.toLowerCase());
            if (!matches) {
                matches = panel.hasMatchingUnit(searchText.toLowerCase());
            }
            
            panel.setVisible(matches);
        }
        
        categoriesPanel.revalidate();
        categoriesPanel.repaint();
    }

    public void toggleDrawer() {
        if (isExpanded) {
            collapseDrawer();
        } else {
            expandDrawer();
        }
    }

    private void expandDrawer() {
        isExpanded = true;
        SwingWorker<Void, Integer> worker = new SwingWorker<Void, Integer>() {
            @Override
            protected Void doInBackground() throws Exception {
                int start = splitPane.getDividerLocation();
                int end = DRAWER_WIDTH;
                int steps = 20;
                int stepSize = (end - start) / steps;
                int delay = ANIMATION_DURATION / steps;
                
                for (int i = 0; i < steps; i++) {
                    publish(start + (i + 1) * stepSize);
                    Thread.sleep(delay);
                }
                publish(end);
                return null;
            }
            
            @Override
            protected void process(List<Integer> chunks) {
                for (int location : chunks) {
                    splitPane.setDividerLocation(location);
                }
            }
        };
        worker.execute();
    }

    private void collapseDrawer() {
        isExpanded = false;
        SwingWorker<Void, Integer> worker = new SwingWorker<Void, Integer>() {
            @Override
            protected Void doInBackground() throws Exception {
                int start = splitPane.getDividerLocation();
                int end = 0;
                int steps = 20;
                int stepSize = (start - end) / steps;
                int delay = ANIMATION_DURATION / steps;
                
                for (int i = 0; i < steps; i++) {
                    publish(start - (i + 1) * stepSize);
                    Thread.sleep(delay);
                }
                publish(end);
                return null;
            }
            
            @Override
            protected void process(List<Integer> chunks) {
                for (int location : chunks) {
                    splitPane.setDividerLocation(location);
                }
            }
        };
        worker.execute();
    }

    public void applyTheme(Theme theme) {
        this.currentTheme = theme;
        
        setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        
        // Update search field
        searchField.setBackground(ColorUtil.hex2Color(theme.getNumbersBackground()));
        searchField.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        
        // Update categories panel
        categoriesPanel.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        
        // Update all category panels
        for (UnitCategoryPanel panel : categoryPanels) {
            panel.applyTheme(theme);
        }
    }

    // Custom JTextField with placeholder support
    private static class JTextFieldPlaceholder extends JTextField {
        private String placeholder;

        public JTextFieldPlaceholder() {
            super();
        }

        public JTextFieldPlaceholder(String text) {
            super(text);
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
                
                Insets insets = getInsets();
                int x = insets.left;
                int y = (getHeight() - g.getFontMetrics().getHeight()) / 2 + g.getFontMetrics().getAscent();
                
                g2.drawString(placeholder, x, y);
                g2.dispose();
            }
        }
    }
}