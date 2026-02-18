package com.expensemanager.expense_manager.service;

import com.expensemanager.expense_manager.dto.DashboardResponse;
import com.expensemanager.expense_manager.entity.Expense;
import com.expensemanager.expense_manager.repository.ExpenseRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategorizationService categorizationService;

    public ExpenseService(ExpenseRepository expenseRepository, CategorizationService categorizationService) {
        this.expenseRepository = expenseRepository;
        this.categorizationService = categorizationService;
    }

    public Expense saveExpense(Expense expense) {
        // Auto-assign category from vendor name
        if (expense.getCategory() == null || expense.getCategory().isBlank()) {
            expense.setCategory(categorizationService.getCategoryForVendor(expense.getVendorName()));
        }

        expense = expenseRepository.save(expense);
        checkAndFlagAnomaly(expense);
        return expenseRepository.save(expense);
    }

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public List<Expense> getByCategory(String category) {
        return expenseRepository.findByCategory(category);
    }

    public List<Expense> uploadFromCsv(MultipartFile file) throws IOException {
        List<Expense> savedExpenses = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setIgnoreHeaderCase(true)
                    .setTrim(true)
                    .build());

            for (CSVRecord record : parser) {
                try {
                    Expense expense = parseCsvRecord(record);
                    if (expense != null) {
                        savedExpenses.add(saveExpense(expense));
                    }
                } catch (Exception e) {
                    // Skip invalid rows
                }
            }
        }

        return savedExpenses;
    }

    private Expense parseCsvRecord(CSVRecord record) {
        String dateStr = getCsvValue(record, "date", "Date");
        String amountStr = getCsvValue(record, "amount", "Amount");
        String vendorName = getCsvValue(record, "vendor", "Vendor", "Vendor Name", "vendorName");
        String description = getCsvValue(record, "description", "Description");

        if (amountStr == null || amountStr.isBlank()) return null;

        Expense expense = new Expense();
        expense.setDate(parseDate(dateStr));
        expense.setAmount(parseAmount(amountStr));
        expense.setVendorName(vendorName != null ? vendorName : "");
        expense.setDescription(description != null ? description : "");
        expense.setCategory(categorizationService.getCategoryForVendor(vendorName));

        return expense;
    }

    private String getCsvValue(CSVRecord record, String... possibleHeaders) {
        for (String header : possibleHeaders) {
            try {
                String value = record.get(header);
                if (value != null && !value.isBlank()) return value;
            } catch (IllegalArgumentException ignored) {}
        }
        return null;
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return LocalDate.now();
        try {
            return LocalDate.parse(dateStr.trim());
        } catch (Exception e) {
            try {
                return LocalDate.parse(dateStr.trim().substring(0, 10));
            } catch (Exception ex) {
                return LocalDate.now();
            }
        }
    }

    private Double parseAmount(String amountStr) {
        if (amountStr == null || amountStr.isBlank()) return 0.0;
        return Double.parseDouble(amountStr.replaceAll("[^\\d.-]", ""));
    }

    private void checkAndFlagAnomaly(Expense expense) {
        List<Expense> sameCategory = expenseRepository.findByCategory(expense.getCategory());
        // Exclude current expense when calculating average
        double avgAmount = sameCategory.stream()
                .filter(e -> expense.getId() == null || !e.getId().equals(expense.getId()))
                .mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0)
                .average()
                .orElse(0);

        if (avgAmount > 0 && expense.getAmount() != null && expense.getAmount() > avgAmount * 3) {
            expense.setAnomaly(true);
        }
    }

    public DashboardResponse getDashboard(int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Expense> monthlyExpenses = expenseRepository.findByDateRange(startDate, endDate);

        // Monthly totals per category
        Map<String, Double> totalsByCategory = monthlyExpenses.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getCategory() != null ? e.getCategory() : "Uncategorized",
                        Collectors.summingDouble(e -> e.getAmount() != null ? e.getAmount() : 0)
                ));

        // Top 5 vendors by total spend
        List<DashboardResponse.VendorSpend> topVendors = monthlyExpenses.stream()
                .filter(e -> e.getVendorName() != null && !e.getVendorName().isBlank())
                .collect(Collectors.groupingBy(
                        e -> e.getVendorName().trim(),
                        Collectors.summingDouble(e -> e.getAmount() != null ? e.getAmount() : 0)
                ))
                .entrySet().stream()
                .map(e -> new DashboardResponse.VendorSpend(e.getKey(), e.getValue()))
                .sorted((a, b) -> Double.compare(b.getTotalSpend(), a.getTotalSpend()))
                .limit(5)
                .collect(Collectors.toList());

        // Anomalies
        List<Expense> anomalies = expenseRepository.findByAnomalyTrue().stream()
                .filter(e -> !e.getDate().isBefore(startDate) && !e.getDate().isAfter(endDate))
                .collect(Collectors.toList());

        return new DashboardResponse(totalsByCategory, topVendors, anomalies);
    }
}
