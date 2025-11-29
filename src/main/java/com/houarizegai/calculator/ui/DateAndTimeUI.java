package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import javax.swing.event.ChangeListener;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Timer;
import java.util.TimerTask;

public class DateAndTimeUI extends JPanel {
    private static final String FONT_NAME = "Comic Sans MS";
    private Theme currentTheme;
    private boolean is24HourFormat = true;

    // UI components
    private JLabel lblCurrentTime;
    private JToggleButton btnTimeFormat;
    private JPanel pnlWorldClock;
    private JPanel pnlDateDifference;
    private JPanel pnlAgeCalculator;
    private JPanel pnlStopwatch;
    private JPanel pnlLunarCalendar;

    public DateAndTimeUI(Theme theme) {
        this.currentTheme = theme;
        setLayout(new GridBagLayout());
        setBackground(Color.decode("#" + theme.getApplicationBackground()));

        initComponents();
        startRealTimeUpdates();
    }

    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Current Time Panel
        JPanel pnlCurrentTime = createPanel("Current Time");
        lblCurrentTime = new JLabel();
        lblCurrentTime.setFont(new Font(FONT_NAME, Font.BOLD, 48));
        lblCurrentTime.setHorizontalAlignment(SwingConstants.CENTER);
        pnlCurrentTime.add(lblCurrentTime);

        btnTimeFormat = new JToggleButton("12h");
        btnTimeFormat.setFont(new Font(FONT_NAME, Font.PLAIN, 18));
        btnTimeFormat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTimeFormat.addActionListener(e -> {
            is24HourFormat = !btnTimeFormat.isSelected();
            btnTimeFormat.setText(is24HourFormat ? "12h" : "24h");
        });
        pnlCurrentTime.add(btnTimeFormat);

        gbc.gridy = 0;
        add(pnlCurrentTime, gbc);

        // World Clock Panel
        pnlWorldClock = createPanel("World Clock");
        pnlWorldClock.setLayout(new GridLayout(3, 4, 5, 5));
        // Add default cities
        addCityToWorldClock("New York", ZoneId.of("America/New_York"));
        addCityToWorldClock("London", ZoneId.of("Europe/London"));
        addCityToWorldClock("Paris", ZoneId.of("Europe/Paris"));
        addCityToWorldClock("Tokyo", ZoneId.of("Asia/Tokyo"));
        addCityToWorldClock("Beijing", ZoneId.of("Asia/Shanghai"));
        addCityToWorldClock("Sydney", ZoneId.of("Australia/Sydney"));

        gbc.gridy = 1;
        add(pnlWorldClock, gbc);

