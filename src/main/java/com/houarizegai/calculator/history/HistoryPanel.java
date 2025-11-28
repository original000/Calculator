package com.houarizegai.calculator.history;

import com.houarizegai.calculator.history.CalculatorRecord;
import com.houarizegai.calculator.history.HistoryManager;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.List;

public class HistoryPanel extends JPanel {
    private JList<String> historyList;
    private DefaultListModel<String> listModel;
    private HistoryManager historyManager;

    public HistoryPanel(HistoryManager historyManager) {
        this.historyManager = historyManager;
        this.listModel = new DefaultListModel<>();
        this.historyList = new JList<>(listModel);
        
        // Setup list style
        historyList.setFont(new Font("Arial", Font.PLAIN, 14));
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(250, 400));
        
        // Set layout
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        
        // Add mouse click event
        historyList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedIndex = historyList.getSelectedIndex();
                    if (selectedIndex >= 0 && selectedIndex < historyManager.getRecords().size()) {
                        // When a history item is clicked, set the result to input screen
                        CalculatorRecord record = historyManager.getRecords().get(selectedIndex);
                        // This will be handled by the listener in CalculatorUI
                    }
                }
            }
        });
        
        // Add right-click menu
        addRightClickMenu();
        
        // Initial load of history
        refreshHistory();
    }
    
    public void refreshHistory() {
        listModel.clear();
        List<CalculatorRecord> records = historyManager.getRecords();
        for (CalculatorRecord record : records) {
            listModel.addElement(record.getFormattedTime() + " - " + record.getExpression() + " = " + record.getResult());
        }
    }
    
    private void addRightClickMenu() {
        JPopupMenu popupMenu = new JPopupMenu();
        
        // Copy result menu item
        JMenuItem copyResultItem = new JMenuItem("Copy Result");
        copyResultItem.addActionListener(e -> {
            int selectedIndex = historyList.getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < historyManager.getRecords().size()) {
                CalculatorRecord record = historyManager.getRecords().get(selectedIndex);
                StringSelection stringSelection = new StringSelection(record.getResult());
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
            }
        });
        
        // Copy expression menu item
        JMenuItem copyExpressionItem = new JMenuItem("Copy Expression");
        copyExpressionItem.addActionListener(e -> {
            int selectedIndex = historyList.getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < historyManager.getRecords().size()) {
                CalculatorRecord record = historyManager.getRecords().get(selectedIndex);
                StringSelection stringSelection = new StringSelection(record.getExpression());
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
            }
        });
        
        // Delete item menu item
        JMenuItem deleteItem = new JMenuItem("Delete Item");
        deleteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = historyList.getSelectedIndex();
                if (selectedIndex >= 0 && selectedIndex < historyManager.getRecords().size()) {
                    historyManager.removeRecord(selectedIndex);
                    refreshHistory();
                }
            }
        });
        
        // Clear history menu item
        JMenuItem clearItem = new JMenuItem("Clear History");
        clearItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(
                        HistoryPanel.this,
                        "Are you sure to clear all history records?",
                        "Confirm Clear",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    historyManager.clearHistory();
                    refreshHistory();
                }
            }
        });
        
        popupMenu.add(copyResultItem);
        popupMenu.addSeparator();
        popupMenu.add(deleteItem);
        popupMenu.add(clearItem);
        
        // Add mouse adapter to show right-click menu
        historyList.addMouseListener(new MouseAdapter() {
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
                    if (index >= 0) {
                        historyList.setSelectedIndex(index);
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
    }
    
    public JList<String> getHistoryList() {
        return historyList;
    }
    
    // StringSelection class for clipboard operations
    private static class StringSelection implements Transferable {
        private final String data;
        
        public StringSelection(String data) {
            this.data = data;
        }
        
        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[] { DataFlavor.stringFlavor };
        }
        
        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return flavor.equals(DataFlavor.stringFlavor);
        }
        
        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return data;
        }
    }
}