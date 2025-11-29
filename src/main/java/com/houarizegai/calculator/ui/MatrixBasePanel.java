package com.houarizegai.calculator.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.regex.Pattern;

public class MatrixBasePanel extends JPanel {
    private static final String FONT_NAME = "Comic Sans MS";
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.0000");
    private static final Pattern DOUBLE_REGEX = Pattern.compile("([-]?\\d+[.]\\d*)|(\\d+)|(-\\d+)");

    // Matrix components
    private JTable matrixATable;
    private JTable matrixBTable;
    private JTable matrixResultTable;
    private DefaultTableModel matrixAModel;
    private DefaultTableModel matrixBModel;
    private DefaultTableModel matrixResultModel;
    private JButton btnAddMatrix;
    private JButton btnSubMatrix;
    private JButton btnMulMatrix;
    private JButton btnTransposeA;
    private JButton btnTransposeB;
    private JButton btnInverseA;
    private JButton btnInverseB;
    private JButton btnDeterminantA;
    private JButton btnDeterminantB;
    private JButton btnRankA;
    private JButton btnRankB;
    private JButton btnAdjointA;
    private JButton btnAdjointB;
    private JButton btnCopyResult;
    private JButton btnSendToMain;

    // Base components
    private JTextArea binTextArea;
    private JTextArea octTextArea;
    private JTextArea decTextArea;
    private JTextArea hexTextArea;
    private JComboBox<String> bitSizeComboBox;
    private JCheckBox signedCheckBox;
    private JCheckBox floatCheckBox;
    private JButton btnAnd;
    private JButton btnOr;
    private JButton btnXor;
    private JButton btnNot;
    private JButton btnLeftShift;
    private JButton btnRightShift;

    public MatrixBasePanel() {
        setLayout(new BorderLayout());

        // Create split pane for matrix and base sections
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setResizeWeight(0.5);

        // Add matrix panel to left
        splitPane.setLeftComponent(createMatrixPanel());

        // Add base panel to right
        splitPane.setRightComponent(createBasePanel());

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createMatrixPanel() {
        JPanel matrixPanel = new JPanel();
        matrixPanel.setLayout(new BorderLayout());
        matrixPanel.setBorder(BorderFactory.createTitledBorder("Matrix Calculator (4x4)"));

        // Create matrix input panel
        JPanel matrixInputPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        matrixInputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Matrix A
        JPanel matrixAPanel = new JPanel(new BorderLayout());
        matrixAPanel.setBorder(BorderFactory.createTitledBorder("Matrix A"));
        matrixAModel = new DefaultTableModel(4, 4);
        matrixATable = new JTable(matrixAModel);
        matrixATable.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
        matrixATable.setRowHeight(30);
        matrixAPanel.add(new JScrollPane(matrixATable), BorderLayout.CENTER);

        // Matrix B
        JPanel matrixBPanel = new JPanel(new BorderLayout());
        matrixBPanel.setBorder(BorderFactory.createTitledBorder("Matrix B"));
        matrixBModel = new DefaultTableModel(4, 4);
        matrixBTable = new JTable(matrixBModel);
        matrixBTable.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
        matrixBTable.setRowHeight(30);
        matrixBPanel.add(new JScrollPane(matrixBTable), BorderLayout.CENTER);

        matrixInputPanel.add(matrixAPanel);
        matrixInputPanel.add(matrixBPanel);

        // Create matrix operations panel
        JPanel matrixOpsPanel = new JPanel(new GridLayout(3, 5, 5, 5));
        matrixOpsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        btnAddMatrix = createMatrixButton("+");
        btnSubMatrix = createMatrixButton("-");
        btnMulMatrix = createMatrixButton("×");
        btnTransposeA = createMatrixButton("Transpose A");
        btnTransposeB = createMatrixButton("Transpose B");
        btnInverseA = createMatrixButton("Inverse A");
        btnInverseB = createMatrixButton("Inverse B");
        btnDeterminantA = createMatrixButton("Det A");
        btnDeterminantB = createMatrixButton("Det B");
        btnRankA = createMatrixButton("Rank A");
        btnRankB = createMatrixButton("Rank B");
        btnAdjointA = createMatrixButton("Adjoint A");
        btnAdjointB = createMatrixButton("Adjoint B");

        matrixOpsPanel.add(btnAddMatrix);
        matrixOpsPanel.add(btnSubMatrix);
        matrixOpsPanel.add(btnMulMatrix);
        matrixOpsPanel.add(btnTransposeA);
        matrixOpsPanel.add(btnTransposeB);
        matrixOpsPanel.add(btnInverseA);
        matrixOpsPanel.add(btnInverseB);
        matrixOpsPanel.add(btnDeterminantA);
        matrixOpsPanel.add(btnDeterminantB);
        matrixOpsPanel.add(btnRankA);
        matrixOpsPanel.add(btnAdjointA);
        matrixOpsPanel.add(btnAdjointB);

        // Create matrix result panel
        JPanel matrixResultPanel = new JPanel(new BorderLayout());
        matrixResultPanel.setBorder(BorderFactory.createTitledBorder("Result"));
        matrixResultPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        matrixResultModel = new DefaultTableModel(4, 4) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        matrixResultTable = new JTable(matrixResultModel);
        matrixResultTable.setFont(new Font(FONT_NAME, Font.PLAIN, 16));
        matrixResultTable.setRowHeight(30);
        matrixResultPanel.add(new JScrollPane(matrixResultTable), BorderLayout.CENTER);

        // Create result action panel
        JPanel resultActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnCopyResult = createMatrixButton("Copy Result");
        btnSendToMain = createMatrixButton("Send to Main");
        resultActionPanel.add(btnCopyResult);
        resultActionPanel.add(btnSendToMain);
        matrixResultPanel.add(resultActionPanel, BorderLayout.SOUTH);

        // Add all components to matrix panel
        matrixPanel.add(matrixInputPanel, BorderLayout.NORTH);
        matrixPanel.add(matrixOpsPanel, BorderLayout.CENTER);
        matrixPanel.add(matrixResultPanel, BorderLayout.SOUTH);

        // Add action listeners
        addMatrixActionListeners();

        return matrixPanel;
    }

    private JButton createMatrixButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusable(false);
        return button;
    }

