package com.houarizegai.calculator.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

public class MatrixBasePanel extends JPanel {
    // Matrix variables
    private JTable matrixATable;
    private JTable matrixBTable;
    private JTable resultMatrixTable;
    private DefaultTableModel matrixAModel;
    private DefaultTableModel matrixBModel;
    private DefaultTableModel resultMatrixModel;

    // Base converter variables
    private JTextArea binaryTextArea;
    private JTextArea octalTextArea;
    private JTextArea decimalTextArea;
    private JTextArea hexTextArea;
    private JComboBox<String> bitSizeComboBox;
    private JComboBox<String> operationComboBox;

    private String lastUpdatedField = "decimal"; // Track which field was last updated

    public MatrixBasePanel() {
        setLayout(new BorderLayout());

        // Create split pane to divide matrix and base converter sections
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.5); // Equal initial size

        // Add matrix panel to left side
        splitPane.setLeftComponent(createMatrixPanel());

        // Add base converter panel to right side
        splitPane.setRightComponent(createBaseConverterPanel());

        add(splitPane, BorderLayout.CENTER);
    }

    // Create matrix operation panel
    private JPanel createMatrixPanel() {
        JPanel matrixPanel = new JPanel();
        matrixPanel.setLayout(new BorderLayout());

        // Create title label
        JLabel matrixTitle = new JLabel("4×4 Matrix Calculator", SwingConstants.CENTER);
        matrixTitle.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        matrixPanel.add(matrixTitle, BorderLayout.NORTH);

        // Create input matrices panel
        JPanel inputMatricesPanel = new JPanel();
        inputMatricesPanel.setLayout(new GridLayout(1, 2, 10, 10));

        // Matrix A
        JPanel matrixAPanel = new JPanel();
        matrixAPanel.setLayout(new BorderLayout());
        JLabel matrixALabel = new JLabel("Matrix A", SwingConstants.CENTER);
        matrixALabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
        matrixAPanel.add(matrixALabel, BorderLayout.NORTH);

        matrixAModel = new DefaultTableModel(4, 4);
        matrixATable = new JTable(matrixAModel);
        matrixATable.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        matrixATable.setRowHeight(25);
        JScrollPane matrixAScroll = new JScrollPane(matrixATable);
        matrixAPanel.add(matrixAScroll, BorderLayout.CENTER);

        // Matrix B
        JPanel matrixBPanel = new JPanel();
        matrixBPanel.setLayout(new BorderLayout());
        JLabel matrixBLabel = new JLabel("Matrix B", SwingConstants.CENTER);
        matrixBLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
        matrixBPanel.add(matrixBLabel, BorderLayout.NORTH);

        matrixBModel = new DefaultTableModel(4, 4);
        matrixBTable = new JTable(matrixBModel);
        matrixBTable.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        matrixBTable.setRowHeight(25);
        JScrollPane matrixBScroll = new JScrollPane(matrixBTable);
        matrixBPanel.add(matrixBScroll, BorderLayout.CENTER);

        inputMatricesPanel.add(matrixAPanel);
        inputMatricesPanel.add(matrixBPanel);

        // Create matrix operations panel
        JPanel matrixOperationsPanel = new JPanel();
        matrixOperationsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

        String[] matrixOperations = {"Add", "Subtract", "Multiply", "Transpose A", "Transpose B",
                "Inverse A", "Inverse B", "Determinant A", "Determinant B", "Rank A", "Rank B",
                "Adjugate A", "Adjugate B"};

        for (String operation : matrixOperations) {
            JButton btn = new JButton(operation);
            btn.setFont(new Font("Comic Sans MS", Font.PLAIN, 10));
            btn.setPreferredSize(new Dimension(80, 30));
            btn.addActionListener(new MatrixOperationListener());
            matrixOperationsPanel.add(btn);
        }

        // Create result matrix panel
        JPanel resultMatrixPanel = new JPanel();
        resultMatrixPanel.setLayout(new BorderLayout());
        JLabel resultMatrixLabel = new JLabel("Result Matrix", SwingConstants.CENTER);
        resultMatrixLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
        resultMatrixPanel.add(resultMatrixLabel, BorderLayout.NORTH);

        resultMatrixModel = new DefaultTableModel(4, 4);
        resultMatrixTable = new JTable(resultMatrixModel);
        resultMatrixTable.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        resultMatrixTable.setRowHeight(25);
        // Set result matrix table as non-editable through custom TableModel
        resultMatrixModel = new DefaultTableModel(4, 4) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultMatrixTable.setModel(resultMatrixModel);
        JScrollPane resultMatrixScroll = new JScrollPane(resultMatrixTable);
        resultMatrixPanel.add(resultMatrixScroll, BorderLayout.CENTER);

        // Create result actions panel
        JPanel resultActionsPanel = new JPanel();
        resultActionsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton copyBtn = new JButton("Copy Result");
        copyBtn.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        copyBtn.addActionListener(e -> copyResultMatrix());

        JButton sendToCalcBtn = new JButton("Send to Calculator");
        sendToCalcBtn.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        sendToCalcBtn.addActionListener(e -> sendResultToCalculator());

        resultActionsPanel.add(copyBtn);
        resultActionsPanel.add(sendToCalcBtn);

        // Assemble matrix panel
        JPanel matrixContentPanel = new JPanel();
        matrixContentPanel.setLayout(new BoxLayout(matrixContentPanel, BoxLayout.Y_AXIS));
        matrixContentPanel.add(inputMatricesPanel);
        matrixContentPanel.add(Box.createVerticalStrut(10));
        matrixContentPanel.add(matrixOperationsPanel);
        matrixContentPanel.add(Box.createVerticalStrut(10));
        matrixContentPanel.add(resultMatrixPanel);
        matrixContentPanel.add(Box.createVerticalStrut(10));
        matrixContentPanel.add(resultActionsPanel);

        JScrollPane mainMatrixScroll = new JScrollPane(matrixContentPanel);
        matrixPanel.add(mainMatrixScroll, BorderLayout.CENTER);

        return matrixPanel;
    }

    // Create base converter panel
    private JPanel createBaseConverterPanel() {
        JPanel basePanel = new JPanel();
        basePanel.setLayout(new BorderLayout());

        // Create title label
        JLabel baseTitle = new JLabel("Base Converter", SwingConstants.CENTER);
        baseTitle.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        basePanel.add(baseTitle, BorderLayout.NORTH);

        // Create input/output panel
        JPanel baseInputOutputPanel = new JPanel();
        baseInputOutputPanel.setLayout(new GridLayout(4, 2, 5, 5));

        // Binary
        JLabel binaryLabel = new JLabel("Binary (Bin):");
        binaryLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        binaryTextArea = new JTextArea();
        binaryTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        binaryTextArea.setLineWrap(true);
        binaryTextArea.setWrapStyleWord(true);
        binaryTextArea.getDocument().addDocumentListener(new BaseDocumentListener("binary"));
        JScrollPane binaryScroll = new JScrollPane(binaryTextArea);

        // Octal
        JLabel octalLabel = new JLabel("Octal (Oct):");
        octalLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        octalTextArea = new JTextArea();
        octalTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        octalTextArea.setLineWrap(true);
        octalTextArea.setWrapStyleWord(true);
        octalTextArea.getDocument().addDocumentListener(new BaseDocumentListener("octal"));
        JScrollPane octalScroll = new JScrollPane(octalTextArea);

        // Decimal
        JLabel decimalLabel = new JLabel("Decimal (Dec):");
        decimalLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        decimalTextArea = new JTextArea();
        decimalTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        decimalTextArea.setLineWrap(true);
        decimalTextArea.setWrapStyleWord(true);
        decimalTextArea.getDocument().addDocumentListener(new BaseDocumentListener("decimal"));
        JScrollPane decimalScroll = new JScrollPane(decimalTextArea);

        // Hexadecimal
        JLabel hexLabel = new JLabel("Hexadecimal (Hex):");
        hexLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        hexTextArea = new JTextArea();
        hexTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        hexTextArea.setLineWrap(true);
        hexTextArea.setWrapStyleWord(true);
        hexTextArea.getDocument().addDocumentListener(new BaseDocumentListener("hex"));
        JScrollPane hexScroll = new JScrollPane(hexTextArea);

        baseInputOutputPanel.add(binaryLabel);
        baseInputOutputPanel.add(binaryScroll);
        baseInputOutputPanel.add(octalLabel);
        baseInputOutputPanel.add(octalScroll);
        baseInputOutputPanel.add(decimalLabel);
        baseInputOutputPanel.add(decimalScroll);
        baseInputOutputPanel.add(hexLabel);
        baseInputOutputPanel.add(hexScroll);

        // Create options panel
        JPanel baseOptionsPanel = new JPanel();
        baseOptionsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));

        // Bit size selection
        JLabel bitSizeLabel = new JLabel("Bit Size:");
        bitSizeLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        String[] bitSizes = {"8", "16", "32", "64"};
        bitSizeComboBox = new JComboBox<>(bitSizes);
        bitSizeComboBox.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        bitSizeComboBox.addActionListener(e -> updateAllBases());

        // Operation selection
        JLabel operationLabel = new JLabel("Operation:");
        operationLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        String[] operations = {"None", "AND", "OR", "XOR", "NOT", "Left Shift", "Right Shift"};
        operationComboBox = new JComboBox<>(operations);
        operationComboBox.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));
        operationComboBox.addActionListener(e -> performBitOperation());

        baseOptionsPanel.add(bitSizeLabel);
        baseOptionsPanel.add(bitSizeComboBox);
        baseOptionsPanel.add(Box.createHorizontalStrut(20));
        baseOptionsPanel.add(operationLabel);
        baseOptionsPanel.add(operationComboBox);

        // Assemble base panel
        JPanel baseContentPanel = new JPanel();
        baseContentPanel.setLayout(new BoxLayout(baseContentPanel, BoxLayout.Y_AXIS));
        baseContentPanel.add(baseInputOutputPanel);
        baseContentPanel.add(Box.createVerticalStrut(10));
        baseContentPanel.add(baseOptionsPanel);

        JScrollPane mainBaseScroll = new JScrollPane(baseContentPanel);
        basePanel.add(mainBaseScroll, BorderLayout.CENTER);

        return basePanel;
    }

    // Matrix operation listener
    private class MatrixOperationListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String operation = e.getActionCommand();
            performMatrixOperation(operation);
        }
    }

    // Perform matrix operation
    private void performMatrixOperation(String operation) {
        double[][] matrixA = getMatrixFromTable(matrixATable);
        double[][] matrixB = getMatrixFromTable(matrixBTable);
        double[][] result = new double[4][4];

        try {
            switch (operation) {
                case "Add":
                    result = addMatrices(matrixA, matrixB);
                    break;
                case "Subtract":
                    result = subtractMatrices(matrixA, matrixB);
                    break;
                case "Multiply":
                    result = multiplyMatrices(matrixA, matrixB);
                    break;
                case "Transpose A":
                    result = transposeMatrix(matrixA);
                    break;
                case "Transpose B":
                    result = transposeMatrix(matrixB);
                    break;
                case "Inverse A":
                    result = inverseMatrix(matrixA);
                    break;
                case "Inverse B":
                    result = inverseMatrix(matrixB);
                    break;
                case "Determinant A":
                    double detA = determinant(matrixA);
                    result[0][0] = detA;
                    break;
                case "Determinant B":
                    double detB = determinant(matrixB);
                    result[0][0] = detB;
                    break;
                case "Rank A":
                    int rankA = rank(matrixA);
                    result[0][0] = rankA;
                    break;
                case "Rank B":
                    int rankB = rank(matrixB);
                    result[0][0] = rankB;
                    break;
                case "Adjugate A":
                    result = adjugateMatrix(matrixA);
                    break;
                case "Adjugate B":
                    result = adjugateMatrix(matrixB);
                    break;
            }

            setMatrixToTable(resultMatrixTable, result);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error performing matrix operation: " + ex.getMessage(),
                    "Matrix Operation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper methods for matrix operations
    private double[][] getMatrixFromTable(JTable table) {
        double[][] matrix = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                Object value = table.getValueAt(i, j);
                if (value != null && !value.toString().isEmpty()) {
                    matrix[i][j] = Double.parseDouble(value.toString());
                } else {
                    matrix[i][j] = 0.0;
                }
            }
        }
        return matrix;
    }

    private void setMatrixToTable(JTable table, double[][] matrix) {
        DecimalFormat df = new DecimalFormat("0.####");
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                table.setValueAt(df.format(matrix[i][j]), i, j);
            }
        }
    }

    private double[][] addMatrices(double[][] a, double[][] b) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i][j] = a[i][j] + b[i][j];
            }
        }
        return result;
    }

    private double[][] subtractMatrices(double[][] a, double[][] b) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i][j] = a[i][j] - b[i][j];
            }
        }
        return result;
    }

    private double[][] multiplyMatrices(double[][] a, double[][] b) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int k = 0; k < 4; k++) {
                if (a[i][k] != 0) {
                    for (int j = 0; j < 4; j++) {
                        result[i][j] += a[i][k] * b[k][j];
                    }
                }
            }
        }
        return result;
    }

    private double[][] transposeMatrix(double[][] matrix) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result[i][j] = matrix[j][i];
            }
        }
        return result;
    }

    private double determinant(double[][] matrix) {
        // Implementation for 4x4 matrix determinant
        if (matrix.length != 4 || matrix[0].length != 4) {
            throw new IllegalArgumentException("Matrix must be 4x4");
        }

        double det = 0;
        for (int i = 0; i < 4; i++) {
            det += matrix[0][i] * cofactor(matrix, 0, i);
        }
        return det;
    }

    private double cofactor(double[][] matrix, int row, int col) {
        double minor = minor(matrix, row, col);
        return (row + col) % 2 == 0 ? minor : -minor;
    }

    private double minor(double[][] matrix, int row, int col) {
        // Create 3x3 submatrix
        double[][] submatrix = new double[3][3];
        int subi = 0, subj = 0;

        for (int i = 0; i < 4; i++) {
            if (i == row) continue;
            subj = 0;
            for (int j = 0; j < 4; j++) {
                if (j == col) continue;
                submatrix[subi][subj] = matrix[i][j];
                subj++;
            }
            subi++;
        }

        // Calculate determinant of 3x3 submatrix
        return submatrix[0][0] * (submatrix[1][1] * submatrix[2][2] - submatrix[1][2] * submatrix[2][1])
                - submatrix[0][1] * (submatrix[1][0] * submatrix[2][2] - submatrix[1][2] * submatrix[2][0])
                + submatrix[0][2] * (submatrix[1][0] * submatrix[2][1] - submatrix[1][1] * submatrix[2][0]);
    }

    private double[][] inverseMatrix(double[][] matrix) {
        double det = determinant(matrix);
        if (det == 0) {
            throw new IllegalArgumentException("Matrix is singular, cannot compute inverse");
        }

        double[][] adjugate = adjugateMatrix(matrix);
        double[][] inverse = new double[4][4];

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                inverse[i][j] = adjugate[i][j] / det;
            }
        }

        return inverse;
    }

    private double[][] adjugateMatrix(double[][] matrix) {
        double[][] adjugate = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                adjugate[i][j] = cofactor(matrix, j, i); // Transpose of cofactor matrix
            }
        }
        return adjugate;
    }

    private int rank(double[][] matrix) {
        // Implementation of Gaussian elimination to find rank
        double[][] temp = new double[4][4];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(matrix[i], 0, temp[i], 0, 4);
        }

        int rank = 0;
        boolean[] rowSelected = new boolean[4];

        for (int col = 0; col < 4 && rank < 4; col++) {
            int pivot = -1;
            for (int row = 0; row < 4; row++) {
                if (!rowSelected[row] && temp[row][col] != 0) {
                    pivot = row;
                    break;
                }
            }

            if (pivot == -1) continue;

            rowSelected[pivot] = true;
            for (int row = 0; row < 4; row++) {
                if (row != pivot && temp[row][col] != 0) {
                    double factor = temp[row][col] / temp[pivot][col];
                    for (int c = col; c < 4; c++) {
                        temp[row][c] -= factor * temp[pivot][c];
                    }
                }
            }

            rank++;
        }

        return rank;
    }

    // Copy result matrix to clipboard
    private void copyResultMatrix() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                Object value = resultMatrixTable.getValueAt(i, j);
                sb.append(value != null ? value.toString() : "0");
                if (j < 3) sb.append("\t");
            }
            if (i < 3) sb.append("\n");
        }

        StringSelection stringSelection = new StringSelection(sb.toString());
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(stringSelection, null);

        JOptionPane.showMessageDialog(this, "Result matrix copied to clipboard!",
                "Copy Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    // Send result to calculator (simplified - sends first non-zero value)
    private void sendResultToCalculator() {
        // This would need to be implemented with a reference to the main calculator UI
        JOptionPane.showMessageDialog(this, "Send to calculator feature would be implemented here.",
                "Feature Not Implemented", JOptionPane.INFORMATION_MESSAGE);
    }

    // Base document listener to handle real-time updates
    private class BaseDocumentListener implements javax.swing.event.DocumentListener {
        private String fieldName;

        public BaseDocumentListener(String fieldName) {
            this.fieldName = fieldName;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            update(fieldName);
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            update(fieldName);
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            update(fieldName);
        }

        private void update(String updatedField) {
            lastUpdatedField = updatedField;
            updateAllBases();
        }
    }

    // Update all base fields based on the last updated field
    private void updateAllBases() {
        String input = getInputFromField(lastUpdatedField);
        if (input.isEmpty()) {
            clearAllFields();
            return;
        }

        try {
            long value = parseValueFromInput(input, lastUpdatedField);
            updateFieldsFromValue(value);
        } catch (NumberFormatException ex) {
            // Invalid input, don't update other fields
        }
    }

    private String getInputFromField(String fieldName) {
        switch (fieldName) {
            case "binary":
                return binaryTextArea.getText().trim();
            case "octal":
                return octalTextArea.getText().trim();
            case "decimal":
                return decimalTextArea.getText().trim();
            case "hex":
                return hexTextArea.getText().trim();
            default:
                return "";
        }
    }

    private long parseValueFromInput(String input, String fieldName) {
        switch (fieldName) {
            case "binary":
                return Long.parseLong(input, 2);
            case "octal":
                return Long.parseLong(input, 8);
            case "decimal":
                return Long.parseLong(input, 10);
            case "hex":
                return Long.parseLong(input, 16);
            default:
                return 0;
        }
    }

    private void updateFieldsFromValue(long value) {
        int bitSize = Integer.parseInt((String) bitSizeComboBox.getSelectedItem());

        // Calculate two's complement if value is negative
        if (value < 0) {
            value = (long) (Math.pow(2, bitSize) + value);
        }

        // Update all fields except the last updated one to avoid recursion
        if (!lastUpdatedField.equals("binary")) {
            binaryTextArea.setText(Long.toBinaryString(value));
        }
        if (!lastUpdatedField.equals("octal")) {
            octalTextArea.setText(Long.toOctalString(value));
        }
        if (!lastUpdatedField.equals("decimal")) {
            decimalTextArea.setText(Long.toString(value));
        }
        if (!lastUpdatedField.equals("hex")) {
            hexTextArea.setText(Long.toHexString(value).toUpperCase());
        }
    }

    private void clearAllFields() {
        binaryTextArea.setText("");
        octalTextArea.setText("");
        decimalTextArea.setText("");
        hexTextArea.setText("");
    }

    // Perform bit operation
    private void performBitOperation() {
        String operation = (String) operationComboBox.getSelectedItem();
        if (operation.equals("None")) return;

        try {
            long value1 = parseValueFromInput(getInputFromField(lastUpdatedField), lastUpdatedField);
            long result = 0;

            switch (operation) {
                case "AND":
                    // Need a second value for AND operation
                    String input2 = JOptionPane.showInputDialog(this, "Enter second value:");
                    if (input2 != null) {
                        long value2 = Long.parseLong(input2);
                        result = value1 & value2;
                    }
                    break;
                case "OR":
                    // Need a second value for OR operation
                    input2 = JOptionPane.showInputDialog(this, "Enter second value:");
                    if (input2 != null) {
                        long value2 = Long.parseLong(input2);
                        result = value1 | value2;
                    }
                    break;
                case "XOR":
                    // Need a second value for XOR operation
                    input2 = JOptionPane.showInputDialog(this, "Enter second value:");
                    if (input2 != null) {
                        long value2 = Long.parseLong(input2);
                        result = value1 ^ value2;
                    }
                    break;
                case "NOT":
                    result = ~value1;
                    break;
                case "Left Shift":
                    // Need shift amount
                    String shiftAmount = JOptionPane.showInputDialog(this, "Enter shift amount:");
                    if (shiftAmount != null) {
                        int amount = Integer.parseInt(shiftAmount);
                        result = value1 << amount;
                    }
                    break;
                case "Right Shift":
                    // Need shift amount
                    shiftAmount = JOptionPane.showInputDialog(this, "Enter shift amount:");
                    if (shiftAmount != null) {
                        int amount = Integer.parseInt(shiftAmount);
                        result = value1 >> amount;
                    }
                    break;
            }

            // Update fields with result if we have a valid result
            if (operation.equals("AND") || operation.equals("OR") || operation.equals("XOR") ||
                    operation.equals("Left Shift") || operation.equals("Right Shift")) {
                // For operations that require a second input, only update if we have a result
                if (result != 0 || (operation.equals("AND") && value1 == 0) || (operation.equals("OR") && value1 != 0)) {
                    updateFieldsFromValue(result);
                }
            } else {
                updateFieldsFromValue(result);
            }

            // Reset operation to None
            operationComboBox.setSelectedItem("None");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input for bit operation.",
                    "Bit Operation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}