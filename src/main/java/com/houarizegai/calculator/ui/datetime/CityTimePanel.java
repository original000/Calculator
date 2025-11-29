package com.houarizegai.calculator.ui.datetime;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.TimeZone;

public class CityTimePanel extends JPanel {
    private String timeZone;
    private JLabel timeLabel;
    private JLabel cityLabel;
    private JLabel timezoneLabel;
    private JButton removeButton;
    
    public CityTimePanel(String timeZone) {
        this.timeZone = timeZone;
        initComponents();
        updateTime();
    }
    
    private void initComponents() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        setPreferredSize(new Dimension(650, 60));
        
        // City name (extract from timezone)
        String cityName = getCityNameFromTimezone(timeZone);
        cityLabel = new JLabel(cityName);
        cityLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        // Flag icon placeholder
        JLabel flagLabel = new JLabel("🏳"); // Default flag placeholder
        flagLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        
        // Timezone info
        timezoneLabel = new JLabel(timeZone);
        timezoneLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Time display
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        // Remove button
        removeButton = new JButton("×");
        removeButton.setPreferredSize(new Dimension(30, 30));
        removeButton.addActionListener(e -> {
            // Get parent panel and remove this panel
            if (getParent() != null) {
                ((Container)getParent()).remove(this);
                getParent().revalidate();
                getParent().repaint();
            }
        });
        
        add(flagLabel);
        add(cityLabel);
        add(timezoneLabel);
        add(Box.createHorizontalGlue());
        add(timeLabel);
        add(removeButton);
    }
    
    private String getCityNameFromTimezone(String timezone) {
        // Extract city name from timezone, e.g., "Asia/Shanghai" -> "Shanghai"
        String[] parts = timezone.split("/");
        if (parts.length > 1) {
            return parts[1].replace('_', ' ');
        }
        return timezone;
    }
    
    public void updateTime() {
        try {
            // Get current time in the specified timezone
            ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of(timeZone));
            
            // Format time with timezone offset and daylight saving info
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String timeStr = zonedDateTime.format(formatter);
            String offset = zonedDateTime.format(DateTimeFormatter.ofPattern("XXX"));
            boolean isDaylightSavings = zonedDateTime.getZone().getRules().isDaylightSavings(zonedDateTime.toInstant());
            
            timeLabel.setText(timeStr + " " + offset + (isDaylightSavings ? " (DST)" : ""));
            
        } catch (Exception e) {
            timeLabel.setText("Error");
        }
    }
    
    public String getTimeZone() {
        return timeZone;
    }
}