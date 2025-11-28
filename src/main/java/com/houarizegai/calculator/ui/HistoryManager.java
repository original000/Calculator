package com.houarizegai.calculator.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HistoryManager {
    private static final String HISTORY_FILE = "history.json";
    private static final int MAX_HISTORY_SIZE = 100;
    private static final Gson gson;
    private final List<Record> historyRecords;

    static {
        // Configure Gson to handle LocalDateTime
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeTypeAdapter());
        gson = gsonBuilder.setPrettyPrinting().create();
    }

    public HistoryManager() {
        historyRecords = new ArrayList<>();
        loadHistory();
    }

    public void addRecord(String expression, String result) {
        Record record = new Record(expression, result);
        historyRecords.add(0, record); // Add to the top

        // Keep only the last 100 records
        if (historyRecords.size() > MAX_HISTORY_SIZE) {
            historyRecords.remove(historyRecords.size() - 1);
        }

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

    public Record getRecord(int index) {
        if (index >= 0 && index < historyRecords.size()) {
            return historyRecords.get(index);
        }
        return null;
    }

    private void saveHistory() {
        try (Writer writer = new FileWriter(HISTORY_FILE)) {
            gson.toJson(historyRecords, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadHistory() {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            return;
        }

        try (Reader reader = new FileReader(file)) {
            Record[] records = gson.fromJson(reader, Record[].class);
            if (records != null) {
                for (Record record : records) {
                    historyRecords.add(record);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Custom TypeAdapter for LocalDateTime
    private static class LocalDateTimeTypeAdapter extends TypeAdapter<LocalDateTime> {
        private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            out.value(value.format(formatter));
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            return LocalDateTime.parse(in.nextString(), formatter);
        }
    }
}
