package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.theme.ThemeLoader;
import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public class CalculatorUI {

    private static final String FONT_NAME = "Comic Sans MS";
    private static final String DOUBLE_OR_NUMBER_REGEX = "([-]?\\d+[.]\\d*)|(\\d+)|(-\\d+)";
    private static final String APPLICATION_TITLE = "Calculator";
    private static final int WINDOW_WIDTH = 1000;
    private static final int WINDOW_HEIGHT = 700;
    private static final int BUTTON_WIDTH = 80;
    private static final int BUTTON_HEIGHT = 70;
    private static final int MARGIN_X = 20;
    private static final int MARGIN_Y = 60;

    private final JFrame window;
    private JComboBox<String> comboCalculatorType;
    private JComboBox<String> comboTheme;
    private JTextField inputScreen;
    private JButton btnC;
    private JButton btnBack;
    private JButton btnMod;
    private JButton btnDiv;
    private JButton btnMul;
    private JButton btnSub;
    private JButton btnAdd;
    private JButton btn0;
    private JButton btn1;
    private JButton btn2;
    private JButton btn3;
    private JButton btn4;
    private JButton btn5;
    private JButton btn6;
    private JButton btn7;
    private JButton btn8;
    private JButton btn9;
    private JButton btnPoint;
    private JButton btnEqual;
    private JButton btnRoot;
    private JButton btnPower;
    private JButton btnLog;

    // Statistics tab components
    private JTextArea numbersTextArea;
    private JButton btnCalculateStats;
    private JButton btnDrawHistogram;
    private JButton btnImportCSV;
    private JButton btnExportResults;
    private JTextArea resultsTextArea;
    private HistogramPanel histogramPanel;

    private List<Double> numbersList = new ArrayList<>();
    private Map<String, Double> statsResults = new HashMap<>();

    private char selectedOperator = ' ';
    private boolean go = true; // For calculate with Opt != (=)
    private boolean addToDisplay = true; // Connect numbers in display
    private double typedValue = 0;

    private final Map<String, Theme> themesMap;

    public CalculatorUI() {
        themesMap = ThemeLoader.loadThemes();

        window = new JFrame(APPLICATION_TITLE);
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setLocationRelativeTo(null);

        // Create tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        // Create calculator tab
        JPanel calculatorPanel = createCalculatorPanel();
        tabbedPane.addTab("Calculator", calculatorPanel);

        // Create statistics tab
        JPanel statisticsPanel = createStatisticsPanel();
        tabbedPane.addTab("Statistics", statisticsPanel);

        initCalculatorTypeSelector();
        initThemeSelector();

        window.add(tabbedPane);
        window.setLayout(null);
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);
    }



    private JPanel createCalculatorPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);

        int[] columns = {MARGIN_X, MARGIN_X + 90, MARGIN_X + 90 * 2, MARGIN_X + 90 * 3, MARGIN_X + 90 * 4};
        int[] rows = {MARGIN_Y, MARGIN_Y + 100, MARGIN_Y + 100 + 80, MARGIN_Y + 100 + 80 * 2, MARGIN_Y + 100 + 80 * 3, MARGIN_Y + 100 + 80 * 4};

        initInputScreen(columns, rows);
        initButtons(columns, rows);

        panel.add(inputScreen);
        panel.add(btnC);
        panel.add(btnBack);
        panel.add(btnMod);
        panel.add(btnDiv);
        panel.add(btnMul);
        panel.add(btnSub);
        panel.add(btnAdd);
        panel.add(btn0);
        panel.add(btn1);
        panel.add(btn2);
        panel.add(btn3);
        panel.add(btn4);
        panel.add(btn5);
        panel.add(btn6);
        panel.add(btn7);
        panel.add(btn8);
        panel.add(btn9);
        panel.add(btnPoint);
        panel.add(btnEqual);
        panel.add(btnRoot);
        panel.add(btnPower);
        panel.add(btnLog);

        return panel;
    }

    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);

        // Numbers input area
        JLabel lblNumbers = new JLabel("Enter numbers (comma or newline separated):");
        lblNumbers.setBounds(20, 20, 400, 25);
        lblNumbers.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
        panel.add(lblNumbers);

        numbersTextArea = new JTextArea();
        numbersTextArea.setBounds(20, 50, 450, 200);
        numbersTextArea.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        numbersTextArea.setLineWrap(true);
        numbersTextArea.setWrapStyleWord(true);
        JScrollPane numbersScrollPane = new JScrollPane(numbersTextArea);
        numbersScrollPane.setBounds(20, 50, 450, 200);
        panel.add(numbersScrollPane);

        // Buttons area
        btnCalculateStats = new JButton("Calculate Stats");
        btnCalculateStats.setBounds(20, 270, 150, 40);
        btnCalculateStats.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnCalculateStats.addActionListener(e -> calculateStatistics());
        panel.add(btnCalculateStats);

        btnDrawHistogram = new JButton("Draw Histogram");
        btnDrawHistogram.setBounds(180, 270, 150, 40);
        btnDrawHistogram.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnDrawHistogram.addActionListener(e -> drawHistogram());
        panel.add(btnDrawHistogram);

        btnImportCSV = new JButton("Import CSV");
        btnImportCSV.setBounds(340, 270, 130, 40);
        btnImportCSV.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnImportCSV.addActionListener(e -> importCSV());
        panel.add(btnImportCSV);

        btnExportResults = new JButton("Export Results");
        btnExportResults.setBounds(20, 320, 150, 40);
        btnExportResults.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        btnExportResults.addActionListener(e -> exportResults());
        panel.add(btnExportResults);

        // Results area
        JLabel lblResults = new JLabel("Statistics Results:");
        lblResults.setBounds(20, 370, 200, 25);
        lblResults.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
        panel.add(lblResults);

        resultsTextArea = new JTextArea();
        resultsTextArea.setBounds(20, 400, 450, 200);
        resultsTextArea.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        resultsTextArea.setEditable(false);
        resultsTextArea.setLineWrap(true);
        resultsTextArea.setWrapStyleWord(true);
        JScrollPane resultsScrollPane = new JScrollPane(resultsTextArea);
        resultsScrollPane.setBounds(20, 400, 450, 200);
        panel.add(resultsScrollPane);

        // Histogram panel
        histogramPanel = new HistogramPanel();
        histogramPanel.setBounds(500, 50, 450, 550);
        panel.add(histogramPanel);

        return panel;
    }

    // Statistics methods
    private void parseNumbers() {
        numbersList.clear();
        String input = numbersTextArea.getText();
        String[] parts = input.split("[,\\n]+");
        for (String part : parts) {
            part = part.trim();
            if (!part.isEmpty()) {
                try {
                    double number = Double.parseDouble(part);
                    numbersList.add(number);
                } catch (NumberFormatException e) {
                    // Ignore invalid numbers
                }
            }
        }
    }

    private void calculateStatistics() {
        parseNumbers();
        if (numbersList.isEmpty()) {
            JOptionPane.showMessageDialog(window, "Please enter some valid numbers first.");
            return;
        }

        // Calculate statistics
        int n = numbersList.size();
        double sum = 0;
        double sumOfSquares = 0;
        double min = numbersList.get(0);
        double max = numbersList.get(0);

        for (double num : numbersList) {
            sum += num;
            sumOfSquares += num * num;
            if (num < min) min = num;
            if (num > max) max = num;
        }

        double mean = sum / n;
        double variance = (sumOfSquares / n) - (mean * mean);
        double stdDev = Math.sqrt(variance);
        double range = max - min;

        // Calculate median
        Collections.sort(numbersList);
        double median;
        if (n % 2 == 0) {
            median = (numbersList.get(n/2 - 1) + numbersList.get(n/2)) / 2;
        } else {
            median = numbersList.get(n/2);
        }

        // Calculate mode
        Map<Double, Integer> frequencyMap = new HashMap<>();
        for (double num : numbersList) {
            frequencyMap.put(num, frequencyMap.getOrDefault(num, 0) + 1);
        }

        double mode = 0;
        int maxFrequency = 0;
        for (Map.Entry<Double, Integer> entry : frequencyMap.entrySet()) {
            if (entry.getValue() > maxFrequency) {
                maxFrequency = entry.getValue();
                mode = entry.getKey();
            }
        }

        // Calculate quartiles and IQR
        double q1, q3, iqr;
        if (n % 2 == 0) {
            List<Double> lowerHalf = numbersList.subList(0, n/2);
            List<Double> upperHalf = numbersList.subList(n/2, n);
            q1 = calculateMedian(lowerHalf);
            q3 = calculateMedian(upperHalf);
        } else {
            List<Double> lowerHalf = numbersList.subList(0, n/2);
            List<Double> upperHalf = numbersList.subList(n/2 + 1, n);
            q1 = calculateMedian(lowerHalf);
            q3 = calculateMedian(upperHalf);
        }
        iqr = q3 - q1;

        // Store results
        statsResults.put("Sample Size", (double) n);
        statsResults.put("Mean", mean);
        statsResults.put("Median", median);
        statsResults.put("Mode", mode);
        statsResults.put("Standard Deviation", stdDev);
        statsResults.put("Variance", variance);
        statsResults.put("Range", range);
        statsResults.put("Q1", q1);
        statsResults.put("Q3", q3);
        statsResults.put("IQR", iqr);
        statsResults.put("Min", min);
        statsResults.put("Max", max);
        statsResults.put("Sum", sum);

        // Display results
        displayResults();
    }

    private double calculateMedian(List<Double> list) {
        int n = list.size();
        Collections.sort(list);
        if (n % 2 == 0) {
            return (list.get(n/2 - 1) + list.get(n/2)) / 2;
        } else {
            return list.get(n/2);
        }
    }

    private void displayResults() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Sample Size: %.0f\n", statsResults.get("Sample Size")));
        sb.append(String.format("Mean: %.4f\n", statsResults.get("Mean")));
        sb.append(String.format("Median: %.4f\n", statsResults.get("Median")));
        sb.append(String.format("Mode: %.4f\n", statsResults.get("Mode")));
        sb.append(String.format("Standard Deviation: %.4f\n", statsResults.get("Standard Deviation")));
        sb.append(String.format("Variance: %.4f\n", statsResults.get("Variance")));
        sb.append(String.format("Range: %.4f\n", statsResults.get("Range")));
        sb.append(String.format("Q1: %.4f\n", statsResults.get("Q1")));
        sb.append(String.format("Q3: %.4f\n", statsResults.get("Q3")));
        sb.append(String.format("IQR: %.4f\n", statsResults.get("IQR")));
        sb.append(String.format("Min: %.4f\n", statsResults.get("Min")));
        sb.append(String.format("Max: %.4f\n", statsResults.get("Max")));
        sb.append(String.format("Sum: %.4f\n", statsResults.get("Sum")));

        resultsTextArea.setText(sb.toString());
    }

    private void drawHistogram() {
        if (numbersList.isEmpty()) {
            JOptionPane.showMessageDialog(window, "Please calculate statistics first.");
            return;
        }

        histogramPanel.setNumbers(numbersList);
        histogramPanel.repaint();
    }

    private void importCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Import CSV File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));

        int userSelection = fileChooser.showOpenDialog(window);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToImport = fileChooser.getSelectedFile();
            try {
                BufferedReader reader = new BufferedReader(new FileReader(fileToImport));
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);

                StringBuilder sb = new StringBuilder();
                for (CSVRecord csvRecord : csvParser) {
                    // Read first column only
                    if (csvRecord.size() > 0) {
                        sb.append(csvRecord.get(0)).append("\n");
                    }
                }

                numbersTextArea.setText(sb.toString());
                csvParser.close();
                reader.close();

                JOptionPane.showMessageDialog(window, "CSV file imported successfully.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(window, "Error importing CSV file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportResults() {
        if (statsResults.isEmpty()) {
            JOptionPane.showMessageDialog(window, "Please calculate statistics first.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Results");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));

        int userSelection = fileChooser.showSaveDialog(window);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getAbsolutePath().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".txt");
            }

            try {
                BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave));
                writer.write(resultsTextArea.getText());
                writer.close();

                JOptionPane.showMessageDialog(window, "Results exported successfully.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(window, "Error exporting results: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Histogram panel class
    private class HistogramPanel extends JPanel {
        private List<Double> numbers = new ArrayList<>();
        private List<Interval> intervals = new ArrayList<>();
        private Interval hoveredInterval = null;

        public void setNumbers(List<Double> numbers) {
            this.numbers = numbers;
            calculateIntervals();
        }

        private void calculateIntervals() {
            intervals.clear();
            if (numbers.isEmpty()) return;

            // Calculate number of intervals using Sturges' formula
            int n = numbers.size();
            int k = (int) Math.ceil(1 + 3.322 * Math.log10(n));

            // Calculate min and max
            double min = Collections.min(numbers);
            double max = Collections.max(numbers);

            // Calculate interval width
            double width = (max - min) / k;

            // Create intervals
            for (int i = 0; i < k; i++) {
                double start = min + i * width;
                double end = start + width;
                Interval interval = new Interval(start, end);
                intervals.add(interval);
            }

            // Count frequencies
            for (double num : numbers) {
                for (Interval interval : intervals) {
                    if (num >= interval.start && num < interval.end) {
                        interval.frequency++;
                        break;
                    }
                }
                // Check if num is exactly max (last interval includes max)
                if (num == max) {
                    intervals.get(intervals.size() - 1).frequency++;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            // Set anti-aliasing
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (intervals.isEmpty()) {
                g2d.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
                g2d.drawString("No data to display", getWidth()/2 - 80, getHeight()/2);
                return;
            }

            // Calculate dimensions
            int padding = 50;
            int graphWidth = getWidth() - 2 * padding;
            int graphHeight = getHeight() - 2 * padding;

            // Find max frequency
            int maxFrequency = 0;
            for (Interval interval : intervals) {
                if (interval.frequency > maxFrequency) {
                    maxFrequency = interval.frequency;
                }
            }

            // Draw axes
            g2d.drawLine(padding, padding, padding, getHeight() - padding);
            g2d.drawLine(padding, getHeight() - padding, getWidth() - padding, getHeight() - padding);

            // Draw bars
            int barWidth = graphWidth / intervals.size();
            for (int i = 0; i < intervals.size(); i++) {
                Interval interval = intervals.get(i);
                double barHeight = (double) interval.frequency / maxFrequency * graphHeight;

                int x = padding + i * barWidth;
                int y = getHeight() - padding - (int) barHeight;

                // Set color based on hover
                if (interval == hoveredInterval) {
                    g2d.setColor(new Color(100, 150, 255));
                } else {
                    g2d.setColor(new Color(50, 100, 200));
                }

                g2d.fillRect(x, y, barWidth - 2, (int) barHeight);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(x, y, barWidth - 2, (int) barHeight);

                // Draw interval labels
                g2d.setFont(new Font(FONT_NAME, Font.PLAIN, 10));
                String label = String.format("%.2f-%.2f", interval.start, interval.end);
                int labelX = x + (barWidth - 2) / 2 - g2d.getFontMetrics().stringWidth(label) / 2;
                int labelY = getHeight() - padding + 15;
                g2d.drawString(label, labelX, labelY);
            }

            // Draw frequency labels on y-axis
            g2d.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
            for (int i = 0; i <= 5; i++) {
                int frequency = (int) (maxFrequency * i / 5.0);
                String label = String.valueOf(frequency);
                int labelX = padding - g2d.getFontMetrics().stringWidth(label) - 5;
                int labelY = getHeight() - padding - (int) (graphHeight * i / 5.0) + 5;
                g2d.drawString(label, labelX, labelY);

                // Draw grid line
                g2d.setColor(new Color(200, 200, 200));
                g2d.drawLine(padding, getHeight() - padding - (int) (graphHeight * i / 5.0), getWidth() - padding, getHeight() - padding - (int) (graphHeight * i / 5.0));
                g2d.setColor(Color.BLACK);
            }

            // Draw hover information
            if (hoveredInterval != null) {
                g2d.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
                String info = String.format("Interval: %.2f-%.2f\nFrequency: %d", hoveredInterval.start, hoveredInterval.end, hoveredInterval.frequency);

                // Calculate info box position
                int infoWidth = 200;
                int infoHeight = 60;
                int infoX = getWidth() - infoWidth - 20;
                int infoY = 20;

                // Draw info box
                g2d.setColor(new Color(255, 255, 200));
                g2d.fillRect(infoX, infoY, infoWidth, infoHeight);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(infoX, infoY, infoWidth, infoHeight);

                // Draw info text
                String[] lines = info.split("\\n");
                for (int i = 0; i < lines.length; i++) {
                    g2d.drawString(lines[i], infoX + 10, infoY + 25 + i * 20);
                }
            }
        }

        @Override
        public void addMouseMotionListener(MouseMotionListener l) {
            super.addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    updateHoveredInterval(e.getPoint());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    updateHoveredInterval(e.getPoint());
                }
            });
        }

        private void updateHoveredInterval(Point point) {
            if (intervals.isEmpty()) {
                hoveredInterval = null;
                return;
            }

            int padding = 50;
            int graphWidth = getWidth() - 2 * padding;
            int barWidth = graphWidth / intervals.size();

            int mouseX = point.x - padding;
            if (mouseX >= 0 && mouseX < graphWidth) {
                int intervalIndex = mouseX / barWidth;
                if (intervalIndex >= 0 && intervalIndex < intervals.size()) {
                    hoveredInterval = intervals.get(intervalIndex);
                } else {
                    hoveredInterval = null;
                }
            } else {
                hoveredInterval = null;
            }

            repaint();
        }

        private class Interval {
            double start;
            double end;
            int frequency;

            Interval(double start, double end) {
                this.start = start;
                this.end = end;
                this.frequency = 0;
            }
        }
    }

    public double calculate(double firstNumber, double secondNumber, char operator) {
        switch (operator) {
            case '+':
                return firstNumber + secondNumber;
            case '-':
                return firstNumber - secondNumber;
            case '*':
                return firstNumber * secondNumber;
            case '/':
                return firstNumber / secondNumber;
            case '%':
                return firstNumber % secondNumber;
            case '^':
                return Math.pow(firstNumber, secondNumber);
            default:
                return secondNumber;
        }
    }

    private void initThemeSelector() {
        comboTheme = createComboBox(themesMap.keySet().toArray(new String[0]), 230, 30, "Theme");
        comboTheme.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;

            String selectedTheme = (String) event.getItem();
            applyTheme(themesMap.get(selectedTheme));
        });

        if (themesMap.entrySet().iterator().hasNext()) {
            applyTheme(themesMap.entrySet().iterator().next().getValue());
        }
    }

    private void initInputScreen(int[] columns, int[] rows) {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(columns[0], rows[0], 350, 70);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 33));
        window.add(inputScreen);
    }

    private void initCalculatorTypeSelector() {
        comboCalculatorType = createComboBox(new String[]{"Standard", "Scientific"}, 20, 30, "Calculator type");
        comboCalculatorType.addItemListener(event -> {
            if (event.getStateChange() != ItemEvent.SELECTED)
                return;

            String selectedItem = (String) event.getItem();
            switch (selectedItem) {
                case "Standard":
                    btnRoot.setVisible(false);
                    btnPower.setVisible(false);
                    btnLog.setVisible(false);
                    break;
                case "Scientific":
                    btnRoot.setVisible(true);
                    btnPower.setVisible(true);
                    btnLog.setVisible(true);
                    break;
            }
        });
    }

    private void initButtons(int[] columns, int[] rows) {
        btnC = createButton("C", columns[0], rows[1]);
        btnC.addActionListener(event -> {
            inputScreen.setText("0");
            selectedOperator = ' ';
            typedValue = 0;
        });

        btnBack = createButton("<-", columns[1], rows[1]);
        btnBack.addActionListener(event -> {
            String str = inputScreen.getText();
            StringBuilder str2 = new StringBuilder();
            for (int i = 0; i < (str.length() - 1); i++) {
                str2.append(str.charAt(i));
            }
            if (str2.toString().equals("")) {
                inputScreen.setText("0");
            } else {
                inputScreen.setText(str2.toString());
            }
        });

        btnMod = createButton("%", columns[2], rows[1]);
        btnMod.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()) || !go)
                return;

            typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
            if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                inputScreen.setText(String.valueOf((int) typedValue));
            } else {
                inputScreen.setText(String.valueOf(typedValue));
            }
            selectedOperator = '%';
            go = false;
            addToDisplay = false;
        });

        btnDiv = createButton("/", columns[3], rows[1]);
        btnDiv.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '/';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '/';
            }
        });

        btn7 = createButton("7", columns[0], rows[2]);
        btn7.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("7");
                } else {
                    inputScreen.setText(inputScreen.getText() + "7");
                }
            } else {
                inputScreen.setText("7");
                addToDisplay = true;
            }
            go = true;
        });

        btn8 = createButton("8", columns[1], rows[2]);
        btn8.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("8");
                } else {
                    inputScreen.setText(inputScreen.getText() + "8");
                }
            } else {
                inputScreen.setText("8");
                addToDisplay = true;
            }
            go = true;
        });

        btn9 = createButton("9", columns[2], rows[2]);
        btn9.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("9");
                } else {
                    inputScreen.setText(inputScreen.getText() + "9");
                }
            } else {
                inputScreen.setText("9");
                addToDisplay = true;
            }
            go = true;
        });

        btnMul = createButton("*", columns[3], rows[2]);
        btnMul.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '*';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '*';
            }
        });

        btn4 = createButton("4", columns[0], rows[3]);
        btn4.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("4");
                } else {
                    inputScreen.setText(inputScreen.getText() + "4");
                }
            } else {
                inputScreen.setText("4");
                addToDisplay = true;
            }
            go = true;
        });

        btn5 = createButton("5", columns[1], rows[3]);
        btn5.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("5");
                } else {
                    inputScreen.setText(inputScreen.getText() + "5");
                }
            } else {
                inputScreen.setText("5");
                addToDisplay = true;
            }
            go = true;
        });

        btn6 = createButton("6", columns[2], rows[3]);
        btn6.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("6");
                } else {
                    inputScreen.setText(inputScreen.getText() + "6");
                }
            } else {
                inputScreen.setText("6");
                addToDisplay = true;
            }
            go = true;
        });

        btnSub = createButton("-", columns[3], rows[3]);
        btnSub.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }

                selectedOperator = '-';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '-';
            }
        });

        btn1 = createButton("1", columns[0], rows[4]);
        btn1.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("1");
                } else {
                    inputScreen.setText(inputScreen.getText() + "1");
                }
            } else {
                inputScreen.setText("1");
                addToDisplay = true;
            }
            go = true;
        });

        btn2 = createButton("2", columns[1], rows[4]);
        btn2.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("2");
                } else {
                    inputScreen.setText(inputScreen.getText() + "2");
                }
            } else {
                inputScreen.setText("2");
                addToDisplay = true;
            }
            go = true;
        });

        btn3 = createButton("3", columns[2], rows[4]);
        btn3.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("3");
                } else {
                    inputScreen.setText(inputScreen.getText() + "3");
                }
            } else {
                inputScreen.setText("3");
                addToDisplay = true;
            }
            go = true;
        });

        btnAdd = createButton("+", columns[3], rows[4]);
        btnAdd.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '+';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '+';
            }
        });

        btnPoint = createButton(".", columns[0], rows[5]);
        btnPoint.addActionListener(event -> {
            if (addToDisplay) {
                if (!inputScreen.getText().contains(".")) {
                    inputScreen.setText(inputScreen.getText() + ".");
                }
            } else {
                inputScreen.setText("0.");
                addToDisplay = true;
            }
            go = true;
        });

        btn0 = createButton("0", columns[1], rows[5]);
        btn0.addActionListener(event -> {
            if (addToDisplay) {
                if (Pattern.matches("[0]*", inputScreen.getText())) {
                    inputScreen.setText("0");
                } else {
                    inputScreen.setText(inputScreen.getText() + "0");
                }
            } else {
                inputScreen.setText("0");
                addToDisplay = true;
            }
            go = true;
        });

        btnEqual = createButton("=", columns[2], rows[5]);
        btnEqual.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '=';
                addToDisplay = false;
            }
        });
        btnEqual.setSize(2 * BUTTON_WIDTH + 10, BUTTON_HEIGHT);

        btnRoot = createButton("sqrt", columns[4], rows[1]);
        btnRoot.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = Math.sqrt(Double.parseDouble(inputScreen.getText()));
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = 's';
                addToDisplay = false;
            }
        });
        btnRoot.setVisible(false);

        btnPower = createButton("pow", columns[4], rows[2]);
        btnPower.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = '^';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '^';
            }
        });
        btnPower.setFont(new Font("Comic Sans MS", Font.PLAIN, 24));
        btnPower.setVisible(false);

        btnLog = createButton("ln", columns[4], rows[3]);
        btnLog.addActionListener(event -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = Math.log(Double.parseDouble(inputScreen.getText()));
                if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(typedValue))) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
                selectedOperator = 'l';
                addToDisplay = false;
            }
        });
        btnLog.setVisible(false);
    }

    private JComboBox<String> createComboBox(String[] items, int x, int y, String toolTip) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBounds(x, y, 140, 25);
        combo.setToolTipText(toolTip);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        window.add(combo);

        return combo;
    }

    private JButton createButton(String label, int x, int y) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font("Comic Sans MS", Font.PLAIN, 28));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        window.add(btn);

        return btn;
    }

    private void applyTheme(Theme theme) {
        window.getContentPane().setBackground(hex2Color(theme.getApplicationBackground()));

        // Apply theme to calculator components
        comboCalculatorType.setForeground(hex2Color(theme.getTextColor()));
        comboTheme.setForeground(hex2Color(theme.getTextColor()));
        inputScreen.setForeground(hex2Color(theme.getTextColor()));
        btn0.setForeground(hex2Color(theme.getTextColor()));
        btn1.setForeground(hex2Color(theme.getTextColor()));
        btn2.setForeground(hex2Color(theme.getTextColor()));
        btn3.setForeground(hex2Color(theme.getTextColor()));
        btn4.setForeground(hex2Color(theme.getTextColor()));
        btn5.setForeground(hex2Color(theme.getTextColor()));
        btn6.setForeground(hex2Color(theme.getTextColor()));
        btn7.setForeground(hex2Color(theme.getTextColor()));
        btn8.setForeground(hex2Color(theme.getTextColor()));
        btn9.setForeground(hex2Color(theme.getTextColor()));
        btnPoint.setForeground(hex2Color(theme.getTextColor()));
        btnC.setForeground(hex2Color(theme.getTextColor()));
        btnBack.setForeground(hex2Color(theme.getTextColor()));
        btnMod.setForeground(hex2Color(theme.getTextColor()));
        btnDiv.setForeground(hex2Color(theme.getTextColor()));
        btnMul.setForeground(hex2Color(theme.getTextColor()));
        btnSub.setForeground(hex2Color(theme.getTextColor()));
        btnAdd.setForeground(hex2Color(theme.getTextColor()));
        btnRoot.setForeground(hex2Color(theme.getTextColor()));
        btnLog.setForeground(hex2Color(theme.getTextColor()));
        btnPower.setForeground(hex2Color(theme.getTextColor()));
        btnEqual.setForeground(hex2Color(theme.getBtnEqualTextColor()));

        comboCalculatorType.setBackground(hex2Color(theme.getApplicationBackground()));
        comboTheme.setBackground(hex2Color(theme.getApplicationBackground()));
        inputScreen.setBackground(hex2Color(theme.getApplicationBackground()));
        btn0.setBackground(hex2Color(theme.getNumbersBackground()));
        btn1.setBackground(hex2Color(theme.getNumbersBackground()));
        btn2.setBackground(hex2Color(theme.getNumbersBackground()));
        btn3.setBackground(hex2Color(theme.getNumbersBackground()));
        btn4.setBackground(hex2Color(theme.getNumbersBackground()));
        btn5.setBackground(hex2Color(theme.getNumbersBackground()));
        btn6.setBackground(hex2Color(theme.getNumbersBackground()));
        btn7.setBackground(hex2Color(theme.getNumbersBackground()));
        btn8.setBackground(hex2Color(theme.getNumbersBackground()));
        btn9.setBackground(hex2Color(theme.getNumbersBackground()));
        btnPoint.setBackground(hex2Color(theme.getNumbersBackground()));
        btnC.setBackground(hex2Color(theme.getOperatorBackground()));
        btnBack.setBackground(hex2Color(theme.getOperatorBackground()));
        btnMod.setBackground(hex2Color(theme.getOperatorBackground()));
        btnDiv.setBackground(hex2Color(theme.getOperatorBackground()));
        btnMul.setBackground(hex2Color(theme.getOperatorBackground()));
        btnSub.setBackground(hex2Color(theme.getOperatorBackground()));
        btnAdd.setBackground(hex2Color(theme.getOperatorBackground()));
        btnRoot.setBackground(hex2Color(theme.getOperatorBackground()));
        btnLog.setBackground(hex2Color(theme.getOperatorBackground()));
        btnPower.setBackground(hex2Color(theme.getOperatorBackground()));
        btnEqual.setBackground(hex2Color(theme.getBtnEqualBackground()));

        // Apply theme to statistics components
        if (numbersTextArea != null) {
            numbersTextArea.setForeground(hex2Color(theme.getTextColor()));
            numbersTextArea.setBackground(hex2Color(theme.getApplicationBackground()));
        }
        if (resultsTextArea != null) {
            resultsTextArea.setForeground(hex2Color(theme.getTextColor()));
            resultsTextArea.setBackground(hex2Color(theme.getApplicationBackground()));
        }
        if (btnCalculateStats != null) {
            btnCalculateStats.setForeground(hex2Color(theme.getTextColor()));
            btnCalculateStats.setBackground(hex2Color(theme.getNumbersBackground()));
        }
        if (btnDrawHistogram != null) {
            btnDrawHistogram.setForeground(hex2Color(theme.getTextColor()));
            btnDrawHistogram.setBackground(hex2Color(theme.getNumbersBackground()));
        }
        if (btnImportCSV != null) {
            btnImportCSV.setForeground(hex2Color(theme.getTextColor()));
            btnImportCSV.setBackground(hex2Color(theme.getNumbersBackground()));
        }
        if (btnExportResults != null) {
            btnExportResults.setForeground(hex2Color(theme.getTextColor()));
            btnExportResults.setBackground(hex2Color(theme.getNumbersBackground()));
        }
        if (histogramPanel != null) {
            histogramPanel.setBackground(hex2Color(theme.getApplicationBackground()));
        }
    }
}