package com.houarizegai.calculator.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Record {
    private String expression;
    private String result;
    private LocalDateTime timestamp;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Record() {
    }

    public Record(String expression, String result) {
        this.expression = expression;
        this.result = result;
        this.timestamp = LocalDateTime.now();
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

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(formatter);
    }

    @Override
    public String toString() {
        return String.format("%s = %s\n%s", expression, result, getFormattedTimestamp());
    }
}
