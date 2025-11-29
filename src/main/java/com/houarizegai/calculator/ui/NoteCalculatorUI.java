package com.houarizegai.calculator.ui;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

public class NoteCalculatorUI extends JFrame {
    private static final String FONT_NAME = "Arial";
    private static final String DOUBLE_OR_NUMBER_REGEX = "([-]?\\d+[.]\\d*)|(\\d+)|(-\\d+)";
    private static final int NOTE_WIDTH = 280;
    private static final int NOTE_HEIGHT = 360;
    private static final int BUTTON_WIDTH = 60;
    private static final int BUTTON_HEIGHT = 50;
    private static final int MARGIN_X = 10;
    private static final int MARGIN_Y = 50;
    
    // 8 candy colors
    private static final Color[] NOTE_COLORS = {
        new Color(255, 193, 193), // Light Red
        new Color(193, 255, 193), // Light Green
        new Color(193, 193, 255), // Light Blue
        new Color(255, 255, 193), // Light Yellow
        new Color(255, 193, 255), // Light Pink
        new Color(193, 255, 255), // Light Cyan
        new Color(255, 222, 173), // Light Orange
        new Color(222, 184, 135)  // Light Brown
    };
    
    private static final java.util.List<NoteCalculatorUI> allNotes = new java.util.ArrayList<NoteCalculatorUI>();
    private static CalculatorUI mainCalculator;
    
    private JTextField inputScreen;
    private JButton btnC, btnBack, btnMod, btnDiv, btnMul, btnSub, btnAdd, btnEqual;
    private JButton btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, btnPoint;
    private JPanel titleBar;
    private JSlider opacitySlider;
    private JButton pinButton;
    private JPanel colorIndicator;
    private Color currentColor;
    private int currentColorIndex = 0;
    private boolean isPinned = false;
    private double opacity = 1.0;
    
    private char selectedOperator = ' ';
    private boolean go = true;
    private boolean addToDisplay = true;
    private double typedValue = 0;
    
    // For dragging window
    private int mouseX, mouseY;
    private boolean isDragging = false;
    
    // Config file path
    private static final String CONFIG_DIR = System.getProperty("user.home") + "/.calculator/";
    private static final String CONFIG_FILE = CONFIG_DIR + "notes_config.json";
    