        // Date Difference Panel
        pnlDateDifference = createPanel("Date Difference");
        JDatePicker datePicker1 = new JDatePicker();
        JDatePicker datePicker2 = new JDatePicker();
        JLabel lblDifference = new JLabel("Days: 0, Workdays: 0, Weeks: 0");
        lblDifference.setFont(new Font(FONT_NAME, Font.PLAIN, 24));
        lblDifference.setHorizontalAlignment(SwingConstants.CENTER);
        JButton btnCalculateDiff = new JButton("Calculate");
        btnCalculateDiff.addActionListener(e -> {
            LocalDate date1 = datePicker1.getDate();
            LocalDate date2 = datePicker2.getDate();
            if (date1 != null && date2 != null) {
                long days = ChronoUnit.DAYS.between(date1, date2);
                long weeks = days / 7;
                // Simple workday calculation (excluding weekends)
                long workdays = 0;
                LocalDate start = date1.isBefore(date2) ? date1 : date2;
                LocalDate end = date1.isBefore(date2) ? date2 : date1;
                while (!start.isAfter(end)) {
                    DayOfWeek dow = start.getDayOfWeek();
                    if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                        workdays++;
                    }
                    start = start.plusDays(1);
                }
                lblDifference.setText(String.format("Days: %d, Workdays: %d, Weeks: %d", Math.abs(days), workdays, Math.abs(weeks)));
            }
        });

        pnlDateDifference.add(datePicker1);
        pnlDateDifference.add(new JLabel(" to "));
        pnlDateDifference.add(datePicker2);
        pnlDateDifference.add(btnCalculateDiff);
        pnlDateDifference.add(lblDifference);

        gbc.gridy = 2;
        add(pnlDateDifference, gbc);

        // Age Calculator Panel
        pnlAgeCalculator = createPanel("Age Calculator");
        JDatePicker birthDatePicker = new JDatePicker();
        JLabel lblAge = new JLabel("Age: 0 years, 0 months, 0 days");
        lblAge.setFont(new Font(FONT_NAME, Font.PLAIN, 24));
        lblAge.setHorizontalAlignment(SwingConstants.CENTER);
        JButton btnCalculateAge = new JButton("Calculate Age");
        btnCalculateAge.addActionListener(e -> {
            LocalDate birthDate = birthDatePicker.getDate();
            if (birthDate != null) {
                LocalDate today = LocalDate.now();
                Period period = Period.between(birthDate, today);
                lblAge.setText(String.format("Age: %d years, %d months, %d days", period.getYears(), period.getMonths(), period.getDays()));
            }
        });

        pnlAgeCalculator.add(new JLabel("Birth Date:"));
        pnlAgeCalculator.add(birthDatePicker);
        pnlAgeCalculator.add(btnCalculateAge);
        pnlAgeCalculator.add(lblAge);

        gbc.gridy = 3;
        add(pnlAgeCalculator, gbc);

        // Stopwatch/Timer Panel
        pnlStopwatch = createPanel("Stopwatch/Timer");
        JLabel lblStopwatch = new JLabel("00:00:00.000");
        lblStopwatch.setFont(new Font(FONT_NAME, Font.BOLD, 36));
        lblStopwatch.setHorizontalAlignment(SwingConstants.CENTER);
        JButton btnStart = new JButton("Start");
        JButton btnPause = new JButton("Pause");
        JButton btnReset = new JButton("Reset");

        Stopwatch stopwatch = new Stopwatch(lblStopwatch);
        btnStart.addActionListener(e -> stopwatch.start());
        btnPause.addActionListener(e -> stopwatch.pause());
        btnReset.addActionListener(e -> stopwatch.reset());

        pnlStopwatch.add(lblStopwatch);
        pnlStopwatch.add(btnStart);
        pnlStopwatch.add(btnPause);
        pnlStopwatch.add(btnReset);

        gbc.gridy = 4;
        add(pnlStopwatch, gbc);

        // Lunar Calendar Panel
        pnlLunarCalendar = createPanel("Lunar Calendar");
        JLabel lblLunarDate = new JLabel();
        lblLunarDate.setFont(new Font(FONT_NAME, Font.PLAIN, 24));
        lblLunarDate.setHorizontalAlignment(SwingConstants.CENTER);
        pnlLunarCalendar.add(lblLunarDate);

        // Simple lunar date display (just showing current date for now)
        lblLunarDate.setText("Lunar Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));

        gbc.gridy = 5;
        add(pnlLunarCalendar, gbc);
    }

    private JPanel createPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.decode("#" + currentTheme.getApplicationBackground()));
        panel.setForeground(Color.decode("#" + currentTheme.getTextColor()));
        return panel;
    }

    private void addCityToWorldClock(String cityName, ZoneId zoneId) {
        JPanel cityPanel = new JPanel(new BorderLayout());
        cityPanel.setBackground(Color.decode("#" + currentTheme.getNumbersBackground()));
        cityPanel.setBorder(BorderFactory.createLineBorder(Color.decode("#" + currentTheme.getTextColor()), 1));

        JLabel lblCity = new JLabel(cityName);
        lblCity.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        lblCity.setForeground(Color.decode("#" + currentTheme.getTextColor()));
        lblCity.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblTime = new JLabel();
        lblTime.setFont(new Font(FONT_NAME, Font.BOLD, 16));
        lblTime.setForeground(Color.decode("#" + currentTheme.getTextColor()));
        lblTime.setHorizontalAlignment(SwingConstants.CENTER);

        cityPanel.add(lblCity, BorderLayout.NORTH);
        cityPanel.add(lblTime, BorderLayout.CENTER);

        // Store zoneId and label for real-time updates
        cityPanel.putClientProperty("zoneId", zoneId);
        cityPanel.putClientProperty("timeLabel", lblTime);

        pnlWorldClock.add(cityPanel);
    }

    private void startRealTimeUpdates() {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                // Update current time
                SwingUtilities.invokeLater(() -> {
                    LocalTime now = LocalTime.now();
                    DateTimeFormatter formatter = is24HourFormat ? DateTimeFormatter.ofPattern("HH:mm:ss") : DateTimeFormatter.ofPattern("hh:mm:ss a");
                    lblCurrentTime.setText(now.format(formatter));
                });

                // Update world clock
                SwingUtilities.invokeLater(() -> {
                    for (Component comp : pnlWorldClock.getComponents()) {
                        if (comp instanceof JPanel) {
                            JPanel cityPanel = (JPanel) comp;
                            ZoneId zoneId = (ZoneId) cityPanel.getClientProperty("zoneId");
                            JLabel timeLabel = (JLabel) cityPanel.getClientProperty("timeLabel");
                            if (zoneId != null && timeLabel != null) {
                                ZonedDateTime zdt = ZonedDateTime.now(zoneId);
                                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                                timeLabel.setText(zdt.format(formatter));
                            }
                        }
                    }
                });
            }
        }, 0, 1000); // Update every second
    }

    public void applyTheme(Theme theme) {
        this.currentTheme = theme;
        setBackground(Color.decode("#" + theme.getApplicationBackground()));

        // Update all panels
        for (Component comp : getComponents()) {
            if (comp instanceof JPanel) {
                updatePanelTheme((JPanel) comp, theme);
            }
        }
    }

    private void updatePanelTheme(JPanel panel, Theme theme) {
        panel.setBackground(Color.decode("#" + theme.getApplicationBackground()));
        panel.setForeground(Color.decode("#" + theme.getTextColor()));

        // Update border title color
        if (panel.getBorder() instanceof TitledBorder) {
            TitledBorder border = (TitledBorder) panel.getBorder();
            border.setTitleColor(Color.decode("#" + theme.getTextColor()));
        }

        // Update components inside panel
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                label.setForeground(Color.decode("#" + theme.getTextColor()));
            } else if (comp instanceof JButton || comp instanceof JToggleButton) {
                AbstractButton button = (AbstractButton) comp;
                button.setForeground(Color.decode("#" + theme.getTextColor()));
                button.setBackground(Color.decode("#" + theme.getNumbersBackground()));
            } else if (comp instanceof JPanel) {
                updatePanelTheme((JPanel) comp, theme);
            }
        }
    }

    // Simple JDatePicker implementation
    private static class JDatePicker extends JPanel {
        private JSpinner yearSpinner;
        private JSpinner monthSpinner;
        private JSpinner daySpinner;

        public JDatePicker() {
            setLayout(new FlowLayout());

            yearSpinner = new JSpinner(new SpinnerNumberModel(Year.now().getValue(), 1900, 2100, 1));
            monthSpinner = new JSpinner(new SpinnerNumberModel(LocalDate.now().getMonthValue(), 1, 12, 1));
            daySpinner = new JSpinner(new SpinnerNumberModel(LocalDate.now().getDayOfMonth(), 1, 31, 1));

            add(yearSpinner);
            add(new JLabel("-"));
            add(monthSpinner);
            add(new JLabel("-"));
            add(daySpinner);

            // Update day spinner maximum when month or year changes
            ChangeListener listener = e -> {
                int year = (int) yearSpinner.getValue();
                int month = (int) monthSpinner.getValue();
                int maxDay = YearMonth.of(year, month).lengthOfMonth();
                if ((int) daySpinner.getValue() > maxDay) {
                    daySpinner.setValue(maxDay);
                }
                SpinnerNumberModel dayModel = (SpinnerNumberModel) daySpinner.getModel();
                dayModel.setMaximum(maxDay);
            };

            yearSpinner.addChangeListener(listener);
            monthSpinner.addChangeListener(listener);
        }

        public LocalDate getDate() {
            try {
                int year = (int) yearSpinner.getValue();
                int month = (int) monthSpinner.getValue();
                int day = (int) daySpinner.getValue();
                return LocalDate.of(year, month, day);
            } catch (Exception e) {
                return null;
            }
        }
    }

    // Simple Stopwatch implementation
    private static class Stopwatch {
        private JLabel display;
        private Timer timer;
        private long startTime;
        private long elapsedTime;
        private boolean isRunning;

        public Stopwatch(JLabel display) {
            this.display = display;
            this.elapsedTime = 0;
            this.isRunning = false;
        }

        public void start() {
            if (!isRunning) {
                startTime = System.currentTimeMillis() - elapsedTime;
                timer = new Timer();
                timer.scheduleAtFixedRate(new TimerTask() {
                    @Override
                    public void run() {
                        elapsedTime = System.currentTimeMillis() - startTime;
                        SwingUtilities.invokeLater(() -> updateDisplay());
                    }
                }, 0, 1); // Update every millisecond
                isRunning = true;
            }
        }

        public void pause() {
            if (isRunning) {
                timer.cancel();
                isRunning = false;
            }
        }

        public void reset() {
            timer.cancel();
            elapsedTime = 0;
            isRunning = false;
            SwingUtilities.invokeLater(() -> updateDisplay());
        }

        private void updateDisplay() {
            long hours = (elapsedTime / 3600000) % 24;
            long minutes = (elapsedTime / 60000) % 60;
            long seconds = (elapsedTime / 1000) % 60;
            long milliseconds = elapsedTime % 1000;
            display.setText(String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, milliseconds));
        }
    }
}