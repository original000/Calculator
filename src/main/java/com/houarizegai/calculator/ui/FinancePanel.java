package com.houarizegai.calculator.ui;

import com.houarizegai.calculator.theme.properties.Theme;
import com.houarizegai.calculator.util.ColorUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.*;
import java.awt.datatransfer.StringSelection;
import javax.swing.Timer;
import java.util.List;

import static com.houarizegai.calculator.util.ColorUtil.hex2Color;

public class FinancePanel extends JPanel {
    private static final String[] FIAT_CURRENCIES = {
            "USD", "EUR", "GBP", "JPY", "CNY", "INR", "AUD", "CAD", "CHF", "SEK",
            "NZD", "MXN", "SGD", "HKD", "NOK", "KRW", "TRY", "RUB", "BRL", "ZAR",
            "DKK", "PLN", "THB", "IDR", "HUF", "CZK", "ILS", "CLP", "PHP", "MYR",
            "COP", "AED", "SAR", "RON", "VND", "PKR", "NGN", "EGP", "ARS", "BDT",
            "IQD", "KWD", "LKR", "MMK", "NPR", "OMR", "QAR", "SYP", "TWD", "UAH",
            "VEF", "YER", "AFN", "ALL", "AMD", "ANG", "AOA", "ARS", "AWG", "AZN",
            "BAM", "BBD", "BDT", "BGN", "BHD", "BIF", "BMD", "BND", "BOB", "BRL",
            "BSD", "BTN", "BWP", "BYN", "BZD", "CAD", "CDF", "CHF", "CLP", "CNY",
            "COP", "CRC", "CUC", "CUP", "CVE", "CZK", "DJF", "DKK", "DOP", "DZD",
            "EGP", "ERN", "ETB", "EUR", "FJD", "FKP", "GBP", "GEL", "GGP", "GHS",
            "GIP", "GMD", "GNF", "GTQ", "GYD", "HKD", "HNL", "HRK", "HTG", "HUF",
            "IDR", "ILS", "IMP", "INR", "IQD", "IRR", "ISK", "JEP", "JMD", "JOD",
            "JPY", "KES", "KGS", "KHR", "KMF", "KPW", "KRW", "KWD", "KYD", "KZT",
            "LAK", "LBP", "LKR", "LRD", "LSL", "LTL", "LVL", "LYD", "MAD", "MDL",
            "MGA", "MKD", "MMK", "MNT", "MOP", "MRO", "MUR", "MVR", "MWK", "MXN",
            "MYR", "MZN", "NAD", "NGN", "NIO", "NOK", "NPR", "NZD", "OMR", "PAB",
            "PEN", "PGK", "PHP", "PKR", "PLN", "PYG", "QAR", "RON", "RSD", "RUB",
            "RWF", "SAR", "SBD", "SCR", "SDG", "SEK", "SGD", "SHP", "SLL", "SOS",
            "SPL", "SRD", "STD", "SVC", "SYP", "SZL", "THB", "TJS", "TMT", "TND",
            "TOP", "TRY", "TTD", "TVD", "TWD", "TZS", "UAH", "UGX", "USD", "UYU",
            "UZS", "VEF", "VND", "VUV", "WST", "XAF", "XCD", "XDR", "XOF", "XPF",
            "YER", "ZAR", "ZMK", "ZMW", "ZWL"
    };

    private static final String[] CRYPTO_CURRENCIES = {
            "BTC", "ETH", "BNB", "XRP", "ADA", "SOL", "DOT", "DOGE", "SHIB", "MATIC",
            "AVAX", "TRX", "ATOM", "LINK", "XLM", "LTC", "BCH", "ALGO", "FTM",
            "HBAR", "EOS", "XTZ", "THETA", "VET", "FIL", "ICP", "AXS", "EGLD",
            "KSM", "RUNE", "NEAR", "AAVE", "CAKE", "MKR", "COMP", "SNX", "CRV",
            "MANA", "SAND", "GRT", "ENS", "STX", "FLOW", "CHZ", "IMX", "DYDX"
    };

    private static final DecimalFormat PRICE_FORMAT = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat PERCENT_FORMAT = new DecimalFormat("#0.00%");

    private JTextField input1;
    private JTextField input2;
    private JComboBox<String> combo1;
    private JComboBox<String> combo2;
    private JTable currencyTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private Timer refreshTimer;
    private CalculatorUI calculatorUI;

    private Map<String, Double> exchangeRates = new HashMap<>();
    private Map<String, Double> cryptoPrices = new HashMap<>();
    private Set<String> favorites = new HashSet<>();

    public FinancePanel(CalculatorUI calculatorUI) {
        this.calculatorUI = calculatorUI;
        initExchangeRates();
        initCryptoPrices();
        initComponents();
        initTimer();
    }

