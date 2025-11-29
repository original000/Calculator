package com.houarizegai.calculator.ui;

import java.util.ArrayList;
import java.util.List;

public class ConversionHistory {
    private int maxSize;
    private List<ConversionRecord> records;
    
    public ConversionHistory(int maxSize) {
        this.maxSize = maxSize;
        this.records = new ArrayList<>();
    }
    
    public void addConversion(String category, double value1, String unit1, double value2, String unit2) {
        ConversionRecord newRecord = new ConversionRecord(category, value1, unit1, value2, unit2);
        
        // Remove if already exists (to keep only the latest)
        records.removeIf(record -> record.equals(newRecord));
        
        // Add to the beginning
        records.add(0, newRecord);
        
        // Trim if exceeds max size
        if (records.size() > maxSize) {
            records.remove(records.size() - 1);
        }
    }
    
    public List<ConversionRecord> getRecords() {
        return new ArrayList<>(records);
    }
    
    public void clear() {
        records.clear();
    }
    
    public int getSize() {
        return records.size();
    }
    
    public int getMaxSize() {
        return maxSize;
    }
    
    public static class ConversionRecord {
        private String category;
        private double value1;
        private String unit1;
        private double value2;
        private String unit2;
        
        public ConversionRecord(String category, double value1, String unit1, double value2, String unit2) {
            this.category = category;
            this.value1 = value1;
            this.unit1 = unit1;
            this.value2 = value2;
            this.unit2 = unit2;
        }
        
        public String getCategory() {
            return category;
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
        public String toString() {
            return String.format("%.4g %s = %.4g %s", value1, unit1, value2, unit2);
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            
            ConversionRecord other = (ConversionRecord) obj;
            return Double.compare(other.value1, value1) == 0 &&
                   Double.compare(other.value2, value2) == 0 &&
                   category.equals(other.category) &&
                   unit1.equals(other.unit1) &&
                   unit2.equals(other.unit2);
        }
        
        @Override
        public int hashCode() {
            int result = category.hashCode();
            long temp = Double.doubleToLongBits(value1);
            result = 31 * result + (int) (temp ^ (temp >>> 32));
            result = 31 * result + unit1.hashCode();
            temp = Double.doubleToLongBits(value2);
            result = 31 * result + (int) (temp ^ (temp >>> 32));
            result = 31 * result + unit2.hashCode();
            return result;
        }
    }
}