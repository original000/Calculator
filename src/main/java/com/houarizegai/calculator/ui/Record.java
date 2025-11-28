package com.houarizegai.calculator.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Record {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String expression;
    private String result;
    private String timestamp;

    // For Gson deserialization
    public Record() {
    }

    public Record(String expression, String result) {
        this.expression = expression;
        this.result = result;
        this.timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return String.format("%s = %s", expression, result);
    }
}
