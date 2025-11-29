package com.houarizegai.calculator.converter;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.function.Consumer;

public class ConversionHistory {
    
    private static final int MAX_HISTORY_SIZE = 5;
    private final Queue<ConversionRecord> history = new LinkedList<>();
    private final List<Consumer<List<ConversionRecord>>> listeners = new ArrayList<>();
    private final String category;
    
    public ConversionHistory(String category) {
        this.category = category;
    }
    
    // 添加转换记录
    public synchronized void addRecord(double fromValue, String fromUnit, double toValue, String toUnit) {
        ConversionRecord record = new ConversionRecord(fromValue, fromUnit, toValue, toUnit);
        
        // 避免重复记录
        if (!history.isEmpty() && history.peek().equals(record)) {
            return;
        }
        
        // 保持历史记录大小限制
        if (history.size() >= MAX_HISTORY_SIZE) {
            history.poll();
        }
        
        history.offer(record);
        notifyListeners();
    }
    
    // 获取历史记录列表
    public synchronized List<ConversionRecord> getHistory() {
        return new ArrayList<>(history);
    }
    
    // 清空历史记录
    public synchronized void clear() {
        history.clear();
        notifyListeners();
    }
    
    // 添加历史记录变化监听器
    public void addListener(Consumer<List<ConversionRecord>> listener) {
        listeners.add(listener);
        // 立即通知一次当前历史
        listener.accept(getHistory());
    }
    
    // 移除监听器
    public void removeListener(Consumer<List<ConversionRecord>> listener) {
        listeners.remove(listener);
    }
    
    // 通知所有监听器
    private void notifyListeners() {
        List<ConversionRecord> currentHistory = getHistory();
        for (Consumer<List<ConversionRecord>> listener : listeners) {
            listener.accept(currentHistory);
        }
    }
    
    // 转换记录内部类
    public static class ConversionRecord {
        private final double fromValue;
        private final String fromUnit;
        private final double toValue;
        private final String toUnit;
        
        public ConversionRecord(double fromValue, String fromUnit, double toValue, String toUnit) {
            this.fromValue = fromValue;
            this.fromUnit = fromUnit;
            this.toValue = toValue;
            this.toUnit = toUnit;
        }
        
        public double getFromValue() {
            return fromValue;
        }
        
        public String getFromUnit() {
            return fromUnit;
        }
        
        public double getToValue() {
            return toValue;
        }
        
        public String getToUnit() {
            return toUnit;
        }
        
        @Override
        public String toString() {
            // 格式化输出，避免过多小数位
            String fromValueStr = formatValue(fromValue);
            String toValueStr = formatValue(toValue);
            return String.format("%s %s = %s %s", fromValueStr, fromUnit, toValueStr, toUnit);
        }
        
        private String formatValue(double value) {
            if (Math.abs(value - Math.round(value)) < 1e-10) {
                return String.valueOf((long) value);
            }
            return String.format("%.10g", value).replaceAll("\\.?0+$", "");
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            
            ConversionRecord other = (ConversionRecord) obj;
            return Double.compare(other.fromValue, fromValue) == 0 &&
                   Double.compare(other.toValue, toValue) == 0 &&
                   fromUnit.equals(other.fromUnit) &&
                   toUnit.equals(other.toUnit);
        }
        
        @Override
        public int hashCode() {
            int result = Double.hashCode(fromValue);
            result = 31 * result + fromUnit.hashCode();
            result = 31 * result + Double.hashCode(toValue);
            result = 31 * result + toUnit.hashCode();
            return result;
        }
    }
}