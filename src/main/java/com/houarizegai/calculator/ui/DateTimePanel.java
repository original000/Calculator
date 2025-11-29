package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;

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
import java.util.Timer;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

public class DateTimePanel extends JPanel {
    private static final String FONT_NAME = "Comic Sans MS";
    
    // 时区城市数据
    private static final Map<String, String> TIME_ZONES = new LinkedHashMap<>();
    static {
        TIME_ZONES.put("北京", "Asia/Shanghai");
        TIME_ZONES.put("纽约", "America/New_York");
        TIME_ZONES.put("伦敦", "Europe/London");
        TIME_ZONES.put("东京", "Asia/Tokyo");
        TIME_ZONES.put("洛杉矶", "America/Los_Angeles");
        TIME_ZONES.put("巴黎", "Europe/Paris");
        TIME_ZONES.put("柏林", "Europe/Berlin");
        TIME_ZONES.put("悉尼", "Australia/Sydney");
        TIME_ZONES.put("莫斯科", "Europe/Moscow");
        TIME_ZONES.put("迪拜", "Asia/Dubai");
        TIME_ZONES.put("新加坡", "Asia/Singapore");
        TIME_ZONES.put("香港", "Asia/Hong_Kong");
    }
    
    // 节假日数据（简化版）
    private static final Map<Integer, List<String>> HOLIDAYS = new HashMap<>();
    static {
        // 2024年节假日示例
        List<String> holidays2024 = Arrays.asList(
            "2024-01-01", "2024-02-10", "2024-02-11", "2024-02-12", "2024-02-13", "2024-02-14",
            "2024-04-04", "2024-05-01", "2024-06-10", "2024-09-17", "2024-10-01", "2024-10-02", "2024-10-03"
        );
        HOLIDAYS.put(2024, holidays2024);
    }
    
    // 组件声明
    private JPanel clockPanel;
    private JToggleButton toggle1224;
    private JLabel bigClockLabel;
    private JPanel worldClocksPanel;
    private JComboBox<String> cityComboBox;
    private JButton addCityBtn;
    private JButton removeCityBtn;
    private JPanel cityClocksPanel;
    private Map<String, JLabel> cityClockLabels;
    
    private JPanel dateCalcPanel;
    private JSpinner dateSpinner1;
    private JSpinner dateSpinner2;
    private JLabel daysResultLabel;
    private JLabel workdaysResultLabel;
    private JLabel weeksResultLabel;
    
    private JPanel birthdayPanel;
    private JSpinner birthdaySpinner;
    private JLabel ageResultLabel;
    private JLabel countdownLabel;
    
    private JPanel timerPanel;
    private JSpinner timerSpinner;
    private JButton startTimerBtn;
    private JButton pauseTimerBtn;
    private JButton resetTimerBtn;
    private JLabel timerDisplayLabel;
    
    private JPanel lunarPanel;
    private JLabel lunarDateLabel;
    
    // 计时器相关
    private Timer timer;
    private TimerTask updateTask;
    private long startTime;
    private long elapsedTime;
    private boolean isTimerRunning;
    private boolean isCountdownMode;
    private long countdownTarget;
    
    private Theme currentTheme;
    
    public DateTimePanel() {
        setLayout(new GridBagLayout());
        cityClockLabels = new LinkedHashMap<>();
        initComponents();
        startRealTimeUpdates();
    }
    
    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        
        // 1. 大时钟面板
        gbc.gridy = 0;
        add(createBigClockPanel(), gbc);
        
        // 2. 世界时钟面板
        gbc.gridy = 1;
        add(createWorldClocksPanel(), gbc);
        
        // 3. 日期计算面板
        gbc.gridy = 2;
        add(createDateCalcPanel(), gbc);
        
        // 4. 生日计算器面板
        gbc.gridy = 3;
        add(createBirthdayPanel(), gbc);
        
        // 5. 计时器面板
        gbc.gridy = 4;
        add(createTimerPanel(), gbc);
        