    private void initExchangeRates() {
        exchangeRates.put("USDEUR", 0.92);
        exchangeRates.put("USDGBP", 0.78);
        exchangeRates.put("USDJPY", 149.87);
        exchangeRates.put("USDCNY", 7.23);
        exchangeRates.put("USDAUD", 1.52);
        exchangeRates.put("USDCAD", 1.36);
        exchangeRates.put("USDCHF", 0.88);
        exchangeRates.put("USDSGD", 1.34);

        for (String fiat : FIAT_CURRENCIES) {
            if (!exchangeRates.containsKey("USD" + fiat)) {
                exchangeRates.put("USD" + fiat, Math.random() * 20 + 0.1);
            }
        }
    }

    private void initCryptoPrices() {
        cryptoPrices.put("BTC", 45000.0);
        cryptoPrices.put("ETH", 2500.0);
        cryptoPrices.put("BNB", 350.0);
        cryptoPrices.put("XRP", 0.65);
        cryptoPrices.put("ADA", 0.55);
        cryptoPrices.put("SOL", 100.0);
        cryptoPrices.put("DOT", 7.5);
        cryptoPrices.put("DOGE", 0.08);

        for (String crypto : CRYPTO_CURRENCIES) {
            if (!cryptoPrices.containsKey(crypto)) {
                cryptoPrices.put(crypto, Math.random() * 100 + 0.01);
            }
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        searchField = new JTextField();
        searchField.setToolTipText("Search currencies...");
        searchField.addActionListener(e -> filterTable());
        topPanel.add(searchField, BorderLayout.NORTH);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setResizeWeight(0.3);

        JPanel leftPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        leftPanel.add(new JLabel("Currency 1:"), gbc);

        gbc.gridx = 1;
        combo1 = new JComboBox<>(FIAT_CURRENCIES);
        leftPanel.add(combo1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        leftPanel.add(new JLabel("Amount:"), gbc);

        gbc.gridx = 1;
        input1 = new JTextField("1.00");
        input1.addActionListener(e -> convertCurrency(1));
        leftPanel.add(input1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        leftPanel.add(new JLabel("Currency 2:"), gbc);

        gbc.gridx = 1;
        combo2 = new JComboBox<>(FIAT_CURRENCIES);
        combo2.setSelectedIndex(1);
        leftPanel.add(combo2, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        leftPanel.add(new JLabel("Amount:"), gbc);

        gbc.gridx = 1;
        input2 = new JTextField();
        input2.addActionListener(e -> convertCurrency(2));
        leftPanel.add(input2, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JButton swapBtn = new JButton("Swap Currencies");
        swapBtn.addActionListener(e -> swapCurrencies());
        leftPanel.add(swapBtn, gbc);

        mainSplit.setLeftComponent(new JScrollPane(leftPanel));

        String[] columns = {"", "Symbol", "Name", "Price", "24h Change"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: return Icon.class;
                    case 3: return Double.class;
                    case 4: return Double.class;
                    default: return String.class;
                }
            }
        };

        currencyTable = new JTable(tableModel);
        currencyTable.setRowHeight(30);
        currencyTable.setAutoCreateRowSorter(true);

        TableColumnModel columnModel = currencyTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(30);
        columnModel.getColumn(1).setPreferredWidth(80);
        columnModel.getColumn(2).setPreferredWidth(200);
        columnModel.getColumn(3).setPreferredWidth(120);
        columnModel.getColumn(4).setPreferredWidth(120);

        currencyTable.setDefaultRenderer(Double.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                double dValue = (double) value;

                if (column == 4) {
                    if (dValue > 0) {
                        c.setForeground(Color.GREEN);
                    } else if (dValue < 0) {
                        c.setForeground(Color.RED);
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                } else {
                    c.setForeground(Color.BLACK);
                }

                return c;
            }
        });

        currencyTable.setDefaultRenderer(String.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setForeground(Color.BLACK);
                return c;
            }
        });

        currencyTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = currencyTable.convertRowIndexToModel(currencyTable.rowAtPoint(e.getPoint()));
                    Double price = (Double) tableModel.getValueAt(row, 3);
                    if (price != null) {
                        calculatorUI.setInputScreenText(String.valueOf(price));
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

        JScrollPane tableScrollPane = new JScrollPane(currencyTable);
        mainSplit.setRightComponent(tableScrollPane);

        add(topPanel, BorderLayout.NORTH);
        add(mainSplit, BorderLayout.CENTER);

        populateTable();
        convertCurrency(1);
    }

    private void initTimer() {
        refreshTimer = new javax.swing.Timer(12000, e -> refreshPrices());
        refreshTimer.start();
    }

    private void populateTable() {
        tableModel.setRowCount(0);

        for (String fiat : FIAT_CURRENCIES) {
            double price = exchangeRates.getOrDefault("USD" + fiat, 1.0);
            double change = (Math.random() - 0.5) * 0.1;
            tableModel.addRow(new Object[]{
                    favorites.contains(fiat) ? UIManager.getIcon("OptionPane.informationIcon") : null,
                    fiat,
                    fiat + " Fiat Currency",
                    price,
                    change
            });
        }

        for (String crypto : CRYPTO_CURRENCIES) {
            double price = cryptoPrices.getOrDefault(crypto, 0.0);
            double change = (Math.random() - 0.5) * 0.2;
            tableModel.addRow(new Object[]{
                    favorites.contains(crypto) ? UIManager.getIcon("OptionPane.informationIcon") : null,
                    crypto,
                    crypto + " Cryptocurrency",
                    price,
                    change
            });
        }
    }

    private void convertCurrency(int source) {
        try {
            String currency1 = (String) combo1.getSelectedItem();
            String currency2 = (String) combo2.getSelectedItem();

            double rate1 = exchangeRates.getOrDefault("USD" + currency1, 1.0);
            double rate2 = exchangeRates.getOrDefault("USD" + currency2, 1.0);
            double exchangeRate = rate2 / rate1;

            if (source == 1) {
                double amount1 = Double.parseDouble(input1.getText());
                double amount2 = amount1 * exchangeRate;
                input2.setText(String.format("%.2f", amount2));
            } else {
                double amount2 = Double.parseDouble(input2.getText());
                double amount1 = amount2 / exchangeRate;
                input1.setText(String.format("%.2f", amount1));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void swapCurrencies() {
        String tempCurrency = (String) combo1.getSelectedItem();
        String tempAmount = input1.getText();

        combo1.setSelectedItem(combo2.getSelectedItem());
        input1.setText(input2.getText());

        combo2.setSelectedItem(tempCurrency);
        input2.setText(tempAmount);
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase();
        DefaultTableModel model = (DefaultTableModel) currencyTable.getModel();
        model.setRowCount(0);

        for (String fiat : FIAT_CURRENCIES) {
            if (fiat.toLowerCase().contains(searchText) || (fiat + " Fiat Currency").toLowerCase().contains(searchText)) {
                double price = exchangeRates.getOrDefault("USD" + fiat, 1.0);
                double change = (Math.random() - 0.5) * 0.1;
                model.addRow(new Object[]{
                        favorites.contains(fiat) ? UIManager.getIcon("OptionPane.informationIcon") : null,
                        fiat,
                        fiat + " Fiat Currency",
                        price,
                        change
                });
            }
        }

        for (String crypto : CRYPTO_CURRENCIES) {
            if (crypto.toLowerCase().contains(searchText) || (crypto + " Cryptocurrency").toLowerCase().contains(searchText)) {
                double price = cryptoPrices.getOrDefault(crypto, 0.0);
                double change = (Math.random() - 0.5) * 0.2;
                model.addRow(new Object[]{
                        favorites.contains(crypto) ? UIManager.getIcon("OptionPane.informationIcon") : null,
                        crypto,
                        crypto + " Cryptocurrency",
                        price,
                        change
                });
            }
        }
    }

    private void refreshPrices() {
        for (String fiat : FIAT_CURRENCIES) {
            double currentPrice = exchangeRates.getOrDefault("USD" + fiat, 1.0);
            double change = (Math.random() - 0.5) * 0.05;
            exchangeRates.put("USD" + fiat, currentPrice * (1 + change));
        }

        for (String crypto : CRYPTO_CURRENCIES) {
            double currentPrice = cryptoPrices.getOrDefault(crypto, 0.0);
            double change = (Math.random() - 0.5) * 0.1;
            cryptoPrices.put(crypto, currentPrice * (1 + change));
        }

        populateTable();
    }

    private void showContextMenu(MouseEvent e) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem copyPriceItem = new JMenuItem("Copy Price");
        copyPriceItem.addActionListener(e1 -> copyPrice());
        menu.add(copyPriceItem);

        int row = currencyTable.convertRowIndexToModel(currencyTable.rowAtPoint(e.getPoint()));
        String symbol = (String) tableModel.getValueAt(row, 1);

        JMenuItem favoriteItem = new JMenuItem(favorites.contains(symbol) ? "Remove from Favorites" : "Add to Favorites");
        favoriteItem.addActionListener(e1 -> toggleFavorite(symbol));
        menu.add(favoriteItem);

        menu.show(currencyTable, e.getX(), e.getY());
    }

    private void copyPrice() {
        int row = currencyTable.convertRowIndexToModel(currencyTable.getSelectedRow());
        Double price = (Double) tableModel.getValueAt(row, 3);
        if (price != null) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new StringSelection(String.valueOf(price)), null
            );
        }
    }

    private void toggleFavorite(String symbol) {
        if (favorites.contains(symbol)) {
            favorites.remove(symbol);
        } else {
            favorites.add(symbol);
        }
        populateTable();
    }

    public void applyTheme(Theme theme) {
        setBackground(hex2Color(theme.getApplicationBackground()));

        Color textColor = hex2Color(theme.getTextColor());
        searchField.setForeground(textColor);
        input1.setForeground(textColor);
        input2.setForeground(textColor);
        combo1.setForeground(textColor);
        combo2.setForeground(textColor);
        currencyTable.setForeground(textColor);

        Color bgColor = hex2Color(theme.getApplicationBackground());
        searchField.setBackground(bgColor);
        input1.setBackground(bgColor);
        input2.setBackground(bgColor);
        combo1.setBackground(bgColor);
        combo2.setBackground(bgColor);
        currencyTable.setBackground(bgColor);
        currencyTable.getTableHeader().setBackground(bgColor);
        currencyTable.getTableHeader().setForeground(textColor);
    }
}