package com.houarizegai.calculator.ui.datetime;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class DateTimePanel extends JPanel {
    // Components
    private JLabel localTimeLabel;
    private JComboBox<String> timeFormatComboBox;
    private JPanel worldClockPanel;
    private JPanel dateCalculatorPanel;
    private JPanel birthdayCalculatorPanel;
    private JPanel countdownPanel;
    private JPanel lunarCalendarPanel;
    
    // World clock
    private java.util.List<CityTimePanel> cityTimePanels;
    private JButton addCityButton;
    private JComboBox<String> availableCitiesComboBox;
    
    // Date calculator
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;
    private JLabel daysResultLabel;
    private JLabel workdaysResultLabel;
    private JLabel weeksResultLabel;
    
    // Birthday calculator
    private JSpinner birthDateSpinner;
    private JSpinner birthTimeSpinner;
    private JLabel ageInDaysLabel;
    private JLabel countdownLabel;
    
    // Timer
    private JSpinner targetDateTimeSpinner;
    private JButton startTimerButton;
    private JButton pauseTimerButton;
    private JButton resetTimerButton;
    private JLabel timerDisplayLabel;
    private javax.swing.Timer timer;
    private Instant timerStartInstant;
    private boolean isCountdown;
    private Instant targetInstant;
    private long pausedTimeElapsed;
    
    // Lunar calendar
    private JLabel lunarDateLabel;
    private JLabel holidayLabel;
    
    // Theme
    private Color backgroundColor;
    private Color textColor;
    private Color panelBackgroundColor;
    private Color borderColor;
    
    // Constants
    private static final String[] TIME_ZONES = {
        "Asia/Shanghai", "Asia/Tokyo", "Asia/Seoul", "Asia/Dubai", 
        "Europe/London", "Europe/Paris", "Europe/Berlin", "Europe/Moscow",
        "America/New_York", "America/Los_Angeles", "America/Chicago", "America/Toronto",
        "Pacific/Auckland", "Australia/Sydney", "Africa/Cairo", "Africa/Johannesburg"
    };
    
    private static final Map<String, String> CITY_NAMES = new HashMap<>();
    static {
        CITY_NAMES.put("Asia/Shanghai", "Beijing");
        CITY_NAMES.put("Asia/Tokyo", "Tokyo");
        CITY_NAMES.put("Asia/Seoul", "Seoul");
        CITY_NAMES.put("Asia/Dubai", "Dubai");
        CITY_NAMES.put("Europe/London", "London");
        CITY_NAMES.put("Europe/Paris", "Paris");
        CITY_NAMES.put("Europe/Berlin", "Berlin");
        CITY_NAMES.put("Europe/Moscow", "Moscow");
        CITY_NAMES.put("America/New_York", "New York");
        CITY_NAMES.put("America/Los_Angeles", "Los Angeles");
        CITY_NAMES.put("America/Chicago", "Chicago");
        CITY_NAMES.put("America/Toronto", "Toronto");
        CITY_NAMES.put("Pacific/Auckland", "Auckland");
        CITY_NAMES.put("Australia/Sydney", "Sydney");
        CITY_NAMES.put("Africa/Cairo", "Cairo");
        CITY_NAMES.put("Africa/Johannesburg", "Johannesburg");
    }
    
    private static final Map<String, String> HOLIDAYS = new HashMap<>();
    static {
        HOLIDAYS.put("2024-01-01", "New Year");
        HOLIDAYS.put("2024-02-10", "Spring Festival");
        HOLIDAYS.put("2024-04-04", "Tomb Sweeping Day");
        HOLIDAYS.put("2024-05-01", "Labor Day");
        HOLIDAYS.put("2024-06-10", "Dragon Boat Festival");
        HOLIDAYS.put("2024-09-17", "Mid-Autumn Festival");
        HOLIDAYS.put("2024-10-01", "National Day");
    }
    
    public DateTimePanel() {
        setLayout(new GridBagLayout());
        cityTimePanels = new ArrayList<>();
        
        // Initialize with default colors
        backgroundColor = Color.WHITE;
        textColor = Color.BLACK;
        panelBackgroundColor = new Color(240, 240, 240);
        borderColor = new Color(200, 200, 200);
        
        initComponents();
        startUpdateTimer();
    }
    
    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Time display
        gbc.gridy = 0;
        JPanel timeDisplayPanel = new JPanel();
        timeDisplayPanel.setLayout(new BorderLayout(10, 10));
        timeDisplayPanel.setBorder(new TitledBorder("Current Time"));
        
        localTimeLabel = new JLabel("", SwingConstants.CENTER);
        localTimeLabel.setFont(new Font("Arial", Font.BOLD, 48));
        
        JPanel formatPanel = new JPanel();
        formatPanel.add(new JLabel("Time Format:"));
        timeFormatComboBox = new JComboBox<>(new String[]{"24-hour", "12-hour"});
        timeFormatComboBox.addActionListener(e -> updateLocalTime());
        formatPanel.add(timeFormatComboBox);
        
        // Initialize local time display after combo box is created
        updateLocalTime();
        
        timeDisplayPanel.add(localTimeLabel, BorderLayout.CENTER);
        timeDisplayPanel.add(formatPanel, BorderLayout.SOUTH);
        
        add(timeDisplayPanel, gbc);
        
        // World clock
        gbc.gridy++;
        worldClockPanel = new JPanel();
        worldClockPanel.setBorder(new TitledBorder("World Clock"));
        worldClockPanel.setLayout(new BoxLayout(worldClockPanel, BoxLayout.Y_AXIS));
        
        JPanel addCityPanel = new JPanel();
        addCityPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        
        availableCitiesComboBox = new JComboBox<>(getAvailableCities());
        addCityButton = new JButton("Add City");
        addCityButton.addActionListener(e -> addCity());
        
        addCityPanel.add(availableCitiesComboBox);
        addCityPanel.add(addCityButton);
        
        worldClockPanel.add(addCityPanel);
        
        JScrollPane worldClockScrollPane = new JScrollPane(worldClockPanel);
        worldClockScrollPane.setPreferredSize(new Dimension(700, 200));
        
        add(worldClockScrollPane, gbc);
        
        addCityByTimeZone("Asia/Shanghai");
        addCityByTimeZone("Europe/London");
        addCityByTimeZone("America/New_York");
        
        // Date calculator
        gbc.gridy++;
        dateCalculatorPanel = new JPanel();
        dateCalculatorPanel.setBorder(new TitledBorder("Date Calculator"));
        dateCalculatorPanel.setLayout(new GridLayout(3, 1, 10, 10));
        
        JPanel datePickersPanel = new JPanel();
        datePickersPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        datePickersPanel.add(new JLabel("Start Date:"));
        startDateSpinner = createDateSpinner();
        datePickersPanel.add(startDateSpinner);
        
        datePickersPanel.add(new JLabel("End Date:"));
        endDateSpinner = createDateSpinner();
        Calendar calendar = Calendar.getInstance();
        endDateSpinner.setValue(calendar.getTime());
        calendar.add(Calendar.DAY_OF_MONTH, -30);
        startDateSpinner.setValue(calendar.getTime());
        datePickersPanel.add(endDateSpinner);
        
        JButton calculateButton = new JButton("Calculate Difference");
        calculateButton.addActionListener(e -> calculateDateDifference());
        datePickersPanel.add(calculateButton);
        
        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new GridLayout(1, 3, 20, 10));
        
        daysResultLabel = new JLabel("Days: 0", SwingConstants.CENTER);
        daysResultLabel.setFont(new Font("Arial", Font.BOLD, 24));
        workdaysResultLabel = new JLabel("Workdays: 0", SwingConstants.CENTER);
        workdaysResultLabel.setFont(new Font("Arial", Font.BOLD, 24));
        weeksResultLabel = new JLabel("Weeks: 0", SwingConstants.CENTER);
        weeksResultLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        resultsPanel.add(daysResultLabel);
        resultsPanel.add(workdaysResultLabel);
        resultsPanel.add(weeksResultLabel);
        
        dateCalculatorPanel.add(datePickersPanel);
        dateCalculatorPanel.add(resultsPanel);
        
        add(dateCalculatorPanel, gbc);
        
        // Birthday calculator
        gbc.gridy++;
        birthdayCalculatorPanel = new JPanel();
        birthdayCalculatorPanel.setBorder(new TitledBorder("Birthday Calculator"));
        birthdayCalculatorPanel.setLayout(new GridLayout(3, 1, 10, 10));
        
        JPanel birthDatePanel = new JPanel();
        birthDatePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        birthDatePanel.add(new JLabel("Birth Date:"));
        birthDateSpinner = createDateSpinner();
        Calendar birthCal = Calendar.getInstance();
        birthCal.add(Calendar.YEAR, -20);
        birthDateSpinner.setValue(birthCal.getTime());
        birthDatePanel.add(birthDateSpinner);
        
        birthDatePanel.add(new JLabel("Birth Time:"));
        birthTimeSpinner = createTimeSpinner();
        birthDatePanel.add(birthTimeSpinner);
        
        JButton calculateAgeButton = new JButton("Calculate Age");
        calculateAgeButton.addActionListener(e -> calculateAge());
        birthDatePanel.add(calculateAgeButton);
        
        JPanel ageResultPanel = new JPanel();
        ageResultPanel.setLayout(new GridLayout(1, 2, 20, 10));
        
        ageInDaysLabel = new JLabel("Age (days): 0", SwingConstants.CENTER);
        ageInDaysLabel.setFont(new Font("Arial", Font.BOLD, 24));
        countdownLabel = new JLabel("Next Birthday: Calculating...", SwingConstants.CENTER);
        countdownLabel.setFont(new Font("Arial", Font.BOLD, 18));
        
        ageResultPanel.add(ageInDaysLabel);
        ageResultPanel.add(countdownLabel);
        
        birthdayCalculatorPanel.add(birthDatePanel);
        birthdayCalculatorPanel.add(ageResultPanel);
        
        add(birthdayCalculatorPanel, gbc);
        
        // Countdown timer
        gbc.gridy++;
        countdownPanel = new JPanel();
        countdownPanel.setBorder(new TitledBorder("Countdown Timer"));
        countdownPanel.setLayout(new GridLayout(3, 1, 10, 10));
        
        JPanel timerControlPanel = new JPanel();
        timerControlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        timerControlPanel.add(new JLabel("Target Time:"));
        targetDateTimeSpinner = createDateTimeSpinner();
        timerControlPanel.add(targetDateTimeSpinner);
        
        startTimerButton = new JButton("Start");
        startTimerButton.addActionListener(e -> startTimer());
        pauseTimerButton = new JButton("Pause");
        pauseTimerButton.addActionListener(e -> pauseTimer());
        pauseTimerButton.setEnabled(false);
        resetTimerButton = new JButton("Reset");
        resetTimerButton.addActionListener(e -> resetTimer());
        
        timerControlPanel.add(startTimerButton);
        timerControlPanel.add(pauseTimerButton);
        timerControlPanel.add(resetTimerButton);
        
        timerDisplayLabel = new JLabel("00:00:00", SwingConstants.CENTER);
        timerDisplayLabel.setFont(new Font("Arial", Font.BOLD, 48));
        
        countdownPanel.add(timerControlPanel);
        countdownPanel.add(timerDisplayLabel);
        
        add(countdownPanel, gbc);
        
        // Lunar calendar
        gbc.gridy++;
        lunarCalendarPanel = new JPanel();
        lunarCalendarPanel.setBorder(new TitledBorder("Lunar Calendar"));
        lunarCalendarPanel.setLayout(new GridLayout(2, 1, 10, 10));
        
        lunarDateLabel = new JLabel("Lunar Date: Loading...", SwingConstants.CENTER);
        lunarDateLabel.setFont(new Font("Arial", Font.BOLD, 24));
        holidayLabel = new JLabel("Holiday: None", SwingConstants.CENTER);
        holidayLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        lunarCalendarPanel.add(lunarDateLabel);
        lunarCalendarPanel.add(holidayLabel);
        
        add(lunarCalendarPanel, gbc);
        
        calculateDateDifference();
        calculateAge();
    }
    
    private JSpinner createDateSpinner() {
        Calendar calendar = Calendar.getInstance();
        SpinnerDateModel model = new SpinnerDateModel(calendar.getTime(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        return spinner;
    }
    
    private JSpinner createTimeSpinner() {
        Calendar calendar = Calendar.getInstance();
        SpinnerDateModel model = new SpinnerDateModel(calendar.getTime(), null, null, Calendar.HOUR_OF_DAY);
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "HH:mm:ss");
        spinner.setEditor(editor);
        return spinner;
    }
    
    private JSpinner createDateTimeSpinner() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.HOUR_OF_DAY, 1);
        SpinnerDateModel model = new SpinnerDateModel(calendar.getTime(), null, null, Calendar.MINUTE);
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd HH:mm:ss");
        spinner.setEditor(editor);
        return spinner;
    }
    
    private String[] getAvailableCities() {
        return Arrays.stream(TIME_ZONES)
                .filter(tz -> cityTimePanels.stream().noneMatch(panel -> panel.getTimeZone().equals(tz)))
                .map(tz -> CITY_NAMES.getOrDefault(tz, tz) + " (" + tz + ")")
                .toArray(String[]::new);
    }
    
    private void addCity() {
        if (cityTimePanels.size() >= 12) {
            JOptionPane.showMessageDialog(this, "Maximum 12 cities allowed", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String selectedItem = (String) availableCitiesComboBox.getSelectedItem();
        if (selectedItem != null) {
            String timeZone = selectedItem.substring(selectedItem.lastIndexOf('(') + 1, selectedItem.lastIndexOf(')'));
            addCityByTimeZone(timeZone);
        }
    }
    
    private void addCityByTimeZone(String timeZone) {
        CityTimePanel panel = new CityTimePanel(timeZone);
        cityTimePanels.add(panel);
        worldClockPanel.add(panel);
        updateAvailableCities();
        worldClockPanel.revalidate();
        worldClockPanel.repaint();
    }
    
    private void updateAvailableCities() {
        availableCitiesComboBox.setModel(new DefaultComboBoxModel<>(getAvailableCities()));
        if (cityTimePanels.size() >= 12) {
            addCityButton.setEnabled(false);
            availableCitiesComboBox.setEnabled(false);
        }
    }
    
    private void updateLocalTime() {
        Date now = new Date();
        SimpleDateFormat sdf;
        if (timeFormatComboBox.getSelectedIndex() == 0) {
            sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        } else {
            sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a");
        }
        localTimeLabel.setText(sdf.format(now));
    }
    
    private void calculateDateDifference() {
        Date startDate = (Date) startDateSpinner.getValue();
        Date endDate = (Date) endDateSpinner.getValue();
        Calendar start = Calendar.getInstance();
        Calendar end = Calendar.getInstance();
        start.setTime(startDate);
        end.setTime(endDate);
        
        Instant startInstant = start.toInstant();
        Instant endInstant = end.toInstant();
        long days = ChronoUnit.DAYS.between(startInstant.atZone(ZoneId.systemDefault()), 
                                          endInstant.atZone(ZoneId.systemDefault()));
        daysResultLabel.setText("Days: " + Math.abs(days));
        
        long weeks = Math.abs(days) / 7;
        weeksResultLabel.setText("Weeks: " + weeks);
        
        long workdays = calculateWorkdays(start, end);
        workdaysResultLabel.setText("Workdays: " + Math.abs(workdays));
    }
    
    private long calculateWorkdays(Calendar start, Calendar end) {
        Calendar temp = (Calendar) start.clone();
        long workdays = 0;
        boolean isForward = end.after(start);
        
        while ((isForward && temp.before(end)) || (!isForward && temp.after(end))) {
            int dayOfWeek = temp.get(Calendar.DAY_OF_WEEK);
            if (dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY) {
                workdays++;
            }
            temp.add(Calendar.DAY_OF_MONTH, isForward ? 1 : -1);
        }
        
        return workdays;
    }
    
    private void calculateAge() {
        Date birthDateObj = (Date) birthDateSpinner.getValue();
        Date birthTimeObj = (Date) birthTimeSpinner.getValue();
        Calendar birthDate = Calendar.getInstance();
        Calendar birthTime = Calendar.getInstance();
        Calendar now = Calendar.getInstance();
        birthDate.setTime(birthDateObj);
        birthTime.setTime(birthTimeObj);
        
        birthDate.set(Calendar.HOUR_OF_DAY, birthTime.get(Calendar.HOUR_OF_DAY));
        birthDate.set(Calendar.MINUTE, birthTime.get(Calendar.MINUTE));
        birthDate.set(Calendar.SECOND, birthTime.get(Calendar.SECOND));
        
        long ageInMillis = now.getTimeInMillis() - birthDate.getTimeInMillis();
        long ageInDays = TimeUnit.MILLISECONDS.toDays(ageInMillis);
        ageInDaysLabel.setText("Age (days): " + ageInDays);
        
        calculateNextBirthdayCountdown(birthDate);
    }
    
    private void calculateNextBirthdayCountdown(Calendar birthDate) {
        Calendar now = Calendar.getInstance();
        Calendar nextBirthday = Calendar.getInstance();
        
        nextBirthday.set(Calendar.MONTH, birthDate.get(Calendar.MONTH));
        nextBirthday.set(Calendar.DAY_OF_MONTH, birthDate.get(Calendar.DAY_OF_MONTH));
        
        if (nextBirthday.before(now) || (nextBirthday.get(Calendar.MONTH) == now.get(Calendar.MONTH) && 
            nextBirthday.get(Calendar.DAY_OF_MONTH) == now.get(Calendar.DAY_OF_MONTH) && 
            nextBirthday.get(Calendar.HOUR_OF_DAY) < now.get(Calendar.HOUR_OF_DAY))) {
            nextBirthday.add(Calendar.YEAR, 1);
        }
        
        long diffInMillis = nextBirthday.getTimeInMillis() - now.getTimeInMillis();
        long days = TimeUnit.MILLISECONDS.toDays(diffInMillis);
        long hours = TimeUnit.MILLISECONDS.toHours(diffInMillis) % 24;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(diffInMillis) % 60;
        
        countdownLabel.setText(String.format("Next Birthday: %d days %02d:%02d:%02d", 
                                           days, hours, minutes, seconds));
    }
    
    private void startTimer() {
        Date targetDate = (Date) targetDateTimeSpinner.getValue();
        targetInstant = targetDate.toInstant();
        Instant now = Instant.now();
        isCountdown = targetInstant.isAfter(now);
        
        timerStartInstant = Instant.now();
        pausedTimeElapsed = 0;
        
        if (timer != null) {
            timer.stop();
        }
        
        timer = new javax.swing.Timer(1000, e -> updateTimerDisplay());
        timer.start();
        
        startTimerButton.setEnabled(false);
        pauseTimerButton.setEnabled(true);
    }
    
    private void pauseTimer() {
        if (timer != null && timer.isRunning()) {
            pausedTimeElapsed = ChronoUnit.MILLIS.between(timerStartInstant, Instant.now());
            timer.stop();
            startTimerButton.setText("Resume");
            startTimerButton.setEnabled(true);
            pauseTimerButton.setEnabled(false);
        }
    }
    
    private void resetTimer() {
        if (timer != null) {
            timer.stop();
        }
        timerDisplayLabel.setText("00:00:00");
        startTimerButton.setText("Start");
        startTimerButton.setEnabled(true);
        pauseTimerButton.setEnabled(false);
    }
    
    private void updateTimerDisplay() {
        Instant now = Instant.now();
        long elapsed;
        
        if (isCountdown) {
            elapsed = Math.max(0, ChronoUnit.MILLIS.between(now, targetInstant));
            if (elapsed == 0) {
                Toolkit.getDefaultToolkit().beep();
                timer.stop();
                startTimerButton.setEnabled(true);
                pauseTimerButton.setEnabled(false);
            }
        } else {
            elapsed = pausedTimeElapsed + ChronoUnit.MILLIS.between(timerStartInstant, now);
        }
        
        long hours = TimeUnit.MILLISECONDS.toHours(elapsed);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(elapsed) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(elapsed) % 60;
        
        timerDisplayLabel.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }
    
    private void updateLunarDate() {
        LocalDate now = LocalDate.now();
        String dateStr = now.format(DateTimeFormatter.ISO_LOCAL_DATE);
        
        String lunarDate = "Lunar " + getLunarMonth(now.getMonthValue()) + " Month " + getLunarDay(now.getDayOfMonth());
        lunarDateLabel.setText(lunarDate);
        
        String holiday = HOLIDAYS.getOrDefault(dateStr, "None");
        holidayLabel.setText("Holiday: " + holiday);
    }
    
    private String getLunarMonth(int month) {
        String[] lunarMonths = {"", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
        return lunarMonths[month];
    }
    
    private String getLunarDay(int day) {
        String[] lunarDays = {"", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10",
                            "11", "12", "13", "14", "15", "16", "17", "18", "19", "20",
                            "21", "22", "23", "24", "25", "26", "27", "28", "29", "30"};
        return lunarDays[Math.min(day, lunarDays.length - 1)];
    }
    
    private void startUpdateTimer() {
        javax.swing.Timer updateTimer = new javax.swing.Timer(1000, e -> {
            updateLocalTime();
            updateLunarDate();
            // Convert Date to Calendar for countdown calculation
            Date birthDateObj = (Date) birthDateSpinner.getValue();
            Calendar birthDate = Calendar.getInstance();
            birthDate.setTime(birthDateObj);
            calculateNextBirthdayCountdown(birthDate);
            
            for (CityTimePanel panel : cityTimePanels) {
                panel.updateTime();
            }
        });
        updateTimer.start();
    }
    
    // Simple theme method with default colors
    public void applyTheme(Object theme) {
        // Just use default colors for now
        setBackground(backgroundColor);
        
        Component[] components = getComponents();
        for (Component component : components) {
            if (component instanceof JPanel) {
                updatePanelColors((JPanel) component);
            } else if (component instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) component;
                if (scrollPane.getViewport().getView() instanceof JPanel) {
                    updatePanelColors((JPanel) scrollPane.getViewport().getView());
                }
            }
        }
        
        updateLabelColors(this);
    }
    
    private void updatePanelColors(JPanel panel) {
        panel.setBackground(panelBackgroundColor);
        
        if (panel.getBorder() instanceof TitledBorder) {
            TitledBorder border = (TitledBorder) panel.getBorder();
            border.setTitleColor(textColor);
            border.setBorder(BorderFactory.createLineBorder(borderColor));
        }
        
        for (Component component : panel.getComponents()) {
            if (component instanceof JPanel) {
                updatePanelColors((JPanel) component);
            }
        }
    }
    
    private void updateLabelColors(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;
                label.setForeground(textColor);
            } else if (component instanceof Container) {
                updateLabelColors((Container) component);
            }
        }
    }
    
    private class CityTimePanel extends JPanel {
        private String timeZone;
        private JLabel cityNameLabel;
        private JLabel timeLabel;
        private JLabel dateLabel;
        private JButton removeButton;
        
        public CityTimePanel(String timeZone) {
            this.timeZone = timeZone;
            setLayout(new BorderLayout(10, 10));
            setPreferredSize(new Dimension(650, 60));
            setBorder(BorderFactory.createLineBorder(borderColor));
            
            cityNameLabel = new JLabel(CITY_NAMES.getOrDefault(timeZone, timeZone), SwingConstants.LEFT);
            cityNameLabel.setFont(new Font("Arial", Font.BOLD, 18));
            
            JPanel timeInfoPanel = new JPanel();
            timeInfoPanel.setLayout(new GridLayout(2, 1));
            
            timeLabel = new JLabel("", SwingConstants.CENTER);
            timeLabel.setFont(new Font("Arial", Font.BOLD, 24));
            
            dateLabel = new JLabel("", SwingConstants.CENTER);
            dateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            
            timeInfoPanel.add(timeLabel);
            timeInfoPanel.add(dateLabel);
            
            removeButton = new JButton("Remove");
            removeButton.addActionListener(e -> removeCity());
            
            add(cityNameLabel, BorderLayout.WEST);
            add(timeInfoPanel, BorderLayout.CENTER);
            add(removeButton, BorderLayout.EAST);
            
            updateTime();
        }
        
        public String getTimeZone() {
            return timeZone;
        }
        
        public void updateTime() {
            ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of(timeZone));
            
            DateTimeFormatter timeFormatter;
            if (timeFormatComboBox.getSelectedIndex() == 0) {
                timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            } else {
                timeFormatter = DateTimeFormatter.ofPattern("hh:mm:ss a");
            }
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd E");
            
            timeLabel.setText(zonedDateTime.format(timeFormatter));
            dateLabel.setText(zonedDateTime.format(dateFormatter));
            
            if (zonedDateTime.getZone().getRules().isDaylightSavings(zonedDateTime.toInstant())) {
                dateLabel.setText(dateLabel.getText() + " (DST)");
            }
        }
        
        private void removeCity() {
            cityTimePanels.remove(this);
            worldClockPanel.remove(this);
            updateAvailableCities();
            worldClockPanel.revalidate();
            worldClockPanel.repaint();
            
            addCityButton.setEnabled(true);
            availableCitiesComboBox.setEnabled(true);
        }
    }
}