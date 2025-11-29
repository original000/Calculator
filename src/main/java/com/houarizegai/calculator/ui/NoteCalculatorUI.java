package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.util.ColorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.regex.Pattern;

public class NoteCalculatorUI extends JFrame {
    private static final String FONT_NAME = "Comic Sans MS";
    private static final String DOUBLE_OR_NUMBER_REGEX = "([-]?\\d+[.]\\d*)|(\\d+)|(-\\d+)";
    private static final int WINDOW_WIDTH = 280;
    private static final int WINDOW_HEIGHT = 360;
    private static final int BUTTON_WIDTH = 60;
    private static final int BUTTON_HEIGHT = 50;
    private static final int MARGIN_X = 10;
    private static final int MARGIN_Y = 50;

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

    private char selectedOperator = ' ';
    private boolean go = true;
    private boolean addToDisplay = true;
    private double typedValue = 0;

    private JPanel titleBar;
    private JLabel colorSquare;
    private JSlider opacitySlider;
    private JButton pinButton;
    private boolean isPinned = false;

    private static final Color[] CANDY_COLORS = {
            new Color(255, 182, 193), // Pink
            new Color(173, 216, 230), // Light Blue
            new Color(144, 238, 144), // Light Green
            new Color(255, 255, 153), // Light Yellow
            new Color(255, 165, 0),   // Orange
            new Color(230, 230, 250), // Lavender
            new Color(255, 192, 203), // Hot Pink
            new Color(127, 255, 212)  // Aquamarine
    };

    private Color currentColor;
    private static final String CONFIG_FILE = "note_calculators.properties";
    private static int noteCount = 0;
    private final int noteId;

    public NoteCalculatorUI() {
        super("Note Calculator " + ++noteCount);
        this.noteId = noteCount;
        
        initUI();
        initMenu();
        loadConfig();
        saveConfig();
    }

