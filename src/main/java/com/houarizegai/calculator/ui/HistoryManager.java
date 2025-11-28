package com.houarizegai.calculator.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class HistoryManager {
    private static final String HISTORY_FILE_PATH = "history.json";
    private static final int MAX_HISTORY_SIZE = 100;
    private final List<Record> historyRecords;
    private final Gson gson;

    public HistoryManager() {
        gson = new GsonBuilder().setPrettyPrinting().create();
        historyRecords = loadHistory();
    }

    private List<Record> loadHistory() {
        File historyFile = new File(HISTORY_FILE_PATH);
        if (!historyFile.exists()) {
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(historyFile)) {
            Type listType = new TypeToken<ArrayList<Record>>() {}.getType();
            return gson.fromJson(reader, listType);
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public void saveHistory() {
        try (Writer writer = new FileWriter(HISTORY_FILE_PATH)) {
            gson.toJson(historyRecords, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addRecord(Record record) {
        // Remove oldest record if history exceeds max size
        if (historyRecords.size() >= MAX_HISTORY_SIZE) {
            historyRecords.remove(0);
        }
        historyRecords.add(record);
        saveHistory();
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

    public List<Record> getHistoryRecords() {
        return new ArrayList<>(historyRecords);
    }
}
