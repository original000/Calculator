package com.houarizegai.calculator.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.prefs.Preferences;
import java.util.regex.Pattern;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

public class NoteCalculator extends JFrame {
    private static final String FONT_NAME = "Comic Sans MS";
    private static final String DOUBLE_OR_NUMBER_REGEX = "([-]?\\d+[.]\\d*)|(\\d+)|(-\\d+)";
    private static final int WINDOW_WIDTH = 280;
    private static final int WINDOW_HEIGHT = 360;
    private static final int BUTTON_WIDTH = 60;
    private static final int BUTTON_HEIGHT = 50;
    private static final int MARGIN_X = 10;
    private static final int MARGIN_Y = 40;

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
    private JLabel colorIndicator;
    private JSlider opacitySlider;
    private JButton btnPin;
    private boolean isPinned = false;

    private static final Color[] CANDY_COLORS = {
            new Color(255, 182, 193), // Pink
            new Color(173, 216, 230), // Light Blue
            new Color(144, 238, 144), // Light Green
            new Color(255, 255, 153), // Light Yellow
            new Color(255, 165, 0),   // Orange
            new Color(204, 153, 255), // Light Purple
            new Color(255, 192, 203), // Hot Pink
            new Color(176, 224, 230)  // Powder Blue
    };

    private Color currentColor;
    private Preferences prefs;
    private static int noteCount = 0;
    private final int noteId;

    public NoteCalculator() {
        noteId = noteCount++;
        prefs = Preferences.userNodeForPackage(NoteCalculator.class).node("note" + noteId);

        setTitle("Note Calculator");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setUndecorated(true);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Set default color before initializing components
        currentColor = new Color(255, 182, 193); // Light pink as default

        initTitleBar();
        initInputScreen();
        initButtons();

        // Load saved state after initializing all components
        loadState();

        setVisible(true);
    }

