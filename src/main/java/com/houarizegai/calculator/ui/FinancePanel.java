package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.util.ColorUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;

public class FinancePanel extends JPanel {
    private static final String[] CURRENCIES = {"USD", "EUR", "GBP", "JPY", "CNY", "AUD", "CAD", "CHF", "SEK", "NZD"};
    private static final int REFRESH_INTERVAL = 12000; // 12 seconds
    private static final DecimalFormat PRICE_FORMAT = new DecimalFormat("0.0000");
    private static final DecimalFormat PERCENT_FORMAT = new DecimalFormat("0.00");

    private JComboBox<String> fromCurrencyCombo;
    private JComboBox<String> toCurrencyCombo;
    private JTextField fromAmountField;
    private JTextField toAmountField;
    private JTable currencyTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private javax.swing.Timer refreshTimer;
    private Map<String, CurrencyData> currencyDataMap;
    private List<CurrencyData> currencyList;
    private JTextField calculatorInput;

    public FinancePanel(JTextField calculatorInput) {
        this.calculatorInput = calculatorInput;
        initComponents();
        initData();
        initTimer();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top panel with search field
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        searchField.setToolTipText("Search by symbol or name");
        searchField.addActionListener(e -> filterTable());
        topPanel.add(new JLabel("Search: "));
        topPanel.add(searchField);
        add(topPanel, BorderLayout.NORTH);

        // Main content panel with GridBagLayout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;

        // Left: Currency converter
        JPanel converterPanel = new JPanel(new GridBagLayout());
        GridBagConstraints cgbc = new GridBagConstraints();
        cgbc.insets = new Insets(5, 5, 5, 5);
        cgbc.fill = GridBagConstraints.HORIZONTAL;

        cgbc.gridx = 0; cgbc.gridy = 0;
        converterPanel.add(new JLabel("From: "), cgbc);
        cgbc.gridx = 1;
        fromCurrencyCombo = new JComboBox<>(CURRENCIES);
        converterPanel.add(fromCurrencyCombo, cgbc);
        cgbc.gridx = 2;
        fromAmountField = new JTextField(10);
        fromAmountField.setText("1.00");
        fromAmountField.addActionListener(e -> convertCurrency());
        converterPanel.add(fromAmountField, cgbc);

        cgbc.gridx = 0; cgbc.gridy = 1;
        converterPanel.add(new JLabel("To: "), cgbc);
        cgbc.gridx = 1;
        toCurrencyCombo = new JComboBox<>(CURRENCIES);
        toCurrencyCombo.setSelectedIndex(1); // EUR by default
        converterPanel.add(toCurrencyCombo, cgbc);
        cgbc.gridx = 2;
        toAmountField = new JTextField(10);
        toAmountField.setEditable(false);
        converterPanel.add(toAmountField, cgbc);

        cgbc.gridx = 0; cgbc.gridy = 2; cgbc.gridwidth = 3;
        JButton swapButton = new JButton("Swap");
        swapButton.addActionListener(e -> swapCurrencies());
        converterPanel.add(swapButton, cgbc);

        converterPanel.setBorder(BorderFactory.createTitledBorder("Currency Converter"));
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.3; gbc.weighty = 1.0;
        mainPanel.add(converterPanel, gbc);

        // Right: Currency table
        String[] columnNames = {"", "Symbol", "Name", "Price", "24h Change"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        currencyTable = new JTable(tableModel);
        currencyTable.setAutoCreateRowSorter(true);
        currencyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        currencyTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = currencyTable.getSelectedRow();
                    if (row != -1) {
                        String price = tableModel.getValueAt(row, 3).toString();
                        calculatorInput.setText(price);
                    }
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    int row = currencyTable.rowAtPoint(e.getPoint());
                    currencyTable.setRowSelectionInterval(row, row);
                    showContextMenu(e);
                }
            }
        });

        // Custom cell renderer for price and change columns
        DefaultTableCellRenderer priceRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (column == 4) { // 24h Change column
                    String changeStr = value.toString();
                    if (changeStr.startsWith("+")) {
                        c.setForeground(Color.GREEN);
                    } else if (changeStr.startsWith("-")) {
                        c.setForeground(Color.RED);
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                } else {
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        };
        currencyTable.getColumnModel().getColumn(3).setCellRenderer(priceRenderer);
        currencyTable.getColumnModel().getColumn(4).setCellRenderer(priceRenderer);

        // Set column widths
        TableColumnModel columnModel = currencyTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(30); // Star icon
        columnModel.getColumn(1).setPreferredWidth(60); // Symbol
        columnModel.getColumn(2).setPreferredWidth(150); // Name
        columnModel.getColumn(3).setPreferredWidth(100); // Price
        columnModel.getColumn(4).setPreferredWidth(100); // 24h Change

        JScrollPane tableScrollPane = new JScrollPane(currencyTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Currency Prices"));
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 0.7; gbc.weighty = 1.0;
        mainPanel.add(tableScrollPane, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void initData() {
        currencyDataMap = new HashMap<>();
        currencyList = new ArrayList<>();

        // Add 150 fiat currencies (simulated)
        for (int i = 0; i < 150; i++) {
            String symbol = "FIAT" + (i + 1);
            String name = "Fiat Currency " + (i + 1);
            double price = 0.5 + Math.random() * 200; // Random price between 0.5 and 200.5
            double change = (Math.random() - 0.5) * 20; // Random change between -10% and +10%
            CurrencyData data = new CurrencyData(symbol, name, price, change, false);
            currencyDataMap.put(symbol, data);
            currencyList.add(data);
        }

        // Add 50 crypto currencies (simulated)
        String[] cryptoSymbols = {"BTC", "ETH", "BNB", "XRP", "ADA", "SOL", "DOT", "DOGE", "SHIB", "AVAX",
                "MATIC", "LTC", "TRX", "UNI", "LINK", "XLM", "ATOM", "BCH", "ALGO", "ICP",
                "FIL", "VET", "EOS", "XTZ", "THETA", "XMR", "DASH", "ZEC", "NEO", "MKR",
                "COMP", "SNX", "AAVE", "YFI", "CRV", "SUSHI", "UNFI", "CAKE", "PancakeSwap", "Curve",
                "Aave", "Compound", "Maker", "Synthetix", "Yearn", "Convex", "Lido", "Rocket Pool", "Frax", "UST"};
        for (int i = 0; i < 50; i++) {
            String symbol = i < cryptoSymbols.length ? cryptoSymbols[i] : "CRYPTO" + (i + 1);
            String name = symbol + " Coin";
            double price = 0.0001 + Math.random() * 60000; // Random price between 0.0001 and 60000.0001
            double change = (Math.random() - 0.5) * 50; // Random change between -25% and +25%
            CurrencyData data = new CurrencyData(symbol, name, price, change, false);
            currencyDataMap.put(symbol, data);
            currencyList.add(data);
        }
    }

    private void initTimer() {
        refreshTimer = new javax.swing.Timer(REFRESH_INTERVAL, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshData();
            }
        });
        refreshTimer.start();
    }

    private void refreshData() {
        // Update prices and changes for all currencies
        for (CurrencyData data : currencyList) {
            // Simulate price movement (random change between -2% and +2%)
            double priceChange = data.getPrice() * (Math.random() - 0.5) * 0.04;
            data.setPrice(data.getPrice() + priceChange);
            // Simulate 24h change (random between -5% and +5%)
            data.setChange24h((Math.random() - 0.5) * 10);
        }

        // Update table
        updateTable();
        // Update currency converter
        convertCurrency();
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        for (CurrencyData data : currencyList) {
            Object[] row = new Object[5];
            row[0] = data.isStarred() ? "★" : "";
            row[1] = data.getSymbol();
            row[2] = data.getName();
            row[3] = PRICE_FORMAT.format(data.getPrice());
            row[4] = (data.getChange24h() >= 0 ? "+" : "") + PERCENT_FORMAT.format(data.getChange24h()) + "%";
            tableModel.addRow(row);
        }
    }

    private void convertCurrency() {
        try {
            double amount = Double.parseDouble(fromAmountField.getText());
            String fromCurrency = (String) fromCurrencyCombo.getSelectedItem();
            String toCurrency = (String) toCurrencyCombo.getSelectedItem();

            // Simulate exchange rate (random between 0.5 and 2)
            double rate = 0.5 + Math.random() * 1.5;
            double convertedAmount = amount * rate;

            toAmountField.setText(PRICE_FORMAT.format(convertedAmount));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void swapCurrencies() {
        String fromCurrency = (String) fromCurrencyCombo.getSelectedItem();
        String toCurrency = (String) toCurrencyCombo.getSelectedItem();
        String fromAmount = fromAmountField.getText();
        String toAmount = toAmountField.getText();

        fromCurrencyCombo.setSelectedItem(toCurrency);
        toCurrencyCombo.setSelectedItem(fromCurrency);
        fromAmountField.setText(toAmount);
        toAmountField.setText(fromAmount);
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase();
        tableModel.setRowCount(0);
        for (CurrencyData data : currencyList) {
            if (data.getSymbol().toLowerCase().contains(searchText) || data.getName().toLowerCase().contains(searchText)) {
                Object[] row = new Object[5];
                row[0] = data.isStarred() ? "★" : "";
                row[1] = data.getSymbol();
                row[2] = data.getName();
                row[3] = PRICE_FORMAT.format(data.getPrice());
                row[4] = (data.getChange24h() >= 0 ? "+" : "") + PERCENT_FORMAT.format(data.getChange24h()) + "%";
                tableModel.addRow(row);
            }
        }
    }

    private void showContextMenu(MouseEvent e) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem copyPriceItem = new JMenuItem("Copy Price");
        copyPriceItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = currencyTable.getSelectedRow();
                if (row != -1) {
                    String price = tableModel.getValueAt(row, 3).toString();
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(price), null);
                }
            }
        });
        menu.add(copyPriceItem);

        JMenuItem toggleStarItem = new JMenuItem("Toggle Star");
        toggleStarItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = currencyTable.getSelectedRow();
                if (row != -1) {
                    String symbol = tableModel.getValueAt(row, 1).toString();
                    CurrencyData data = currencyDataMap.get(symbol);
                    data.setStarred(!data.isStarred());
                    updateTable();
                }
            }
        });
        menu.add(toggleStarItem);

        menu.show(currencyTable, e.getX(), e.getY());
    }

    public void applyTheme(Theme theme) {
        setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        searchField.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        searchField.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        fromCurrencyCombo.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        fromCurrencyCombo.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        toCurrencyCombo.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        toCurrencyCombo.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        fromAmountField.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        fromAmountField.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        toAmountField.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        toAmountField.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        currencyTable.setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        currencyTable.setForeground(ColorUtil.hex2Color(theme.getTextColor()));
        currencyTable.getTableHeader().setBackground(ColorUtil.hex2Color(theme.getApplicationBackground()));
        currencyTable.getTableHeader().setForeground(ColorUtil.hex2Color(theme.getTextColor()));
    }

    private static class CurrencyData {
        private String symbol;
        private String name;
        private double price;
        private double change24h;
        private boolean starred;

        public CurrencyData(String symbol, String name, double price, double change24h, boolean starred) {
            this.symbol = symbol;
            this.name = name;
            this.price = price;
            this.change24h = change24h;
            this.starred = starred;
        }

        public String getSymbol() { return symbol; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public double getChange24h() { return change24h; }
        public boolean isStarred() { return starred; }

        public void setPrice(double price) { this.price = price; }
        public void setChange24h(double change24h) { this.change24h = change24h; }
        public void setStarred(boolean starred) { this.starred = starred; }
    }
}