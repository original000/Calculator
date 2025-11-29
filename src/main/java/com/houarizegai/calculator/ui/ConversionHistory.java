package com.houarizegai.calculator.ui;

import java.util.ArrayList;
import java.util.List;

public class ConversionHistory {
    private static final int MAX_HISTORY_SIZE = 5;
    private List<HistoryItem> history;
    
    public ConversionHistory() {
        history = new ArrayList<>();
    }
    
    public void addItem(double value1, String unit1, double value2, String unit2) {
        HistoryItem item = new HistoryItem(value1, unit1, value2, unit2);
        
        // 如果已经存在相同的记录，先移除
        history.removeIf(h -> h.equals(item));
        
        // 添加到历史记录开头
        history.add(0, item);
        
        // 如果超过最大记录数，移除最后一个
        if (history.size() > MAX_HISTORY_SIZE) {
            history.remove(MAX_HISTORY_SIZE);
        }
    }
    
    public List<HistoryItem> getHistory() {
        return history;
    }
    
    public void clear() {
        history.clear();
    }
    
    public static class HistoryItem {
        private double value1;
        private String unit1;
        private double value2;
        private String unit2;
        
        public HistoryItem(double value1, String unit1, double value2, String unit2) {
            this.value1 = value1;
            this.unit1 = unit1;
            this.value2 = value2;
            this.unit2 = unit2;
        }
        
        public double getValue1() {
            return value1;
        }
        
        public String getUnit1() {
            return unit1;
        }
        
        public double getValue2() {
            return value2;
        }
        
        public String getUnit2() {
            return unit2;
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            HistoryItem that = (HistoryItem) obj;
            return Double.compare(that.value1, value1) == 0 &&
                    Double.compare(that.value2, value2) == 0 &&
                    unit1.equals(that.unit1) &&
                    unit2.equals(that.unit2);
        }
        
        @Override
        public String toString() {
            return String.format("%.4g %s = %.4g %s", value1, unit1, value2, unit2);
        }
    }
}