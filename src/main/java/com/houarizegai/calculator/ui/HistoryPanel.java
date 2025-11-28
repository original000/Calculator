package com.houarizegai.calculator.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.awt.datatransfer.StringSelection;

public class HistoryPanel extends JPanel {
    private final JList<Record> historyList;
    private final DefaultListModel<Record> listModel;
    private final HistoryManager historyManager;
    private final JTextField inputScreen;

    public HistoryPanel(JTextField inputScreen) {
        this.inputScreen = inputScreen;
        historyManager = new HistoryManager();
        listModel = new DefaultListModel<>();
        historyList = new JList<>(listModel);

        // Load existing history
        loadHistory();

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Create header label
        JLabel headerLabel = new JLabel("History");
        headerLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        headerLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(headerLabel, BorderLayout.NORTH);

        // Create scroll pane for history list
        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(200, 0));
        add(scrollPane, BorderLayout.CENTER);

        // Add mouse listener for history list
        historyList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    Record selectedRecord = historyList.getSelectedValue();
                    if (selectedRecord != null) {
                        inputScreen.setText(selectedRecord.getExpression());
                    }
                }
            }
        });

        // Add right-click menu
        JPopupMenu popupMenu = createPopupMenu();
        historyList.setComponentPopupMenu(popupMenu);
    }

    private JPopupMenu createPopupMenu() {
        JPopupMenu popupMenu = new JPopupMenu();

        // Copy Result menu item
        JMenuItem copyResultItem = new JMenuItem("Copy Result");
        copyResultItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Record selectedRecord = historyList.getSelectedValue();
                if (selectedRecord != null) {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                            new StringSelection(selectedRecord.getResult()), null);
                }
            }
        });

        // Delete menu item
        JMenuItem deleteItem = new JMenuItem("Delete");
        deleteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = historyList.getSelectedIndex();
                if (selectedIndex != -1) {
                    historyManager.removeRecord(selectedIndex);
                    listModel.remove(selectedIndex);
                }
            }
        });

        // Clear History menu item
        JMenuItem clearHistoryItem = new JMenuItem("Clear History");
        clearHistoryItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(
                        HistoryPanel.this,
                        "Are you sure you want to clear all history?",
                        "Clear History",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    historyManager.clearHistory();
                    listModel.clear();
                }
            }
        });

        popupMenu.add(copyResultItem);
        popupMenu.add(deleteItem);
        popupMenu.addSeparator();
        popupMenu.add(clearHistoryItem);

        return popupMenu;
    }

    public void addRecord(Record record) {
        historyManager.addRecord(record);
        listModel.addElement(record);
    }

    private void loadHistory() {
        List<Record> records = historyManager.getHistoryRecords();
        for (Record record : records) {
            listModel.addElement(record);
        }
    }

    public void exportToCSV(String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write header
            writer.append("Expression,Result,Timestamp\n");

            // Write records
            List<Record> records = historyManager.getHistoryRecords();
            for (Record record : records) {
                writer.append(escapeCsvField(record.getExpression()))
                        .append(",")
                        .append(escapeCsvField(record.getResult()))
                        .append(",")
                        .append(escapeCsvField(record.getTimestamp()))
                        .append("\n");
            }

            JOptionPane.showMessageDialog(
                    this,
                    "History exported to CSV successfully!",
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error exporting history to CSV: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        // Escape double quotes by replacing with two double quotes
        String escaped = field.replace("\"", "\"\"");
        // If field contains comma, newline, or double quote, wrap in double quotes
        if (escaped.contains(",") || escaped.contains("\n") || escaped.contains("\r") || escaped.contains("\"")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