    private void addMatrixActionListeners() {
        btnAddMatrix.addActionListener(e -> performMatrixOperation(Operation.ADD));
        btnSubMatrix.addActionListener(e -> performMatrixOperation(Operation.SUBTRACT));
        btnMulMatrix.addActionListener(e -> performMatrixOperation(Operation.MULTIPLY));
        btnTransposeA.addActionListener(e -> transposeMatrix(matrixATable, matrixResultTable));
        btnTransposeB.addActionListener(e -> transposeMatrix(matrixBTable, matrixResultTable));
        btnInverseA.addActionListener(e -> inverseMatrix(matrixATable, matrixResultTable));
        btnInverseB.addActionListener(e -> inverseMatrix(matrixBTable, matrixResultTable));
        btnDeterminantA.addActionListener(e -> calculateDeterminant(matrixATable));
        btnDeterminantB.addActionListener(e -> calculateDeterminant(matrixBTable));
        btnRankA.addActionListener(e -> calculateRank(matrixATable));
        btnRankB.addActionListener(e -> calculateRank(matrixBTable));
        btnAdjointA.addActionListener(e -> calculateAdjoint(matrixATable, matrixResultTable));
        btnAdjointB.addActionListener(e -> calculateAdjoint(matrixBTable, matrixResultTable));
        btnCopyResult.addActionListener(e -> copyMatrixResult());
        btnSendToMain.addActionListener(e -> sendMatrixResultToMain());
    }

    private enum Operation { ADD, SUBTRACT, MULTIPLY }

    private void performMatrixOperation(Operation operation) {
        double[][] matrixA = getMatrixFromTable(matrixATable);
        double[][] matrixB = getMatrixFromTable(matrixBTable);
        double[][] result = new double[4][4];

        if (matrixA == null || matrixB == null) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in all matrix cells", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        switch (operation) {
            case ADD:
                for (int i = 0; i < 4; i++) {
                    for (int j = 0; j < 4; j++) {
                        result[i][j] = matrixA[i][j] + matrixB[i][j];
                    }
                }
                break;
            case SUBTRACT:
                for (int i = 0; i < 4; i++) {
                    for (int j = 0; j < 4; j++) {
                        result[i][j] = matrixA[i][j] - matrixB[i][j];
                    }
                }
                break;
            case MULTIPLY:
                for (int i = 0; i < 4; i++) {
                    for (int j = 0; j < 4; j++) {
                        result[i][j] = 0;
                        for (int k = 0; k < 4; k++) {
                            result[i][j] += matrixA[i][k] * matrixB[k][j];
                        }
                    }
                }
                break;
        }

