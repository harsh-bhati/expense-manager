package com.expensemanager.expense_manager.service;

import com.expensemanager.expense_manager.repository.VendorCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CategorizationService {

    private final VendorCategoryRepository vendorCategoryRepository;

    // Default vendor-to-category mappings (fallback)
    private static final Map<String, String> DEFAULT_MAPPINGS = Map.ofEntries(
            Map.entry("swiggy", "Food"),
            Map.entry("zomato", "Food"),
            Map.entry("uber eats", "Food"),
            Map.entry("dominos", "Food"),
            Map.entry("mcdonalds", "Food"),
            Map.entry("starbucks", "Food"),
            Map.entry("dunzo", "Groceries"),
            Map.entry("bigbasket", "Groceries"),
            Map.entry("blinkit", "Groceries"),
            Map.entry("amazon", "Shopping"),
            Map.entry("flipkart", "Shopping"),
            Map.entry("myntra", "Shopping"),
            Map.entry("ola", "Transport"),
            Map.entry("uber", "Transport"),
            Map.entry("rapido", "Transport"),
            Map.entry("irctc", "Transport"),
            Map.entry("netflix", "Entertainment"),
            Map.entry("spotify", "Entertainment"),
            Map.entry("prime", "Entertainment"),
            Map.entry("hotstar", "Entertainment"),
            Map.entry("jio", "Utilities"),
            Map.entry("airtel", "Utilities"),
            Map.entry("electricity", "Utilities"),
            Map.entry("gas", "Utilities")
    );

    public CategorizationService(VendorCategoryRepository vendorCategoryRepository) {
        this.vendorCategoryRepository = vendorCategoryRepository;
    }

    public String getCategoryForVendor(String vendorName) {
        if (vendorName == null || vendorName.isBlank()) {
            return "Uncategorized";
        }

        // Check database first
        Optional<com.expensemanager.expense_manager.entity.VendorCategory> dbMapping =
                vendorCategoryRepository.findByVendorNameIgnoreCase(vendorName.trim());
        if (dbMapping.isPresent()) {
            return dbMapping.get().getCategory();
        }

        // Check default mappings (case-insensitive)
        String normalized = vendorName.trim().toLowerCase();
        for (Map.Entry<String, String> entry : DEFAULT_MAPPINGS.entrySet()) {
            if (normalized.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return "Uncategorized";
    }
}
