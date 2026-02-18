package com.expensemanager.expense_manager.dto;

import com.expensemanager.expense_manager.entity.Expense;

import java.util.List;
import java.util.Map;

public class DashboardResponse {

    private Map<String, Double> monthlyTotalsByCategory;
    private List<VendorSpend> topVendors;
    private List<Expense> anomalies;

    public DashboardResponse() {}

    public DashboardResponse(Map<String, Double> monthlyTotalsByCategory,
                             List<VendorSpend> topVendors,
                             List<Expense> anomalies) {
        this.monthlyTotalsByCategory = monthlyTotalsByCategory;
        this.topVendors = topVendors;
        this.anomalies = anomalies;
    }

    public Map<String, Double> getMonthlyTotalsByCategory() { return monthlyTotalsByCategory; }
    public void setMonthlyTotalsByCategory(Map<String, Double> monthlyTotalsByCategory) {
        this.monthlyTotalsByCategory = monthlyTotalsByCategory;
    }

    public List<VendorSpend> getTopVendors() { return topVendors; }
    public void setTopVendors(List<VendorSpend> topVendors) { this.topVendors = topVendors; }

    public List<Expense> getAnomalies() { return anomalies; }
    public void setAnomalies(List<Expense> anomalies) { this.anomalies = anomalies; }

    public static class VendorSpend {
        private String vendorName;
        private Double totalSpend;

        public VendorSpend() {}

        public VendorSpend(String vendorName, Double totalSpend) {
            this.vendorName = vendorName;
            this.totalSpend = totalSpend;
        }

        public String getVendorName() { return vendorName; }
        public void setVendorName(String vendorName) { this.vendorName = vendorName; }

        public Double getTotalSpend() { return totalSpend; }
        public void setTotalSpend(Double totalSpend) { this.totalSpend = totalSpend; }
    }
}