    private void initTitleBar() {
        titleBar = new JPanel();
        titleBar.setBounds(0, 0, WINDOW_WIDTH, 30);
        titleBar.setBackground(currentColor);
        titleBar.setLayout(null);

        // Color indicator
        colorIndicator = new JLabel();
        colorIndicator.setBounds(5, 5, 20, 20);
        colorIndicator.setBackground(currentColor.darker());
        colorIndicator.setOpaque(true);
        colorIndicator.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        colorIndicator.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                changeColor();
            }
        });
        titleBar.add(colorIndicator);

        // Pin button
        btnPin = new JButton("📌");
        btnPin.setBounds(WINDOW_WIDTH - 80, 5, 25, 20);
        btnPin.setFont(new Font("Arial", Font.PLAIN, 12));
        btnPin.setBorderPainted(false);
        btnPin.setFocusPainted(false);
        btnPin.setBackground(currentColor);
        btnPin.addActionListener(e -> togglePin());
        titleBar.add(btnPin);

        // Opacity slider
        opacitySlider = new JSlider(70, 100, (int) (getOpacity() * 100));
        opacitySlider.setBounds(WINDOW_WIDTH - 50, 5, 45, 20);
        opacitySlider.setOpaque(false);
        opacitySlider.setMajorTickSpacing(10);
        opacitySlider.setMinorTickSpacing(5);
        opacitySlider.setPaintTicks(true);
        opacitySlider.setPaintLabels(false);
        opacitySlider.addChangeListener(e -> {
            setOpacity((float) (opacitySlider.getValue() / 100.0));
        });
        titleBar.add(opacitySlider);

        // Close button
        JButton btnClose = new JButton("X");
        btnClose.setBounds(WINDOW_WIDTH - 30, 5, 20, 20);
        btnClose.setFont(new Font("Arial", Font.BOLD, 12));
        btnClose.setBorderPainted(false);
        btnClose.setFocusPainted(false);
        btnClose.setBackground(currentColor);
        btnClose.addActionListener(e -> dispose());
        titleBar.add(btnClose);

        // Make title bar draggable
        final Point[] initialClick = new Point[1];
        titleBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                initialClick[0] = e.getPoint();
                getComponentAt(initialClick[0]);
            }
        });

        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int thisX = getLocation().x;
                int thisY = getLocation().y;
                int xMoved = e.getX() - initialClick[0].x;
                int yMoved = e.getY() - initialClick[0].y;
                int newX = thisX + xMoved;
                int newY = thisY + yMoved;
                setLocation(newX, newY);
            }
        });

        // Right-click menu
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem pinItem = new JMenuItem("Toggle Pin");
        pinItem.addActionListener(e -> togglePin());
        popupMenu.add(pinItem);

        JMenuItem colorItem = new JMenuItem("Change Color");
        colorItem.addActionListener(e -> changeColor());
        popupMenu.add(colorItem);

        JMenuItem closeAllItem = new JMenuItem("Close All Notes");
        closeAllItem.addActionListener(e -> closeAllNotes());
        popupMenu.add(closeAllItem);

        JMenuItem sendToMainItem = new JMenuItem("Send Result to Main Window");
        sendToMainItem.addActionListener(e -> sendResultToMain());
        popupMenu.add(sendToMainItem);

        titleBar.setComponentPopupMenu(popupMenu);

        add(titleBar);
    }

    private void initInputScreen() {
        inputScreen = new JTextField("0");
        inputScreen.setBounds(MARGIN_X, MARGIN_Y, WINDOW_WIDTH - 2 * MARGIN_X, 40);
        inputScreen.setEditable(false);
        inputScreen.setBackground(Color.WHITE);
        inputScreen.setFont(new Font(FONT_NAME, Font.PLAIN, 24));
        add(inputScreen);
    }

    private void initButtons() {
        int[] columns = {MARGIN_X, MARGIN_X + 70, MARGIN_X + 70 * 2, MARGIN_X + 70 * 3};
        int[] rows = {MARGIN_Y + 50, MARGIN_Y + 50 + 60, MARGIN_Y + 50 + 60 * 2, MARGIN_Y + 50 + 60 * 3, MARGIN_Y + 50 + 60 * 4};

        btnC = createButton("C", columns[0], rows[0]);
        btnC.addActionListener(e -> {
            inputScreen.setText("0");
            selectedOperator = ' ';
            typedValue = 0;
        });

        btnBack = createButton("<-", columns[1], rows[0]);
        btnBack.addActionListener(e -> {
            String str = inputScreen.getText();
            StringBuilder str2 = new StringBuilder();
            for (int i = 0; i < str.length() - 1; i++) {
                str2.append(str.charAt(i));
            }
            inputScreen.setText(str2.length() == 0 ? "0" : str2.toString());
        });

        btnMod = createButton("%", columns[2], rows[0]);
        btnMod.addActionListener(e -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()) || !go)
                return;

            typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
            inputScreen.setText(formatResult(typedValue));
            selectedOperator = '%';
            go = false;
            addToDisplay = false;
        });

        btnDiv = createButton("/", columns[3], rows[0]);
        btnDiv.addActionListener(e -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                inputScreen.setText(formatResult(typedValue));
                selectedOperator = '/';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '/';
            }
        });

        btn7 = createButton("7", columns[0], rows[1]);
        btn7.addActionListener(e -> appendNumber("7"));

        btn8 = createButton("8", columns[1], rows[1]);
        btn8.addActionListener(e -> appendNumber("8"));

        btn9 = createButton("9", columns[2], rows[1]);
        btn9.addActionListener(e -> appendNumber("9"));

        btnMul = createButton("*", columns[3], rows[1]);
        btnMul.addActionListener(e -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                inputScreen.setText(formatResult(typedValue));
                selectedOperator = '*';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '*';
            }
        });

        btn4 = createButton("4", columns[0], rows[2]);
        btn4.addActionListener(e -> appendNumber("4"));

        btn5 = createButton("5", columns[1], rows[2]);
        btn5.addActionListener(e -> appendNumber("5"));

        btn6 = createButton("6", columns[2], rows[2]);
        btn6.addActionListener(e -> appendNumber("6"));

        btnSub = createButton("-", columns[3], rows[2]);
        btnSub.addActionListener(e -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                inputScreen.setText(formatResult(typedValue));
                selectedOperator = '-';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '-';
            }
        });

        btn1 = createButton("1", columns[0], rows[3]);
        btn1.addActionListener(e -> appendNumber("1"));

        btn2 = createButton("2", columns[1], rows[3]);
        btn2.addActionListener(e -> appendNumber("2"));

        btn3 = createButton("3", columns[2], rows[3]);
        btn3.addActionListener(e -> appendNumber("3"));

        btnAdd = createButton("+", columns[3], rows[3]);
        btnAdd.addActionListener(e -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()))
                return;

            if (go) {
                typedValue = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
                inputScreen.setText(formatResult(typedValue));
                selectedOperator = '+';
                go = false;
                addToDisplay = false;
            } else {
                selectedOperator = '+';
            }
        });

        btn0 = createButton("0", columns[0], rows[4]);
        btn0.addActionListener(e -> appendNumber("0"));

        btnPoint = createButton(".", columns[1], rows[4]);
        btnPoint.addActionListener(e -> {
            if (addToDisplay && !inputScreen.getText().contains(".")) {
                inputScreen.setText(inputScreen.getText() + ".");
            } else if (!addToDisplay) {
                inputScreen.setText("0.");
                addToDisplay = true;
            }
            go = true;
        });

        btnEqual = createButton("=", columns[2], rows[4], 130, BUTTON_HEIGHT);
        btnEqual.setBackground(Color.BLUE);
        btnEqual.setForeground(Color.WHITE);
        btnEqual.addActionListener(e -> {
            if (!Pattern.matches(DOUBLE_OR_NUMBER_REGEX, inputScreen.getText()) || !go)
                return;

            double result = calculate(typedValue, Double.parseDouble(inputScreen.getText()), selectedOperator);
            inputScreen.setText(formatResult(result));
            selectedOperator = ' ';
            typedValue = 0;
            go = false;
            addToDisplay = false;
        });
    }

    private JButton createButton(String text, int x, int y) {
        return createButton(text, x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    private JButton createButton(String text, int x, int y, int width, int height) {
        JButton button = new JButton(text);
        button.setBounds(x, y, width, height);
        button.setFont(new Font(FONT_NAME, Font.PLAIN, 18));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBackground(Color.WHITE);
        add(button);
        return button;
    }

    private void appendNumber(String number) {
        if (addToDisplay) {
            if (Pattern.matches("[0]*", inputScreen.getText())) {
                inputScreen.setText(number);
            } else {
                inputScreen.setText(inputScreen.getText() + number);
            }
        } else {
            inputScreen.setText(number);
            addToDisplay = true;
        }
        go = true;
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

    private String formatResult(double result) {
        if (Pattern.matches("[-]?[\\d]+[.][0]*", String.valueOf(result))) {
            return String.valueOf((int) result);
        } else {
            return String.valueOf(result);
        }
    }

    private void changeColor() {
        Random random = new Random();
        Color newColor;
        do {
            newColor = CANDY_COLORS[random.nextInt(CANDY_COLORS.length)];
        } while (newColor.equals(currentColor));

        currentColor = newColor;
        titleBar.setBackground(currentColor);
        colorIndicator.setBackground(currentColor.darker());
        btnPin.setBackground(currentColor);
        repaint();
    }

    private void togglePin() {
        isPinned = !isPinned;
        setAlwaysOnTop(isPinned);
        btnPin.setText(isPinned ? "📏" : "📌");
    }

    private void closeAllNotes() {
        Window[] windows = Window.getWindows();
        for (Window window : windows) {
            if (window instanceof NoteCalculator) {
                window.dispose();
            }
        }
    }

    private void sendResultToMain() {
        // This method would need to be implemented to send result to main window
        // For now, we'll just show a message
        JOptionPane.showMessageDialog(this, "Result: " + inputScreen.getText());
    }

    private void loadState() {
        // Load position
        int x = prefs.getInt("x", (int) (Math.random() * (Toolkit.getDefaultToolkit().getScreenSize().width - WINDOW_WIDTH)));
        int y = prefs.getInt("y", (int) (Math.random() * (Toolkit.getDefaultToolkit().getScreenSize().height - WINDOW_HEIGHT)));
        setLocation(x, y);

        // Load color
        String colorHex = prefs.get("color", null);
        if (colorHex != null) {
            currentColor = hex2Color(colorHex);
        } else {
            currentColor = CANDY_COLORS[new Random().nextInt(CANDY_COLORS.length)];
        }

        // Load opacity
        double opacity = prefs.getDouble("opacity", 0.9);
        setOpacity((float) opacity);

        // Load expression
        String expression = prefs.get("expression", "0");
        inputScreen.setText(expression);

        // Load pinned state
        isPinned = prefs.getBoolean("pinned", false);
        setAlwaysOnTop(isPinned);
    }

    @Override
    public void dispose() {
        // Save state
        prefs.putInt("x", getLocation().x);
        prefs.putInt("y", getLocation().y);
        prefs.put("color", String.format("%02x%02x%02x", currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue()));
        prefs.putDouble("opacity", getOpacity());
        prefs.put("expression", inputScreen.getText());
        prefs.putBoolean("pinned", isPinned);

        super.dispose();
    }
}