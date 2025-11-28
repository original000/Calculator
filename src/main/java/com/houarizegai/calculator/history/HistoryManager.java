package com.houarizegai.calculator.history;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class HistoryManager {
    private static final String HISTORY_FILE = "history.json";
    private static final int MAX_HISTORY_SIZE = 100;
    private final List<CalculatorRecord> historyRecords;
    private final Gson gson;
    
    public HistoryManager() {
        this.historyRecords = new ArrayList<>();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        loadHistory();
    }
    
    public void addRecord(String expression, String result) {
        CalculatorRecord record = new CalculatorRecord(expression, result);
        historyRecords.add(0, record); // Add to beginning
        
        // Limit history size
        if (historyRecords.size() > MAX_HISTORY_SIZE) {
            historyRecords.remove(historyRecords.size() - 1);
        }
        
        saveHistory();
    }
    
    public List<CalculatorRecord> getRecords() {
        return new ArrayList<>(historyRecords);
    }
    
    public List<CalculatorRecord> getHistoryRecords() {
        return new ArrayList<>(historyRecords);
    }
    
    public void removeRecord(int index) {
        if (index >= 0 && index < historyRecords.size()) {
            historyRecords.remove(index);
            saveHistory();
        }
    }
    
    public void clearHistory() {
        historyRecords.clear();
        saveHistory();
    }
    
    private void saveHistory() {
        try (FileWriter writer = new FileWriter(HISTORY_FILE, StandardCharsets.UTF_8)) {
            gson.toJson(historyRecords, writer);
        } catch (IOException e) {
            System.err.println("Failed to save history: " + e.getMessage());
        }
    }
    
    private void loadHistory() {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            return;
        }
        
        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            Type type = new TypeToken<List<CalculatorRecord>>(){}.getType();
            List<CalculatorRecord> loadedRecords = gson.fromJson(reader, type);
            if (loadedRecords != null) {
                historyRecords.addAll(loadedRecords);
            }
        } catch (IOException e) {
            System.err.println("Failed to load history: " + e.getMessage());
        }
    }
    
    public void exportToCsv(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, StandardCharsets.UTF_8))) {
            // Write header
            writer.write("Expression,Result,Timestamp\n");
            
            // Write data
            for (CalculatorRecord record : historyRecords) {
                writer.write("\"" + record.getExpression().replace(",", ",") + "\"" + ",");
                writer.write("\"" + record.getResult().replace(",", ",") + "\"" + ",");
                writer.write("\"" + record.getFormattedTime() + "\"\n");
            }
        }
    }
}