    public NoteCalculatorUI(CalculatorUI parent) {
        super("Note Calculator");
        mainCalculator = parent;
        allNotes.add(this);
        
        // Random color selection
        currentColorIndex = new Random().nextInt(NOTE_COLORS.length);
        currentColor = NOTE_COLORS[currentColorIndex];
        
        // Set window properties
        setSize(NOTE_WIDTH, NOTE_HEIGHT);
        setUndecorated(true); // No border
        setAlwaysOnTop(false);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Custom close behavior
        
        // Set background opacity
        setBackground(new Color(0, 0, 0, 0)); // Transparent background
        
        // Create content panel
        JPanel contentPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Draw rounded background
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), 
                                      (int)(opacity * 255)));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2d.dispose();
            }
        };
        contentPane.setLayout(null);
        contentPane.setOpaque(false);
        setContentPane(contentPane);
        
        // Create title bar
        createTitleBar();
        
        // Initialize components
        initInputScreen();
        initButtons();
        
        // Add close listener
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveState();
                allNotes.remove(NoteCalculatorUI.this);
                dispose();
            }
        });
        
        // Load state
        loadState();
        
        // Show window
        setVisible(true);
    }
    
    private void createTitleBar() {
        titleBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), 
                                      Math.min(255, (int)(opacity * 255) + 30)));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        titleBar.setBounds(0, 0, NOTE_WIDTH, MARGIN_Y - 10);
        titleBar.setOpaque(false);
        titleBar.setLayout(null);
        titleBar.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        
        // Add drag functionality
        titleBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                isDragging = true;
                mouseX = e.getX();
                mouseY = e.getY();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                isDragging = false;
            }
        });
        
        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (isDragging) {
                    Point loc = getLocation();
                    setLocation(loc.x + e.getX() - mouseX, loc.y + e.getY() - mouseY);
                }
            }
        });
        
        // Add right-click menu
        JPopupMenu popupMenu = createPopupMenu();
        titleBar.setComponentPopupMenu(popupMenu);
        
        // Color indicator
        colorIndicator = new JPanel();
        colorIndicator.setBounds(10, 10, 20, 20);
        colorIndicator.setBackground(currentColor);
        colorIndicator.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        colorIndicator.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    // Left click to change color
                    nextColor();
                }
            }
        });
        titleBar.add(colorIndicator);
        
        // Pin button
        pinButton = new JButton("P");
        pinButton.setBounds(NOTE_WIDTH - 70, 10, 25, 25);
        pinButton.setContentAreaFilled(false);
        pinButton.setBorder(null);
        pinButton.setFocusPainted(false);
        pinButton.setToolTipText("Toggle Always on Top");
        pinButton.addActionListener(e -> togglePin());
        titleBar.add(pinButton);
        
        // Close button
        JButton closeButton = new JButton("X");
        closeButton.setBounds(NOTE_WIDTH - 35, 10, 25, 25);
        closeButton.setContentAreaFilled(false);
        closeButton.setBorder(null);
        closeButton.setFocusPainted(false);
        closeButton.setToolTipText("Close");
        closeButton.addActionListener(e -> {
            saveState();
            allNotes.remove(NoteCalculatorUI.this);
            dispose();
        });
        titleBar.add(closeButton);
        
        // Opacity slider
        opacitySlider = new JSlider(70, 100, 100);
        opacitySlider.setBounds(NOTE_WIDTH - 200, 10, 120, 25);
        opacitySlider.setToolTipText("Opacity: 100%");
        opacitySlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                opacity = opacitySlider.getValue() / 100.0;
                opacitySlider.setToolTipText("Opacity: " + opacitySlider.getValue() + "%");
                repaint();
            }
        });
        titleBar.add(opacitySlider);
        
        add(titleBar);
    }
    
    private JPopupMenu createPopupMenu() {
        JPopupMenu menu = new JPopupMenu();
        
        // Pin menu item
        JCheckBoxMenuItem pinMenuItem = new JCheckBoxMenuItem("Always on Top");
        pinMenuItem.setSelected(isPinned);
        pinMenuItem.addActionListener(e -> togglePin());
        menu.add(pinMenuItem);
        
        // Opacity menu item
        JMenuItem opacityMenuItem = new JMenuItem("Adjust Opacity");
        opacityMenuItem.addActionListener(e -> {
            // Show opacity dialog
            String input = JOptionPane.showInputDialog(this, "Enter opacity (70-100):", (int)(opacity * 100));
            try {
                int value = Integer.parseInt(input);
                if (value >= 70 && value <= 100) {
                    opacity = value / 100.0;
                    opacitySlider.setValue(value);
                    repaint();
                }
            } catch (NumberFormatException ex) {
                // Ignore invalid input
            }
        });
        menu.add(opacityMenuItem);
        
        // Color menu
        JMenu colorMenu = new JMenu("Change Color");
        for (int i = 0; i < NOTE_COLORS.length; i++) {
            final int colorIndex = i;
            JMenuItem colorItem = new JMenuItem("Color " + (i + 1));
            colorItem.addActionListener(e -> {
                currentColorIndex = colorIndex;
                currentColor = NOTE_COLORS[colorIndex];
                colorIndicator.setBackground(currentColor);
                repaint();
            });
            colorMenu.add(colorItem);
        }
        menu.add(colorMenu);
        
        // Separator
        menu.addSeparator();
        
        // Close all menu item
        JMenuItem closeAllMenuItem = new JMenuItem("Close All Notes");
        closeAllMenuItem.addActionListener(e -> closeAllNotes());
        menu.add(closeAllMenuItem);
        
        // Send to main window menu item
        JMenuItem sendToMainMenuItem = new JMenuItem("Send Result to Main Window");
        sendToMainMenuItem.addActionListener(e -> sendResultToMain());
        menu.add(sendToMainMenuItem);
        
        return menu;
    }
    
    private void initInputScreen() {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(MARGIN_X, MARGIN_Y, NOTE_WIDTH - 2 * MARGIN_X, 40);
        inputScreen.setEditable(false);
        inputScreen.setBackground(new Color(0, 0, 0, 0));
        inputScreen.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 24));
        inputScreen.setHorizontalAlignment(SwingConstants.RIGHT);
        add(inputScreen);
    }
    
    private void initButtons() {
        int[] columns = {MARGIN_X, MARGIN_X + BUTTON_WIDTH + 5, MARGIN_X + (BUTTON_WIDTH + 5) * 2, MARGIN_X + (BUTTON_WIDTH + 5) * 3};
        int[] rows = {MARGIN_Y + 50, MARGIN_Y + 50 + BUTTON_HEIGHT + 5, 
                     MARGIN_Y + 50 + (BUTTON_HEIGHT + 5) * 2, MARGIN_Y + 50 + (BUTTON_HEIGHT + 5) * 3};
        
        btnC = createButton("C", columns[0], rows[0], new Color(255, 99, 71, 200));
        btnC.addActionListener(e -> {
            // 完全重置计算器状态
            resetCalculator();
        });
        
        btnBack = createButton("<-", columns[1], rows[0], new Color(255, 99, 71, 200));
        btnBack.addActionListener(e -> {
            String str = inputScreen.getText();
            StringBuilder str2 = new StringBuilder();
            for (int i = 0; i < (str.length() - 1); i++) {
                str2.append(str.charAt(i));
            }
            inputScreen.setText(str2.length() == 0 ? "0" : str2.toString());
        });
        
        btnMod = createButton("%", columns[2], rows[0], new Color(255, 165, 0, 200));
        btnMod.addActionListener(e -> handleOperator('%'));
        
        btnDiv = createButton("/", columns[3], rows[0], new Color(255, 165, 0, 200));
        btnDiv.addActionListener(e -> handleOperator('/'));
        
        btn7 = createButton("7", columns[0], rows[1], new Color(240, 240, 240, 200));
        btn7.addActionListener(e -> appendNumber("7"));
        
        btn8 = createButton("8", columns[1], rows[1], new Color(240, 240, 240, 200));
        btn8.addActionListener(e -> appendNumber("8"));
        
        btn9 = createButton("9", columns[2], rows[1], new Color(240, 240, 240, 200));
        btn9.addActionListener(e -> appendNumber("9"));
        
        btnMul = createButton("*", columns[3], rows[1], new Color(255, 165, 0, 200));
        btnMul.addActionListener(e -> handleOperator('*'));
        
        btn4 = createButton("4", columns[0], rows[2], new Color(240, 240, 240, 200));
        btn4.addActionListener(e -> appendNumber("4"));
        
        btn5 = createButton("5", columns[1], rows[2], new Color(240, 240, 240, 200));
        btn5.addActionListener(e -> appendNumber("5"));
        
        btn6 = createButton("6", columns[2], rows[2], new Color(240, 240, 240, 200));
        btn6.addActionListener(e -> appendNumber("6"));
        
        btnSub = createButton("-", columns[3], rows[2], new Color(255, 165, 0, 200));
        btnSub.addActionListener(e -> handleOperator('-'));
        
        btn1 = createButton("1", columns[0], rows[3], new Color(240, 240, 240, 200));
        btn1.addActionListener(e -> appendNumber("1"));
        
        btn2 = createButton("2", columns[1], rows[3], new Color(240, 240, 240, 200));
        btn2.addActionListener(e -> appendNumber("2"));
        
        btn3 = createButton("3", columns[2], rows[3], new Color(240, 240, 240, 200));
        btn3.addActionListener(e -> appendNumber("3"));
        
        btnAdd = createButton("+", columns[3], rows[3], new Color(255, 165, 0, 200));
        btnAdd.addActionListener(e -> handleOperator('+'));
        
        // Bottom buttons
        btnPoint = createButton(".", columns[0], rows[3] + BUTTON_HEIGHT + 5, new Color(240, 240, 240, 200));
        btnPoint.addActionListener(e -> appendDecimal());
        
        btn0 = createButton("0", columns[1], rows[3] + BUTTON_HEIGHT + 5, new Color(240, 240, 240, 200));
        btn0.addActionListener(e -> appendNumber("0"));
        
        btnEqual = createButton("=", columns[2], rows[3] + BUTTON_HEIGHT + 5, new Color(70, 130, 180, 200));
        btnEqual.setSize(2 * BUTTON_WIDTH + 5, BUTTON_HEIGHT);
        btnEqual.addActionListener(e -> handleEquals());
    }
    
    private JButton createButton(String label, int x, int y, Color bgColor) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        btn.setBackground(bgColor);
        add(btn);
        return btn;
    }
    
    private void appendNumber(String number) {
        // 修复：确保数字能正确显示
        if (!addToDisplay || selectedOperator == '=' || inputScreen.getText().equals("0")) {
            // 开始新的计算、刚按了等号，或者当前显示为0，替换为新数字
            inputScreen.setText(number);
            addToDisplay = true;
            if (selectedOperator == '=') {
                selectedOperator = ' ';
                typedValue = 0;
            }
            go = true;
        } else if (addToDisplay) {
            // 追加数字
            inputScreen.setText(inputScreen.getText() + number);
            go = true;
        }
    }
    
    private void appendDecimal() {
        // 修复：确保小数点功能正常
        if (!addToDisplay || selectedOperator == '=') {
            inputScreen.setText("0.");
            addToDisplay = true;
            if (selectedOperator == '=') {
                selectedOperator = ' ';
                typedValue = 0;
            }
        } else if (addToDisplay) {
            if (!inputScreen.getText().contains(".")) {
                inputScreen.setText(inputScreen.getText() + ".");
            }
        }
        go = true;
    }
    
    private void handleOperator(char operator) {
        try {
            // 修复：改进计算逻辑，确保结果正确显示
            double currentValue = Double.parseDouble(inputScreen.getText());
            
            if (go && selectedOperator != ' ') {
                // 计算并显示结果
                typedValue = calculate(typedValue, currentValue, selectedOperator);
            } else {
                // 首次输入运算符时，保存当前值
                typedValue = currentValue;
            }
            
            // 格式化并显示结果
            if (typedValue == Math.floor(typedValue) && !Double.isInfinite(typedValue)) {
                inputScreen.setText(String.valueOf((int) typedValue));
            } else {
                inputScreen.setText(String.valueOf(typedValue));
            }
            
            selectedOperator = operator;
            go = false;
            addToDisplay = false;
        } catch (NumberFormatException e) {
            // 处理可能的格式错误
            inputScreen.setText("0");
            resetCalculator();
        }
    }
    
    private void handleEquals() {
        try {
            // 修复：确保等号计算正确执行并显示结果
            if (go && selectedOperator != ' ') {
                double currentValue = Double.parseDouble(inputScreen.getText());
                typedValue = calculate(typedValue, currentValue, selectedOperator);
                
                // 格式化并显示结果
                if (typedValue == Math.floor(typedValue) && !Double.isInfinite(typedValue)) {
                    inputScreen.setText(String.valueOf((int) typedValue));
                } else {
                    inputScreen.setText(String.valueOf(typedValue));
                }
            }
            selectedOperator = '=';
            addToDisplay = false;
            go = false;
        } catch (NumberFormatException e) {
            // 处理可能的格式错误
            inputScreen.setText("0");
            resetCalculator();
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
                if (secondNumber == 0) {
                    // 处理除以零的情况
                    inputScreen.setText("Error");
                    resetCalculator();
                    return 0;
                }
                return firstNumber / secondNumber;
            case '%':
                return firstNumber % secondNumber;
            default:
                return secondNumber;
        }
    }
    
    // 添加重置方法以确保状态一致
    private void resetCalculator() {
        inputScreen.setText("0");
        selectedOperator = ' ';
        typedValue = 0;
        go = true;
        addToDisplay = true;
    }
    
    private void nextColor() {
        currentColorIndex = (currentColorIndex + 1) % NOTE_COLORS.length;
        currentColor = NOTE_COLORS[currentColorIndex];
        colorIndicator.setBackground(currentColor);
        repaint();
    }
    
    private void togglePin() {
        isPinned = !isPinned;
        setAlwaysOnTop(isPinned);
        if (titleBar.getComponentPopupMenu() != null) {
            JCheckBoxMenuItem pinItem = (JCheckBoxMenuItem) 
                ((JPopupMenu) titleBar.getComponentPopupMenu()).getComponent(0);
            pinItem.setSelected(isPinned);
        }
    }
    
    private void saveState() {
        try {
            // Ensure config directory exists
            Files.createDirectories(Paths.get(CONFIG_DIR));
            
            // Read existing config
            java.util.List<String> notesConfig = new java.util.ArrayList<String>();
            if (Files.exists(Paths.get(CONFIG_FILE))) {
            notesConfig = Files.readAllLines(Paths.get(CONFIG_FILE));
        }
            
            // Create config string for current note
            String configLine = String.format("%d,%d,%d,%f,%s,%s", 
                getX(), getY(), currentColorIndex, opacity, 
                isPinned ? "pinned" : "", inputScreen.getText());
            
            // Check if config for this window already exists
            boolean updated = false;
            for (int i = 0; i < notesConfig.size(); i++) {
                if (notesConfig.get(i).contains(inputScreen.getText())) {
                    notesConfig.set(i, configLine);
                    updated = true;
                    break;
                }
            }
            
            if (!updated) {
                notesConfig.add(configLine);
            }
            
            // Write config file
            Files.write(Paths.get(CONFIG_FILE), notesConfig);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void loadState() {
        try {
            if (Files.exists(Paths.get(CONFIG_FILE))) {
                java.util.List<String> notesConfig = Files.readAllLines(Paths.get(CONFIG_FILE));
                // Randomly select a config to load
                if (!notesConfig.isEmpty()) {
                    String[] parts = notesConfig.get(new Random().nextInt(notesConfig.size())).split(",");
                    if (parts.length >= 5) {
                        try {
                            int x = Integer.parseInt(parts[0]);
                            int y = Integer.parseInt(parts[1]);
                            currentColorIndex = Integer.parseInt(parts[2]);
                            opacity = Double.parseDouble(parts[3]);
                            
                            // Set window position
                            setLocation(x, y);
                            
                            // Set color
                            currentColor = NOTE_COLORS[currentColorIndex];
                            colorIndicator.setBackground(currentColor);
                            
                            // Set opacity
                            opacitySlider.setValue((int)(opacity * 100));
                            
                            // Set pinned state
                            if (parts.length >= 6 && parts[4].equals("pinned")) {
                                togglePin();
                            }
                            
                            // Set displayed text
                            if (parts.length >= 7 && !parts[5].isEmpty()) {
                                inputScreen.setText(parts[5]);
                            }
                        } catch (NumberFormatException e) {
                            // Ignore invalid config
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void loadSavedNotes(CalculatorUI parent) {
        try {
            if (Files.exists(Paths.get(CONFIG_FILE))) {
                java.util.List<String> notesConfig = Files.readAllLines(Paths.get(CONFIG_FILE));
                for (String config : notesConfig) {
                    String[] parts = config.split(",");
                    if (parts.length >= 5) {
                        try {
                            NoteCalculatorUI note = new NoteCalculatorUI(parent);
                            int x = Integer.parseInt(parts[0]);
                            int y = Integer.parseInt(parts[1]);
                            int colorIndex = Integer.parseInt(parts[2]);
                            double opac = Double.parseDouble(parts[3]);
                            
                            note.setLocation(x, y);
                            note.currentColorIndex = colorIndex;
                            note.currentColor = NOTE_COLORS[colorIndex];
                            note.colorIndicator.setBackground(note.currentColor);
                            note.opacity = opac;
                            note.opacitySlider.setValue((int)(opac * 100));
                            
                            if (parts.length >= 6 && parts[4].equals("pinned")) {
                                note.togglePin();
                            }
                            
                            if (parts.length >= 7 && !parts[5].isEmpty()) {
                                note.inputScreen.setText(parts[5]);
                            }
                            
                            note.repaint();
                        } catch (NumberFormatException e) {
                            // Ignore invalid config
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void closeAllNotes() {
        java.util.List<NoteCalculatorUI> notesToClose = new java.util.ArrayList<NoteCalculatorUI>(allNotes);
        for (NoteCalculatorUI note : notesToClose) {
            note.saveState();
            note.dispose();
        }
        allNotes.clear();
    }
    
    private void sendResultToMain() {
        if (mainCalculator != null) {
            mainCalculator.setInputText(inputScreen.getText());
        }
    }
    
    public static java.util.List<NoteCalculatorUI> getAllNotes() {
        return allNotes;
    }
}