    private void initUI() {
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setUndecorated(true);
        setLayout(null);
        setAlwaysOnTop(isPinned);
        
        // Set random color if not loaded from config
        if (currentColor == null) {
            currentColor = CANDY_COLORS[new Random().nextInt(CANDY_COLORS.length)];
        }
        
        // Title Bar
        titleBar = new JPanel();
        titleBar.setBounds(0, 0, WINDOW_WIDTH, 40);
        titleBar.setBackground(currentColor.darker());
        titleBar.setLayout(new BorderLayout());
        titleBar.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        
        // Color Square
        colorSquare = new JLabel();
        colorSquare.setPreferredSize(new Dimension(30, 30));
        colorSquare.setBackground(currentColor);
        colorSquare.setOpaque(true);
        colorSquare.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        colorSquare.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        // Opacity Slider
        opacitySlider = new JSlider(70, 100, 100);
        opacitySlider.setPreferredSize(new Dimension(80, 30));
        opacitySlider.addChangeListener(e -> {
            float opacity = opacitySlider.getValue() / 100.0f;
            setOpacity(opacity);
            saveConfig();
        });
        
        // Pin Button
        pinButton = new JButton("📌"); // Pushpin emoji
        pinButton.setPreferredSize(new Dimension(30, 30));
        pinButton.setBorderPainted(false);
        pinButton.setFocusPainted(false);
        pinButton.setBackground(currentColor.darker());
        pinButton.addActionListener(e -> togglePin());
        
        // Close Button
        JButton closeButton = new JButton("X");
        closeButton.setPreferredSize(new Dimension(30, 30));
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setBackground(currentColor.darker());
        closeButton.addActionListener(e -> dispose());
        
        // Add components to title bar
        titleBar.add(colorSquare, BorderLayout.WEST);
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(currentColor.darker());
        rightPanel.add(opacitySlider);
        rightPanel.add(pinButton);
        rightPanel.add(closeButton);
        titleBar.add(rightPanel, BorderLayout.EAST);
        
        // Make title bar draggable
        enableDrag();
        
        // Input Screen
        inputScreen = new JTextField("0");
        inputScreen.setBounds(MARGIN_X, MARGIN_Y, WINDOW_WIDTH - 2 * MARGIN_X, 40);
        inputScreen.setEditable(false);
        inputScreen.setBackground(currentColor);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 24));
        inputScreen.setHorizontalAlignment(JTextField.RIGHT);
        
        // Buttons
        int[] columns = {MARGIN_X, MARGIN_X + 70, MARGIN_X + 70 * 2, MARGIN_X + 70 * 3};
        int[] rows = {MARGIN_Y + 50, MARGIN_Y + 50 + 60, MARGIN_Y + 50 + 60 * 2, MARGIN_Y + 50 + 60 * 3, MARGIN_Y + 50 + 60 * 4};
        
        initButtons(columns, rows);
        
        // Add components to window
        add(titleBar);
        add(inputScreen);
        
        getContentPane().setBackground(currentColor);
        setVisible(true);
    }

    private void enableDrag() {
        MouseAdapter dragListener = new MouseAdapter() {
            private int xOffset;
            private int yOffset;

            @Override
            public void mousePressed(MouseEvent e) {
                xOffset = e.getX();
                yOffset = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int x = e.getXOnScreen() - xOffset;
                int y = e.getYOnScreen() - yOffset;
                setLocation(x, y);
                saveConfig();
            }
        };
        
        titleBar.addMouseListener(dragListener);
        titleBar.addMouseMotionListener(dragListener);
    }

    private void togglePin() {
        isPinned = !isPinned;
        setAlwaysOnTop(isPinned);
        pinButton.setText(isPinned ? "📌" : "📌");
        saveConfig();
    }

    private void initButtons(int[] columns, int[] rows) {
        btnC = createButton("C", columns[0], rows[0]);
        btnC.addActionListener(event -> {
            inputScreen.setText("0");
            selectedOperator = ' ';
            typedValue = 0;
            saveConfig();
        });

        btnBack = createButton("<-", columns[1], rows[0]);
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
            saveConfig();
        });

        btnMod = createButton("%", columns[2], rows[0]);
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
            saveConfig();
        });

        btnDiv = createButton("/", columns[3], rows[0]);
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
            saveConfig();
        });

        btn7 = createButton("7", columns[0], rows[1]);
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
            saveConfig();
        });

        btn8 = createButton("8", columns[1], rows[1]);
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
            saveConfig();
        });

        btn9 = createButton("9", columns[2], rows[1]);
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
            saveConfig();
        });

        btnMul = createButton("*", columns[3], rows[1]);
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
            saveConfig();
        });

        btn4 = createButton("4", columns[0], rows[2]);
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
            saveConfig();
        });

        btn5 = createButton("5", columns[1], rows[2]);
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
            saveConfig();
        });

        btn6 = createButton("6", columns[2], rows[2]);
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
            saveConfig();
        });

        btnSub = createButton("-", columns[3], rows[2]);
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
            saveConfig();
        });

        btn1 = createButton("1", columns[0], rows[3]);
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
            saveConfig();
        });

        btn2 = createButton("2", columns[1], rows[3]);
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
            saveConfig();
        });

        btn3 = createButton("3", columns[2], rows[3]);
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
            saveConfig();
        });

        btnAdd = createButton("+", columns[3], rows[3]);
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
            saveConfig();
        });

        btnPoint = createButton(".", columns[0], rows[4]);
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
            saveConfig();
        });

        btn0 = createButton("0", columns[1], rows[4]);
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
            saveConfig();
        });

        btnEqual = createButton("=", columns[2], rows[4]);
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
            saveConfig();
        });
        btnEqual.setSize(2 * BUTTON_WIDTH + 10, BUTTON_HEIGHT);
    }

    private JButton createButton(String label, int x, int y) {
        JButton btn = new JButton(label);
        btn.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        btn.setFont(new Font(FONT_NAME, Font.PLAIN, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusable(false);
        btn.setBackground(currentColor.brighter());
        add(btn);
        return btn;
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
            default:
                return secondNumber;
        }
    }

    private void initMenu() {
        JPopupMenu menu = new JPopupMenu();
        
        // Pin menu item
        JMenuItem pinItem = new JMenuItem("Pin");
        pinItem.addActionListener(e -> togglePin());
        menu.add(pinItem);
        
        // Opacity menu
        JMenu opacityMenu = new JMenu("Opacity");
        for (int i = 70; i <= 100; i += 5) {
            JMenuItem opacityItem = new JMenuItem(i + "%");
            int finalI = i;
            opacityItem.addActionListener(e -> {
                opacitySlider.setValue(finalI);
                setOpacity(finalI / 100.0f);
                saveConfig();
            });
            opacityMenu.add(opacityItem);
        }
        menu.add(opacityMenu);
        
        // Color menu
        JMenu colorMenu = new JMenu("Color");
        String[] colorNames = {"Pink", "Light Blue", "Light Green", "Light Yellow", "Orange", "Lavender", "Hot Pink", "Aquamarine"};
        for (int i = 0; i < CANDY_COLORS.length; i++) {
            JMenuItem colorItem = new JMenuItem(colorNames[i]);
            Color color = CANDY_COLORS[i];
            colorItem.addActionListener(e -> changeColor(color));
            colorMenu.add(colorItem);
        }
        menu.add(colorMenu);
        
        // Close all menu item
        JMenuItem closeAllItem = new JMenuItem("Close All Notes");
        closeAllItem.addActionListener(e -> closeAllNotes());
        menu.add(closeAllItem);
        
        // Send result to main window
        JMenuItem sendToMainItem = new JMenuItem("Send Result to Main Window");
        sendToMainItem.addActionListener(e -> sendResultToMainWindow());
        menu.add(sendToMainItem);
        
        // Add menu to title bar
        titleBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }

    private void changeColor(Color newColor) {
        currentColor = newColor;
        titleBar.setBackground(currentColor.darker());
        colorSquare.setBackground(currentColor);
        inputScreen.setBackground(currentColor);
        getContentPane().setBackground(currentColor);
        
        // Update button backgrounds
        for (Component comp : getContentPane().getComponents()) {
            if (comp instanceof JButton) {
                ((JButton) comp).setBackground(currentColor.brighter());
            }
        }
        
        // Update title bar buttons
        for (Component comp : titleBar.getComponents()) {
            if (comp instanceof JPanel) {
                for (Component innerComp : ((JPanel) comp).getComponents()) {
                    if (innerComp instanceof JButton) {
                        ((JButton) innerComp).setBackground(currentColor.darker());
                    }
                }
            }
        }
        
        saveConfig();
    }

    private void closeAllNotes() {
        Window[] windows = Window.getWindows();
        for (Window window : windows) {
            if (window instanceof NoteCalculatorUI) {
                window.dispose();
            }
        }
    }

    private void sendResultToMainWindow() {
        // This method would send the result to the main calculator window
        // For simplicity, we'll just show a message for now
        JOptionPane.showMessageDialog(this, "Result sent to main window: " + inputScreen.getText());
    }

    private void loadConfig() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            
            // Load position
            String xStr = props.getProperty("note." + noteId + ".x");
            String yStr = props.getProperty("note." + noteId + ".y");
            if (xStr != null && yStr != null) {
                setLocation(Integer.parseInt(xStr), Integer.parseInt(yStr));
            } else {
                setLocationRelativeTo(null);
            }
            
            // Load color
            String colorStr = props.getProperty("note." + noteId + ".color");
            if (colorStr != null) {
                currentColor = ColorUtil.hex2Color(colorStr);
            }
            
            // Load opacity
            String opacityStr = props.getProperty("note." + noteId + ".opacity");
            if (opacityStr != null) {
                int opacity = Integer.parseInt(opacityStr);
                opacitySlider.setValue(opacity);
                setOpacity(opacity / 100.0f);
            }
            
            // Load pinned state
            String pinnedStr = props.getProperty("note." + noteId + ".pinned");
            if (pinnedStr != null) {
                isPinned = Boolean.parseBoolean(pinnedStr);
            }
            
            // Load expression
            String expressionStr = props.getProperty("note." + noteId + ".expression");
            if (expressionStr != null) {
                inputScreen.setText(expressionStr);
            }
            
        } catch (IOException e) {
            // Config file not found, use defaults
            setLocationRelativeTo(null);
        }
    }

    private void saveConfig() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
        } catch (IOException e) {
            // Config file not found, create new
        }
        
        // Save position
        props.setProperty("note." + noteId + ".x", String.valueOf(getX()));
        props.setProperty("note." + noteId + ".y", String.valueOf(getY()));
        
        // Save color
        props.setProperty("note." + noteId + ".color", ColorUtil.color2Hex(currentColor));
        
        // Save opacity
        props.setProperty("note." + noteId + ".opacity", String.valueOf(opacitySlider.getValue()));
        
        // Save pinned state
        props.setProperty("note." + noteId + ".pinned", String.valueOf(isPinned));
        
        // Save expression
        props.setProperty("note." + noteId + ".expression", inputScreen.getText());
        
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "Note Calculator Configurations");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void dispose() {
        saveConfig();
        super.dispose();
    }
}