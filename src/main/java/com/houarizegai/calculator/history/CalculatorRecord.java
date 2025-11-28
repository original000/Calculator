package com.houarizegai.calculator.history;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Data class representing a single history record
 */
public class CalculatorRecord {
    private String expression;
    private String result;
    private long timestamp;
    private String formattedTime;

    /**
     * Default constructor for Gson deserialization
     */
    public CalculatorRecord() {
        // Default constructor for Gson deserialization
    }

    /**
     * Constructor
     * @param expression The calculation expression
     * @param result The calculation result
     */
    public CalculatorRecord(String expression, String result) {
        this.expression = expression;
        this.result = result;
        this.timestamp = System.currentTimeMillis();
        this.formattedTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * Get the expression
     * @return Expression string
     */
    public String getExpression() {
        return expression;
    }

    /**
     * Set the expression
     * @param expression Expression string
     */
    public void setExpression(String expression) {
        this.expression = expression;
    }

    /**
     * Get the result
     * @return Result string
     */
    public String getResult() {
        return result;
    }

    /**
     * Set the result
     * @param result Result string
     */
    public void setResult(String result) {
        this.result = result;
    }

    /**
     * Get the timestamp
     * @return Timestamp
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Set the timestamp
     * @param timestamp Timestamp
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Get formatted time
     * @return Formatted time string
     */
    public String getFormattedTime() {
        return formattedTime;
    }

    /**
     * Set formatted time
     * @param formattedTime Formatted time string
     */
    public void setFormattedTime(String formattedTime) {
        this.formattedTime = formattedTime;
    }

    @Override
    public String toString() {
        return formattedTime + " - " + expression + " = " + result;
    }
}