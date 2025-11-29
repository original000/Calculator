package com.houarizegai.calculator.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import com.toedter.calendar.JDateChooser;

public class DateAndTimeUI extends JPanel {
    private static final String FONT_NAME = "Comic Sans MS";
    private JLabel lblCurrentTime;
    private Timer timer;
    private Timer stopwatchTimer;
    private long startTime;
    private long elapsedTime;
    private boolean isPaused;
    private long countdownTime;

    public DateAndTimeUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // 1. 顶部当前本地时间超大数字时钟
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        lblCurrentTime = new JLabel();
        lblCurrentTime.setFont(new Font(FONT_NAME, Font.PLAIN, 48));
        lblCurrentTime.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblCurrentTime, gbc);

        // 2. 世界时钟区
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        JPanel worldClockPanel = new JPanel();
        worldClockPanel.setBorder(BorderFactory.createTitledBorder("World Clock"));
        worldClockPanel.setLayout(new GridLayout(3, 4, 5, 5));
        // 这里简化处理，只添加几个示例城市
        String[] cities = {"New York", "London", "Tokyo", "Paris", "Berlin", "Moscow", "Beijing", "Sydney", "Los Angeles", "Chicago", "Toronto", "Vancouver"};
        for (String city : cities) {
            JLabel cityClock = new JLabel();
            cityClock.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
            cityClock.setHorizontalAlignment(SwingConstants.CENTER);
            worldClockPanel.add(cityClock);
        }
        add(worldClockPanel, gbc);

        // 3. 日期计算
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JPanel dateCalculationPanel = new JPanel();
        dateCalculationPanel.setBorder(BorderFactory.createTitledBorder("Date Calculation"));
        dateCalculationPanel.setLayout(new GridLayout(4, 2, 5, 5));
        JDateChooser dateChooser1 = new JDateChooser();
        JDateChooser dateChooser2 = new JDateChooser();
        JLabel lblDaysDifference = new JLabel("Days Difference: 0");
        lblDaysDifference.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        JLabel lblWorkDaysDifference = new JLabel("Work Days Difference: 0");
        lblWorkDaysDifference.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        JLabel lblWeeksDifference = new JLabel("Weeks Difference: 0");
        lblWeeksDifference.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        JButton btnCalculateDifference = new JButton("Calculate Difference");
        btnCalculateDifference.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Date startDate = dateChooser1.getDate();
                Date endDate = dateChooser2.getDate();
                if (startDate == null || endDate == null) {
                    JOptionPane.showMessageDialog(DateAndTimeUI.this, "Please select both dates", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Calculate days difference
                long diffMillis = Math.abs(endDate.getTime() - startDate.getTime());
                long daysDifference = diffMillis / (1000 * 60 * 60 * 24);
                lblDaysDifference.setText("Days Difference: " + daysDifference);

                // Calculate weeks difference
                long weeksDifference = daysDifference / 7;
                lblWeeksDifference.setText("Weeks Difference: " + weeksDifference);

                // Calculate work days difference
                Calendar startCal = Calendar.getInstance();
                startCal.setTime(startDate);
                Calendar endCal = Calendar.getInstance();
                endCal.setTime(endDate);

                if (startCal.after(endCal)) {
                    Calendar temp = startCal;
                    startCal = endCal;
                    endCal = temp;
                }

                int workDays = 0;
                while (startCal.before(endCal)) {
                    int dayOfWeek = startCal.get(Calendar.DAY_OF_WEEK);
                    if (dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY) {
                        workDays++;
                    }
                    startCal.add(Calendar.DAY_OF_MONTH, 1);
                }
                lblWorkDaysDifference.setText("Work Days Difference: " + workDays);
            }
        });
        dateCalculationPanel.add(new JLabel("Start Date:"));
        dateCalculationPanel.add(dateChooser1);
        dateCalculationPanel.add(new JLabel("End Date:"));
        dateCalculationPanel.add(dateChooser2);
        dateCalculationPanel.add(btnCalculateDifference);
        dateCalculationPanel.add(new JLabel()); // 空标签占位
        dateCalculationPanel.add(lblDaysDifference);
        dateCalculationPanel.add(lblWorkDaysDifference);
        dateCalculationPanel.add(lblWeeksDifference);
        add(dateCalculationPanel, gbc);

        // 4. 生日/纪念日年龄精确计算器
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel birthdayPanel = new JPanel();
        birthdayPanel.setBorder(BorderFactory.createTitledBorder("Birthday/Anniversary Calculator"));
        birthdayPanel.setLayout(new GridLayout(4, 2, 5, 5));
        JDateChooser birthdayChooser = new JDateChooser();
        JLabel lblAge = new JLabel("Age: 0 years 0 months 0 days");
        lblAge.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        JLabel lblCountdown = new JLabel("Next Birthday: 0 days 0 hours 0 minutes 0 seconds");
        lblCountdown.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
        JButton btnCalculateAge = new JButton("Calculate Age");
        btnCalculateAge.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Date birthdayDate = birthdayChooser.getDate();
                if (birthdayDate == null) {
                    JOptionPane.showMessageDialog(DateAndTimeUI.this, "Please select your birthday", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Calendar now = Calendar.getInstance();
                Calendar birthday = Calendar.getInstance();
                birthday.setTime(birthdayDate);

                int years = now.get(Calendar.YEAR) - birthday.get(Calendar.YEAR);
                int months = now.get(Calendar.MONTH) - birthday.get(Calendar.MONTH);
                int days = now.get(Calendar.DAY_OF_MONTH) - birthday.get(Calendar.DAY_OF_MONTH);

                if (days < 0) {
                    months--;
                    Calendar temp = Calendar.getInstance();
                    temp.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), 0);
                    days += temp.get(Calendar.DAY_OF_MONTH);
                }

                if (months < 0) {
                    years--;
                    months += 12;
                }

                lblAge.setText("Age: " + years + " years " + months + " months " + days + " days");
            }
        });
        birthdayPanel.add(new JLabel("Birthday:"));
        birthdayPanel.add(birthdayChooser);
        birthdayPanel.add(btnCalculateAge);
        birthdayPanel.add(new JLabel()); // 空标签占位
        birthdayPanel.add(lblAge);
        birthdayPanel.add(lblCountdown);
        add(birthdayPanel, gbc);

        // 5. 倒计时/正计时器
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JPanel timerPanel = new JPanel();
        timerPanel.setBorder(BorderFactory.createTitledBorder("Timer/Stopwatch"));
        timerPanel.setLayout(new GridLayout(3, 4, 5, 5));
        JLabel lblTimer = new JLabel("00:00:00");
        lblTimer.setFont(new Font(FONT_NAME, Font.PLAIN, 36));
        lblTimer.setHorizontalAlignment(SwingConstants.CENTER);
        JButton btnStart = new JButton("Start");
        JButton btnPause = new JButton("Pause");
        JButton btnReset = new JButton("Reset");
        JTextField tfHours = new JTextField(2);
        JTextField tfMinutes = new JTextField(2);
        JTextField tfSeconds = new JTextField(2);
        JRadioButton rbCountdown = new JRadioButton("Countdown");
        JRadioButton rbStopwatch = new JRadioButton("Stopwatch");
        ButtonGroup bgTimerType = new ButtonGroup();
        bgTimerType.add(rbCountdown);
        bgTimerType.add(rbStopwatch);
        rbStopwatch.setSelected(true);

        stopwatchTimer = new Timer(1000, null);
        startTime = 0;
        elapsedTime = 0;
        isPaused = false;
        countdownTime = 0;

        btnStart.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (rbCountdown.isSelected()) {
                    if (countdownTime == 0) {
                        try {
                            int hours = tfHours.getText().isEmpty() ? 0 : Integer.parseInt(tfHours.getText());
                            int minutes = tfMinutes.getText().isEmpty() ? 0 : Integer.parseInt(tfMinutes.getText());
                            int seconds = tfSeconds.getText().isEmpty() ? 0 : Integer.parseInt(tfSeconds.getText());
                            countdownTime = (hours * 3600 + minutes * 60 + seconds) * 1000;
                            if (countdownTime == 0) {
                                JOptionPane.showMessageDialog(DateAndTimeUI.this, "Please enter a valid countdown time", "Error", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(DateAndTimeUI.this, "Please enter valid numbers for time", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                    if (isPaused) {
                        startTime = System.currentTimeMillis() - elapsedTime;
                    } else {
                        startTime = System.currentTimeMillis();
                    }
                } else {
                    if (isPaused) {
                        startTime = System.currentTimeMillis() - elapsedTime;
                    } else {
                        startTime = System.currentTimeMillis();
                        elapsedTime = 0;
                    }
                }

                stopwatchTimer.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (rbCountdown.isSelected()) {
                            long remainingTime = countdownTime - (System.currentTimeMillis() - startTime);
                            if (remainingTime <= 0) {
                                remainingTime = 0;
                                stopwatchTimer.stop();
                                JOptionPane.showMessageDialog(DateAndTimeUI.this, "Countdown finished!", "Countdown", JOptionPane.INFORMATION_MESSAGE);
                            }
                            long hours = remainingTime / (1000 * 60 * 60);
                            long minutes = (remainingTime % (1000 * 60 * 60)) / (1000 * 60);
                            long seconds = (remainingTime % (1000 * 60)) / 1000;
                            lblTimer.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
                        } else {
                            elapsedTime = System.currentTimeMillis() - startTime;
                            long hours = elapsedTime / (1000 * 60 * 60);
                            long minutes = (elapsedTime % (1000 * 60 * 60)) / (1000 * 60);
                            long seconds = (elapsedTime % (1000 * 60)) / 1000;
                            lblTimer.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
                        }
                    }
                });

                stopwatchTimer.start();
                isPaused = false;
                btnStart.setEnabled(false);
                btnPause.setEnabled(true);
            }
        });

        btnPause.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopwatchTimer.stop();
                isPaused = true;
                btnStart.setEnabled(true);
                btnPause.setEnabled(false);
            }
        });

        btnReset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopwatchTimer.stop();
                elapsedTime = 0;
                countdownTime = 0;
                isPaused = false;
                lblTimer.setText("00:00:00");
                btnStart.setEnabled(true);
                btnPause.setEnabled(false);
            }
        });

        timerPanel.add(new JLabel("Hours:"));
        timerPanel.add(tfHours);
        timerPanel.add(new JLabel("Minutes:"));
        timerPanel.add(tfMinutes);
        timerPanel.add(new JLabel("Seconds:"));
        timerPanel.add(tfSeconds);
        timerPanel.add(rbCountdown);
        timerPanel.add(rbStopwatch);
        timerPanel.add(lblTimer);
        timerPanel.add(btnStart);
        timerPanel.add(btnPause);
        timerPanel.add(btnReset);
        add(timerPanel, gbc);

        // 6. 农历显示 + 节假日高亮
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        JPanel lunarPanel = new JPanel();
        lunarPanel.setBorder(BorderFactory.createTitledBorder("Lunar Calendar"));
        lunarPanel.setLayout(new GridLayout(2, 1, 5, 5));
        JLabel lblLunarDate = new JLabel("Lunar Date: ");
        lblLunarDate.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        JLabel lblHoliday = new JLabel("Holiday: ");
        lblHoliday.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        lunarPanel.add(lblLunarDate);
        lunarPanel.add(lblHoliday);
        add(lunarPanel, gbc);

        // Update lunar date and holiday
        updateLunarDate(lblLunarDate, lblHoliday);

        // 实时更新时间
        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateCurrentTime();
                updateWorldClocks(worldClockPanel);
                updateCountdown(birthdayChooser, lblCountdown);
                updateLunarDate(lblLunarDate, lblHoliday);
            }
        });
        timer.start();
    }

    private void updateCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        lblCurrentTime.setText(sdf.format(new Date()));
    }

    private void updateWorldClocks(JPanel worldClockPanel) {
        Component[] components = worldClockPanel.getComponents();
        String[] cities = {"New York", "London", "Tokyo", "Paris", "Berlin", "Moscow", "Beijing", "Sydney", "Los Angeles", "Chicago", "Toronto", "Vancouver"};
        String[] timezones = {"America/New_York", "Europe/London", "Asia/Tokyo", "Europe/Paris", "Europe/Berlin", "Europe/Moscow", "Asia/Shanghai", "Australia/Sydney", "America/Los_Angeles", "America/Chicago", "America/Toronto", "America/Vancouver"};
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");

        for (int i = 0; i < components.length && i < cities.length && i < timezones.length; i++) {
            if (components[i] instanceof JLabel) {
                JLabel lbl = (JLabel) components[i];
                sdf.setTimeZone(TimeZone.getTimeZone(timezones[i]));
                lbl.setText(cities[i] + ": " + sdf.format(new Date()));
            }
        }
    }

    private void updateCountdown(JDateChooser birthdayChooser, JLabel lblCountdown) {
        if (birthdayChooser.getDate() == null) return;

        Calendar now = Calendar.getInstance();
        Calendar birthday = Calendar.getInstance();
        birthday.setTime(birthdayChooser.getDate());
        birthday.set(now.get(Calendar.YEAR), birthday.get(Calendar.MONTH), birthday.get(Calendar.DAY_OF_MONTH));

        if (birthday.before(now)) {
            birthday.add(Calendar.YEAR, 1);
        }

        long diffMillis = birthday.getTimeInMillis() - now.getTimeInMillis();
        long days = diffMillis / (1000 * 60 * 60 * 24);
        long hours = (diffMillis % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60);
        long minutes = (diffMillis % (1000 * 60 * 60)) / (1000 * 60);
        long seconds = (diffMillis % (1000 * 60)) / 1000;

        lblCountdown.setText("Next Birthday: " + days + " days " + hours + " hours " + minutes + " minutes " + seconds + " seconds");
    }

    private void updateLunarDate(JLabel lblLunarDate, JLabel lblHoliday) {
        // Simplified lunar date calculation (just for demonstration)
        // In real application, you should use a proper lunar calendar library
        Calendar now = Calendar.getInstance();
        int year = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH) + 1;
        int day = now.get(Calendar.DAY_OF_MONTH);

        // Simplified lunar date (not accurate)
        String[] lunarMonths = {"正月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "十一月", "腊月"};
        String[] lunarDays = {"初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
                "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
                "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"};

        // Assume lunar month is same as Gregorian month for demonstration
        // Assume lunar day is same as Gregorian day for demonstration
        String lunarDate = year + "年" + lunarMonths[month - 1] + lunarDays[day - 1];
        lblLunarDate.setText("Lunar Date: " + lunarDate);

        // Simplified holiday check
        String holiday = "";
        if (month == 1 && day == 1) {
            holiday = "New Year's Day";
        } else if (month == 2 && day == 14) {
            holiday = "Valentine's Day";
        } else if (month == 5 && day == 1) {
            holiday = "Labor Day";
        } else if (month == 10 && day == 1) {
            holiday = "National Day";
        } else if (month == 12 && day == 25) {
            holiday = "Christmas Day";
        }
        lblHoliday.setText("Holiday: " + holiday);
    }

    @Override
    public void setBackground(Color bg) {
        super.setBackground(bg);
        for (Component component : getComponents()) {
            if (component instanceof JPanel) {
                component.setBackground(bg);
                for (Component child : ((JPanel) component).getComponents()) {
                    child.setBackground(bg);
                }
            } else {
                component.setBackground(bg);
            }
        }
    }

    @Override
    public void setForeground(Color fg) {
        super.setForeground(fg);
        for (Component component : getComponents()) {
            component.setForeground(fg);
            if (component instanceof JPanel) {
                for (Component child : ((JPanel) component).getComponents()) {
                    child.setForeground(fg);
                }
            }
        }
    }
}