        setMatrixToTable(result, matrixResultTable);
    }

    private double[][] getMatrixFromTable(JTable table) {
        double[][] matrix = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                Object value = table.getValueAt(i, j);
                if (value == null || value.toString().trim().isEmpty()) {
                    matrix[i][j] = 0;
                } else if (DOUBLE_REGEX.matcher(value.toString().trim()).matches()) {
                    matrix[i][j] = Double.parseDouble(value.toString().trim());
                } else {
                    return null;
                }
            }
        }
        return matrix;
    }

    private void setMatrixToTable(double[][] matrix, JTable table) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                table.setValueAt(DECIMAL_FORMAT.format(matrix[i][j]), i, j);
            }
        }
    }

    private void transposeMatrix(JTable inputTable, JTable resultTable) {
        double[][] matrix = getMatrixFromTable(inputTable);
        if (matrix == null) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in all matrix cells", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double[][] transposed = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                transposed[i][j] = matrix[j][i];
            }
        }

        setMatrixToTable(transposed, resultTable);
    }

    private void inverseMatrix(JTable inputTable, JTable resultTable) {
        double[][] matrix = getMatrixFromTable(inputTable);
        if (matrix == null) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in all matrix cells", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double determinant = calculateDeterminant(matrix);
        if (Math.abs(determinant) < 1e-9) {
            JOptionPane.showMessageDialog(this, "Matrix is singular, cannot compute inverse", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double[][] adjoint = calculateAdjoint(matrix);
        double[][] inverse = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                inverse[i][j] = adjoint[i][j] / determinant;
            }
        }

        setMatrixToTable(inverse, resultTable);
    }

    private double calculateDeterminant(JTable inputTable) {
        double[][] matrix = getMatrixFromTable(inputTable);
        if (matrix == null) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in all matrix cells", "Error", JOptionPane.ERROR_MESSAGE);
            return 0;
        }

        double determinant = calculateDeterminant(matrix);
        JOptionPane.showMessageDialog(this, "Determinant: " + DECIMAL_FORMAT.format(determinant), "Determinant Result", JOptionPane.INFORMATION_MESSAGE);
        return determinant;
    }

    private double calculateDeterminant(double[][] matrix) {
        // Only implemented for 4x4 matrix
        if (matrix.length != 4 || matrix[0].length != 4) {
            return 0;
        }

        // Using expansion by minors for 4x4 matrix
        return matrix[0][0] * calculateMinor(matrix, 0, 0) - 
               matrix[0][1] * calculateMinor(matrix, 0, 1) + 
               matrix[0][2] * calculateMinor(matrix, 0, 2) - 
               matrix[0][3] * calculateMinor(matrix, 0, 3);
    }

    private double calculateMinor(double[][] matrix, int row, int col) {
        // Calculate minor for 4x4 matrix
        double[][] minor = new double[3][3];
        int minorRow = 0, minorCol = 0;

        for (int i = 0; i < 4; i++) {
            if (i == row) continue;
            minorCol = 0;
            for (int j = 0; j < 4; j++) {
                if (j == col) continue;
                minor[minorRow][minorCol] = matrix[i][j];
                minorCol++;
            }
            minorRow++;
        }

        // Calculate determinant of 3x3 minor
        return minor[0][0] * (minor[1][1] * minor[2][2] - minor[1][2] * minor[2][1]) - 
               minor[0][1] * (minor[1][0] * minor[2][2] - minor[1][2] * minor[2][0]) + 
               minor[0][2] * (minor[1][0] * minor[2][1] - minor[1][1] * minor[2][0]);
    }

    private int calculateRank(JTable inputTable) {
        double[][] matrix = getMatrixFromTable(inputTable);
        if (matrix == null) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in all matrix cells", "Error", JOptionPane.ERROR_MESSAGE);
            return 0;
        }

        // Simple rank calculation using row echelon form (for 4x4 matrix)
        double[][] rref = new double[4][4];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(matrix[i], 0, rref[i], 0, 4);
        }

        int rank = 0;
        boolean[] rowUsed = new boolean[4];

        for (int col = 0; col < 4 && rank < 4; col++) {
            int pivot = -1;
            for (int row = 0; row < 4; row++) {
                if (!rowUsed[row] && Math.abs(rref[row][col]) > 1e-9) {
                    pivot = row;
                    break;
                }
            }

            if (pivot == -1) continue;

            rowUsed[pivot] = true;
            rank++;

            // Normalize pivot row
            double pivotVal = rref[pivot][col];
            for (int j = col; j < 4; j++) {
                rref[pivot][j] /= pivotVal;
            }

            // Eliminate other rows
            for (int row = 0; row < 4; row++) {
                if (row != pivot && Math.abs(rref[row][col]) > 1e-9) {
                    double factor = rref[row][col];
                    for (int j = col; j < 4; j++) {
                        rref[row][j] -= factor * rref[pivot][j];
                    }
                }
            }
        }

        JOptionPane.showMessageDialog(this, "Rank: " + rank, "Rank Result", JOptionPane.INFORMATION_MESSAGE);
        return rank;
    }

    private void calculateAdjoint(JTable inputTable, JTable resultTable) {
        double[][] matrix = getMatrixFromTable(inputTable);
        if (matrix == null) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in all matrix cells", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double[][] adjoint = calculateAdjoint(matrix);
        setMatrixToTable(adjoint, resultTable);
    }

    private double[][] calculateAdjoint(double[][] matrix) {
        double[][] adjoint = new double[4][4];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                // Calculate cofactor
                double minor = calculateMinor(matrix, i, j);
                double cofactor = Math.pow(-1, i + j) * minor;
                adjoint[j][i] = cofactor; // Transpose
            }
        }

        return adjoint;
    }

    private void copyMatrixResult() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                Object value = matrixResultTable.getValueAt(i, j);
                sb.append(value != null ? value.toString() : "0.0000").append("\t");
            }
            sb.append("\n");
        }

        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(sb.toString()), null);
        JOptionPane.showMessageDialog(this, "Matrix result copied to clipboard", "Copy Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    private void sendMatrixResultToMain() {
        // This method will be implemented when integrating with main calculator
        JOptionPane.showMessageDialog(this, "Send to main calculator functionality will be implemented later", "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createBasePanel() {
        JPanel basePanel = new JPanel();
        basePanel.setLayout(new BorderLayout());
        basePanel.setBorder(BorderFactory.createTitledBorder("Base Converter"));

        // Create base input panel
        JPanel baseInputPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        baseInputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Binary
        JPanel binPanel = new JPanel(new BorderLayout());
        binPanel.setBorder(BorderFactory.createTitledBorder("Binary (Bin)"));
        binTextArea = createBaseTextArea();
        binPanel.add(new JScrollPane(binTextArea), BorderLayout.CENTER);

        // Octal
        JPanel octPanel = new JPanel(new BorderLayout());
        octPanel.setBorder(BorderFactory.createTitledBorder("Octal (Oct)"));
        octTextArea = createBaseTextArea();
        octPanel.add(new JScrollPane(octTextArea), BorderLayout.CENTER);

        // Decimal
        JPanel decPanel = new JPanel(new BorderLayout());
        decPanel.setBorder(BorderFactory.createTitledBorder("Decimal (Dec)"));
        decTextArea = createBaseTextArea();
        decPanel.add(new JScrollPane(decTextArea), BorderLayout.CENTER);

        // Hexadecimal
        JPanel hexPanel = new JPanel(new BorderLayout());
        hexPanel.setBorder(BorderFactory.createTitledBorder("Hexadecimal (Hex)"));
        hexTextArea = createBaseTextArea();
        hexPanel.add(new JScrollPane(hexTextArea), BorderLayout.CENTER);

        baseInputPanel.add(binPanel);
        baseInputPanel.add(octPanel);
        baseInputPanel.add(decPanel);
        baseInputPanel.add(hexPanel);

        // Create base options panel
        JPanel baseOptionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baseOptionsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        bitSizeComboBox = new JComboBox<>(new String[]{"8-bit", "16-bit", "32-bit", "64-bit"});
        bitSizeComboBox.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        signedCheckBox = new JCheckBox("Signed");
        signedCheckBox.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        floatCheckBox = new JCheckBox("Float");
        floatCheckBox.setFont(new Font(FONT_NAME, Font.PLAIN, 14));

        baseOptionsPanel.add(new JLabel("Bit Size: "));
        baseOptionsPanel.add(bitSizeComboBox);
        baseOptionsPanel.add(Box.createHorizontalStrut(20));
        baseOptionsPanel.add(signedCheckBox);
        baseOptionsPanel.add(Box.createHorizontalStrut(20));
        baseOptionsPanel.add(floatCheckBox);

        // Create base operations panel
        JPanel baseOpsPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        baseOpsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        btnAnd = createBaseButton("AND");
        btnOr = createBaseButton("OR");
        btnXor = createBaseButton("XOR");
        btnNot = createBaseButton("NOT");
        btnLeftShift = createBaseButton("<<");
        btnRightShift = createBaseButton(">>");

        baseOpsPanel.add(btnAnd);
        baseOpsPanel.add(btnOr);
        baseOpsPanel.add(btnXor);
        baseOpsPanel.add(btnNot);
        baseOpsPanel.add(btnLeftShift);
        baseOpsPanel.add(btnRightShift);

        // Add all components to base panel
        basePanel.add(baseInputPanel, BorderLayout.NORTH);
        basePanel.add(baseOptionsPanel, BorderLayout.CENTER);
        basePanel.add(baseOpsPanel, BorderLayout.SOUTH);

        // Add action listeners
        addBaseActionListeners();

        return basePanel;
    }

    private JTextArea createBaseTextArea() {
        JTextArea textArea = new JTextArea(5, 20);
        textArea.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        return textArea;
    }

    private JButton createBaseButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(FONT_NAME, Font.PLAIN, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusable(false);
        return button;
    }

    private void addBaseActionListeners() {
        // Add document listeners for real-time conversion
        binTextArea.getDocument().addDocumentListener(new BaseDocumentListener(2));
        octTextArea.getDocument().addDocumentListener(new BaseDocumentListener(8));
        decTextArea.getDocument().addDocumentListener(new BaseDocumentListener(10));
        hexTextArea.getDocument().addDocumentListener(new BaseDocumentListener(16));

        // Add action listeners for buttons
        btnAnd.addActionListener(e -> performBitOperation(BitOperation.AND));
        btnOr.addActionListener(e -> performBitOperation(BitOperation.OR));
        btnXor.addActionListener(e -> performBitOperation(BitOperation.XOR));
        btnNot.addActionListener(e -> performBitOperation(BitOperation.NOT));
        btnLeftShift.addActionListener(e -> performBitOperation(BitOperation.LEFT_SHIFT));
        btnRightShift.addActionListener(e -> performBitOperation(BitOperation.RIGHT_SHIFT));

        // Add listeners for options
        bitSizeComboBox.addActionListener(e -> updateAllBases());
        signedCheckBox.addActionListener(e -> updateAllBases());
        floatCheckBox.addActionListener(e -> updateAllBases());
    }

    private class BaseDocumentListener implements javax.swing.event.DocumentListener {
        private final int base;

        public BaseDocumentListener(int base) {
            this.base = base;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            updateFromBase(base);
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            updateFromBase(base);
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            updateFromBase(base);
        }
    }

    private void updateFromBase(int base) {
        String text = getTextFromBase(base);
        if (text.trim().isEmpty()) {
            clearAllBases();
            return;
        }

        try {
            long value = Long.parseLong(text.trim(), base);
            updateAllBasesFromValue(value);
        } catch (NumberFormatException ex) {
            // Invalid input, do not update other bases
        }
    }

    private String getTextFromBase(int base) {
        switch (base) {
            case 2: return binTextArea.getText();
            case 8: return octTextArea.getText();
            case 10: return decTextArea.getText();
            case 16: return hexTextArea.getText();
            default: return "";
        }
    }

    private void updateAllBasesFromValue(long value) {
        // Update all bases except the one that triggered the update
        binTextArea.setText(Long.toBinaryString(value));
        octTextArea.setText(Long.toOctalString(value));
        decTextArea.setText(Long.toString(value));
        hexTextArea.setText(Long.toHexString(value).toUpperCase());
    }

    private void clearAllBases() {
        binTextArea.setText("");
        octTextArea.setText("");
        decTextArea.setText("");
        hexTextArea.setText("");
    }

    private void updateAllBases() {
        // Get current value from decimal
        String decText = decTextArea.getText().trim();
        if (decText.isEmpty()) {
            clearAllBases();
            return;
        }

        try {
            long value = Long.parseLong(decText);
            updateAllBasesFromValue(value);
        } catch (NumberFormatException ex) {
            // Invalid decimal input, do not update
        }
    }

    private enum BitOperation { AND, OR, XOR, NOT, LEFT_SHIFT, RIGHT_SHIFT }

    private void performBitOperation(BitOperation operation) {
        // This is a simplified implementation for demonstration
        // In a real implementation, you would get two values from input
        String decText = decTextArea.getText().trim();
        if (decText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a value in decimal", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            long value = Long.parseLong(decText);
            long result = 0;

            switch (operation) {
                case NOT:
                    result = ~value;
                    break;
                case LEFT_SHIFT:
                    result = value << 1;
                    break;
                case RIGHT_SHIFT:
                    result = value >> 1;
                    break;
                default:
                    // For AND, OR, XOR we need two values
                    JOptionPane.showMessageDialog(this, "Please enter two values for this operation", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
            }

            updateAllBasesFromValue(result);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
