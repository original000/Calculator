package com.houarizegai.calculator.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class HistoryPanel extends JPanel {
    private final JList<Record> historyList;
    private final DefaultListModel<Record> listModel;
    private final HistoryManager historyManager;
    private final JTextField inputScreen;
    private final JPopupMenu popupMenu;

    public HistoryPanel(HistoryManager historyManager, JTextField inputScreen) {
        this.historyManager = historyManager;
        this.inputScreen = inputScreen;

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Create list model and list
        listModel = new DefaultListModel<>();
        historyList = new JList<>(listModel);
        historyList.setCellRenderer(new HistoryCellRenderer());
        historyList.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(historyList);
        add(scrollPane, BorderLayout.CENTER);

        // Load initial history
        refreshHistory();

        // Add mouse listener for selection and popup menu
        historyList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int index = historyList.locationToIndex(e.getPoint());
                    if (index != -1) {
                        Record record = listModel.getElementAt(index);
                        inputScreen.setText(record.getExpression());
                    }
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                showPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                showPopup(e);
            }

            private void showPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int index = historyList.locationToIndex(e.getPoint());
                    if (index != -1) {
                        historyList.setSelectedIndex(index);
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });

        // Create popup menu
        popupMenu = new JPopupMenu();
        initPopupMenu();
    }

    private void initPopupMenu() {
        // Copy result menu item
        JMenuItem copyResultItem = new JMenuItem("Copy Result");
        copyResultItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = historyList.getSelectedIndex();
                if (selectedIndex != -1) {
                    Record record = listModel.getElementAt(selectedIndex);
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                            new StringSelection(record.getResult()), null);
                }
            }
        });

        // Delete single item menu item
        JMenuItem deleteItem = new JMenuItem("Delete");
        deleteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = historyList.getSelectedIndex();
                if (selectedIndex != -1) {
                    historyManager.removeRecord(selectedIndex);
                    refreshHistory();
                }
            }
        });

        // Clear history menu item
        JMenuItem clearHistoryItem = new JMenuItem("Clear History");
        clearHistoryItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int option = JOptionPane.showConfirmDialog(HistoryPanel.this,
                        "Are you sure you want to clear all history?",
                        "Clear History", JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    historyManager.clearHistory();
                    refreshHistory();
                }
            }
        });

        popupMenu.add(copyResultItem);
        popupMenu.add(deleteItem);
        popupMenu.addSeparator();
        popupMenu.add(clearHistoryItem);
    }

    public void refreshHistory() {
        listModel.clear();
        List<Record> records = historyManager.getHistoryRecords();
        for (Record record : records) {
            listModel.addElement(record);
        }
    }

    public void exportToCSV(String filePath) {
        List<Record> records = historyManager.getHistoryRecords();
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write header
            writer.append("Expression,Result,Timestamp\n");

            // Write records
            for (Record record : records) {
                writer.append(escapeCsv(record.getExpression()))
                        .append(",")
                        .append(escapeCsv(record.getResult()))
                        .append(",")
                        .append(escapeCsv(record.getFormattedTimestamp()))
                        .append("\n");
            }

            JOptionPane.showMessageDialog(this, "History exported successfully!", "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error exporting history:", "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        // Escape quotes and commas
        String escaped = value.replaceAll("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"")) {
            escaped = "\"" + escaped + "\"";
        }
        return escaped;
    }

    // Custom cell renderer for history items
    private static class HistoryCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            Record record = (Record) value;
            label.setText(String.format("%s = %s\n%s", record.getExpression(), record.getResult(), record.getFormattedTimestamp()));
            label.setVerticalAlignment(SwingConstants.TOP);
            label.setBorder(new EmptyBorder(5, 5, 5, 5));
            return label;
        }
    }
}