        // 6. 农历面板
        gbc.gridy = 5;
        gbc.weighty = 1.0;
        add(createLunarPanel(), gbc);
    }
    
    private JPanel createBigClockPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("当前时间"));
        
        bigClockLabel = new JLabel("", SwingConstants.CENTER);
        bigClockLabel.setFont(new Font(FONT_NAME, Font.BOLD, 48));
        
        toggle1224 = new JToggleButton("12小时制");
        toggle1224.addActionListener(e -> updateClockDisplay());
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(toggle1224);
        
        panel.add(bigClockLabel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createWorldClocksPanel() {
        worldClocksPanel = new JPanel(new BorderLayout());
        worldClocksPanel.setBorder(BorderFactory.createTitledBorder("世界时钟"));
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cityComboBox = new JComboBox<>(TIME_ZONES.keySet().toArray(new String[0]));
        addCityBtn = new JButton("添加");
        removeCityBtn = new JButton("删除选中");
        
        addCityBtn.addActionListener(e -> addCityClock());
        removeCityBtn.addActionListener(e -> removeSelectedCity());
        
        controlPanel.add(new JLabel("选择城市: "));
        controlPanel.add(cityComboBox);
        controlPanel.add(addCityBtn);
        controlPanel.add(removeCityBtn);
        
        cityClocksPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        JScrollPane scrollPane = new JScrollPane(cityClocksPanel);
        scrollPane.setPreferredSize(new Dimension(0, 200));
        
        worldClocksPanel.add(controlPanel, BorderLayout.NORTH);
        worldClocksPanel.add(scrollPane, BorderLayout.CENTER);
        
        return worldClocksPanel;
    }
    
    private void addCityClock() {
        if (cityClockLabels.size() >= 12) {
            JOptionPane.showMessageDialog(this, "最多只能添加12个城市");
            return;
        }
        
        String city = (String) cityComboBox.getSelectedItem();
        if (!cityClockLabels.containsKey(city)) {
            JLabel clockLabel = new JLabel("", SwingConstants.CENTER);
            clockLabel.setFont(new Font(FONT_NAME, Font.PLAIN, 18));
            clockLabel.setBorder(BorderFactory.createTitledBorder(city));
            cityClockLabels.put(city, clockLabel);
            cityClocksPanel.add(clockLabel);
            cityClocksPanel.revalidate();
            cityClocksPanel.repaint();
        }
    }
    
    private void removeSelectedCity() {
        if (cityClockLabels.isEmpty()) return;
        
        String[] cities = cityClockLabels.keySet().toArray(new String[0]);
        String selectedCity = (String) JOptionPane.showInputDialog(
            this, "选择要删除的城市", "删除城市", JOptionPane.QUESTION_MESSAGE,
            null, cities, cities[0]);
        
        if (selectedCity != null && cityClockLabels.containsKey(selectedCity)) {
            cityClocksPanel.remove(cityClockLabels.get(selectedCity));
            cityClockLabels.remove(selectedCity);
            cityClocksPanel.revalidate();
            cityClocksPanel.repaint();
        }
    }
    
    private JPanel createDateCalcPanel() {
        dateCalcPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        dateCalcPanel.setBorder(BorderFactory.createTitledBorder("日期计算"));
        
        SpinnerDateModel model1 = new SpinnerDateModel();
        SpinnerDateModel model2 = new SpinnerDateModel();
        dateSpinner1 = new JSpinner(model1);
        dateSpinner2 = new JSpinner(model2);
        JSpinner.DateEditor editor1 = new JSpinner.DateEditor(dateSpinner1, "yyyy-MM-dd");
        JSpinner.DateEditor editor2 = new JSpinner.DateEditor(dateSpinner2, "yyyy-MM-dd");
        dateSpinner1.setEditor(editor1);
        dateSpinner2.setEditor(editor2);
        
        daysResultLabel = new JLabel("0", SwingConstants.CENTER);
        workdaysResultLabel = new JLabel("0", SwingConstants.CENTER);
        weeksResultLabel = new JLabel("0", SwingConstants.CENTER);
        
        daysResultLabel.setFont(new Font(FONT_NAME, Font.BOLD, 24));
        workdaysResultLabel.setFont(new Font(FONT_NAME, Font.BOLD, 24));
        weeksResultLabel.setFont(new Font(FONT_NAME, Font.BOLD, 24));
        
        ActionListener calcListener = e -> calculateDateDifference();
        dateSpinner1.addChangeListener(e -> calcListener.actionPerformed(null));
        dateSpinner2.addChangeListener(e -> calcListener.actionPerformed(null));
        
        dateCalcPanel.add(new JLabel("开始日期:"));
        dateCalcPanel.add(dateSpinner1);
        dateCalcPanel.add(new JLabel("结束日期:"));
        dateCalcPanel.add(dateSpinner2);
        dateCalcPanel.add(new JLabel("相差天数:"));
        dateCalcPanel.add(daysResultLabel);
        dateCalcPanel.add(new JLabel("工作日数:"));
        dateCalcPanel.add(workdaysResultLabel);
        dateCalcPanel.add(new JLabel("周数:"));
        dateCalcPanel.add(weeksResultLabel);
        
        return dateCalcPanel;
    }
    
    private void calculateDateDifference() {
        Date date1 = (Date) dateSpinner1.getValue();
        Date date2 = (Date) dateSpinner2.getValue();
        
        Instant instant1 = date1.toInstant();
        Instant instant2 = date2.toInstant();
        LocalDate localDate1 = instant1.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate localDate2 = instant2.atZone(ZoneId.systemDefault()).toLocalDate();
        
        // 计算总天数
        long days = Math.abs(ChronoUnit.DAYS.between(localDate1, localDate2));
        daysResultLabel.setText(String.valueOf(days));
        
        // 计算周数
        long weeks = days / 7;
        weeksResultLabel.setText(String.valueOf(weeks));
        
        // 计算工作日
        long workdays = calculateWorkdays(localDate1, localDate2);
        workdaysResultLabel.setText(String.valueOf(workdays));
    }
    
    private long calculateWorkdays(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            LocalDate temp = start;
            start = end;
            end = temp;
        }
        
        long workdays = 0;
        LocalDate current = start;
        
        while (!current.isAfter(end)) {
            DayOfWeek dayOfWeek = current.getDayOfWeek();
            if (dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY) {
                // 检查是否为节假日
                int year = current.getYear();
                if (HOLIDAYS.containsKey(year)) {
                    String dateStr = current.format(DateTimeFormatter.ISO_DATE);
                    if (!HOLIDAYS.get(year).contains(dateStr)) {
                        workdays++;
                    }
                } else {
                    workdays++;
                }
            }
            current = current.plusDays(1);
        }
        
        return workdays;
    }
    
    private JPanel createBirthdayPanel() {
        birthdayPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        birthdayPanel.setBorder(BorderFactory.createTitledBorder("生日计算器"));
        
        JPanel birthdayInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        birthdayInputPanel.add(new JLabel("出生日期: "));
        
        SpinnerDateModel birthdayModel = new SpinnerDateModel();
        birthdaySpinner = new JSpinner(birthdayModel);
        JSpinner.DateEditor birthdayEditor = new JSpinner.DateEditor(birthdaySpinner, "yyyy-MM-dd");
        birthdaySpinner.setEditor(birthdayEditor);
        
        JButton calculateBtn = new JButton("计算");
        calculateBtn.addActionListener(e -> calculateBirthday());
        
        birthdayInputPanel.add(birthdaySpinner);
        birthdayInputPanel.add(calculateBtn);
        
        ageResultLabel = new JLabel("年龄: ", SwingConstants.CENTER);
        ageResultLabel.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        
        countdownLabel = new JLabel("距离下次生日: ", SwingConstants.CENTER);
        countdownLabel.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        
        birthdayPanel.add(birthdayInputPanel);
        birthdayPanel.add(ageResultLabel);
        birthdayPanel.add(countdownLabel);
        
        return birthdayPanel;
    }
    
    private void calculateBirthday() {
        Date birthday = (Date) birthdaySpinner.getValue();
        Instant instant = birthday.toInstant();
        LocalDate birthDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate today = LocalDate.now();
        
        // 计算年龄
        int age = Period.between(birthDate, today).getYears();
        long days = ChronoUnit.DAYS.between(birthDate.withYear(today.getYear()), today);
        if (days < 0) {
            age--;
        }
        
        ageResultLabel.setText("年龄: " + age + "岁零" + days + "天");
        
        // 计算下次生日倒计时
        calculateBirthdayCountdown(birthDate);
    }
    
    private void calculateBirthdayCountdown(LocalDate birthDate) {
        LocalDate today = LocalDate.now();
        LocalDate nextBirthday = birthDate.withYear(today.getYear());
        if (nextBirthday.isBefore(today) || nextBirthday.isEqual(today)) {
            nextBirthday = nextBirthday.plusYears(1);
        }
        
        long daysUntilBirthday = ChronoUnit.DAYS.between(today, nextBirthday);
        countdownLabel.setText("距离下次生日: " + daysUntilBirthday + "天");
    }
    
    private JPanel createTimerPanel() {
        timerPanel = new JPanel(new BorderLayout());
        timerPanel.setBorder(BorderFactory.createTitledBorder("计时器"));
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JLabel hoursLabel = new JLabel("小时: ");
        JSpinner hoursSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
        JLabel minutesLabel = new JLabel("分钟: ");
        JSpinner minutesSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        JLabel secondsLabel = new JLabel("秒: ");
        JSpinner secondsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        
        timerSpinner = hoursSpinner; // 只是为了初始化，实际使用各个spinner
        
        startTimerBtn = new JButton("开始");
        pauseTimerBtn = new JButton("暂停");
        resetTimerBtn = new JButton("重置");
        pauseTimerBtn.setEnabled(false);
        
        startTimerBtn.addActionListener(e -> startTimer(
            (Integer) hoursSpinner.getValue(),
            (Integer) minutesSpinner.getValue(),
            (Integer) secondsSpinner.getValue()
        ));
        pauseTimerBtn.addActionListener(e -> pauseTimer());
        resetTimerBtn.addActionListener(e -> resetTimer());
        
        controlPanel.add(hoursLabel);
        controlPanel.add(hoursSpinner);
        controlPanel.add(minutesLabel);
        controlPanel.add(minutesSpinner);
        controlPanel.add(secondsLabel);
        controlPanel.add(secondsSpinner);
        controlPanel.add(startTimerBtn);
        controlPanel.add(pauseTimerBtn);
        controlPanel.add(resetTimerBtn);
        
        timerDisplayLabel = new JLabel("00:00:00", SwingConstants.CENTER);
        timerDisplayLabel.setFont(new Font(FONT_NAME, Font.BOLD, 36));
        
        timerPanel.add(controlPanel, BorderLayout.NORTH);
        timerPanel.add(timerDisplayLabel, BorderLayout.CENTER);
        
        return timerPanel;
    }
    
    private void startTimer(int hours, int minutes, int seconds) {
        if (updateTask != null) {
            updateTask.cancel();
        }
        
        long totalSeconds = hours * 3600 + minutes * 60 + seconds;
        isCountdownMode = totalSeconds > 0;
        
        if (isCountdownMode) {
            countdownTarget = totalSeconds;
            elapsedTime = totalSeconds;
        } else {
            startTime = System.currentTimeMillis() - elapsedTime * 1000;
        }
        
        isTimerRunning = true;
        startTimerBtn.setEnabled(false);
        pauseTimerBtn.setEnabled(true);
        
        updateTask = new TimerTask() {
            @Override
            public void run() {
                if (isCountdownMode) {
                    elapsedTime--;
                    if (elapsedTime <= 0) {
                        elapsedTime = 0;
                        timerDisplayLabel.setText("00:00:00");
                        JOptionPane.showMessageDialog(DateTimePanel.this, "计时结束！");
                        stopTimer();
                        return;
                    }
                } else {
                    elapsedTime = (System.currentTimeMillis() - startTime) / 1000;
                }
                
                long h = elapsedTime / 3600;
                long m = (elapsedTime % 3600) / 60;
                long s = elapsedTime % 60;
                timerDisplayLabel.setText(String.format("%02d:%02d:%02d", h, m, s));
            }
        };
        
        timer.scheduleAtFixedRate(updateTask, 0, 1000);
    }
    
    private void pauseTimer() {
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
        }
        isTimerRunning = false;
        startTimerBtn.setEnabled(true);
        startTimerBtn.setText("继续");
        pauseTimerBtn.setEnabled(false);
    }
    
    private void resetTimer() {
        stopTimer();
        elapsedTime = 0;
        timerDisplayLabel.setText("00:00:00");
        startTimerBtn.setText("开始");
    }
    
    private void stopTimer() {
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
        }
        isTimerRunning = false;
        startTimerBtn.setEnabled(true);
        pauseTimerBtn.setEnabled(false);
    }
    
    private JPanel createLunarPanel() {
        lunarPanel = new JPanel(new BorderLayout());
        lunarPanel.setBorder(BorderFactory.createTitledBorder("农历信息"));
        
        lunarDateLabel = new JLabel("", SwingConstants.CENTER);
        lunarDateLabel.setFont(new Font(FONT_NAME, Font.PLAIN, 24));
        
        lunarPanel.add(lunarDateLabel, BorderLayout.CENTER);
        
        return lunarPanel;
    }
    
    private void startRealTimeUpdates() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updateClockDisplay();
                updateWorldClocks();
                updateLunarDate();
            }
        }, 0, 1000);
    }
    
    private void updateClockDisplay() {
        Date now = new Date();
        SimpleDateFormat sdf;
        
        if (toggle1224.isSelected()) {
            sdf = new SimpleDateFormat("hh:mm:ss a");
            toggle1224.setText("12小时制");
        } else {
            sdf = new SimpleDateFormat("HH:mm:ss");
            toggle1224.setText("24小时制");
        }
        
        bigClockLabel.setText(sdf.format(now));
    }
    
    private void updateWorldClocks() {
        for (Map.Entry<String, JLabel> entry : cityClockLabels.entrySet()) {
            String city = entry.getKey();
            JLabel label = entry.getValue();
            String timeZoneId = TIME_ZONES.get(city);
            
            ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of(timeZoneId));
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String timeStr = zonedDateTime.format(formatter);
            
            // 检查夏令时
            boolean isDaylight = zonedDateTime.getZone().getRules().isDaylightSavings(zonedDateTime.toInstant());
            String flag = isDaylight ? "☀️" : "🌙";
            
            label.setText(timeStr + " " + flag);
        }
    }
    
    private void updateLunarDate() {
        // 简化的农历显示，实际项目中可以使用更复杂的农历转换库
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DateTimeFormatter.ISO_DATE);
        String weekday = today.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.CHINESE);
        
        // 检查是否为节假日
        int year = today.getYear();
        boolean isHoliday = false;
        if (HOLIDAYS.containsKey(year)) {
            isHoliday = HOLIDAYS.get(year).contains(dateStr);
        }
        
        String lunarInfo = today.getYear() + "年" + today.getMonthValue() + "月" + today.getDayOfMonth() + "日 " + weekday;
        if (isHoliday) {
            lunarDateLabel.setText(lunarInfo + " 🎉 节假日");
            lunarDateLabel.setForeground(Color.RED);
        } else {
            lunarDateLabel.setText(lunarInfo);
            if (currentTheme != null) {
                lunarDateLabel.setForeground(hex2Color(currentTheme.getTextColor()));
            }
        }
    }
    
    public void applyTheme(Theme theme) {
        this.currentTheme = theme;
        
        // 应用主题到所有组件
        Color bgColor = hex2Color(theme.getApplicationBackground());
        Color textColor = hex2Color(theme.getTextColor());
        
        setBackground(bgColor);
        
        // 更新所有面板的背景和标题颜色
        for (Component comp : getComponents()) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                panel.setBackground(bgColor);
                
                if (panel.getBorder() instanceof TitledBorder) {
                    TitledBorder border = (TitledBorder) panel.getBorder();
                    border.setTitleColor(textColor);
                }
            }
        }
        
        // 更新标签颜色
        bigClockLabel.setForeground(textColor);
        daysResultLabel.setForeground(textColor);
        workdaysResultLabel.setForeground(textColor);
        weeksResultLabel.setForeground(textColor);
        ageResultLabel.setForeground(textColor);
        countdownLabel.setForeground(textColor);
        timerDisplayLabel.setForeground(textColor);
        lunarDateLabel.setForeground(textColor);
        
        // 更新按钮和下拉框颜色
        updateComponentColors(toggle1224, theme);
        updateComponentColors(addCityBtn, theme);
        updateComponentColors(removeCityBtn, theme);
        updateComponentColors(cityComboBox, theme);
        updateComponentColors(startTimerBtn, theme);
        updateComponentColors(pauseTimerBtn, theme);
        updateComponentColors(resetTimerBtn, theme);
        
        // 更新城市时钟标签颜色
        for (JLabel label : cityClockLabels.values()) {
            label.setForeground(textColor);
            if (label.getBorder() instanceof TitledBorder) {
                TitledBorder border = (TitledBorder) label.getBorder();
                border.setTitleColor(textColor);
            }
        }
        
        // 重新验证和绘制
        revalidate();
        repaint();
    }
    
    private void updateComponentColors(JComponent component, Theme theme) {
        component.setBackground(hex2Color(theme.getApplicationBackground()));
        component.setForeground(hex2Color(theme.getTextColor()));
        if (component instanceof AbstractButton) {
            AbstractButton button = (AbstractButton) component;
            button.setBackground(hex2Color(theme.getOperatorBackground()));
        }
    }
    
    public void dispose() {
        if (timer != null) {
            timer.cancel();
        }
    }
}