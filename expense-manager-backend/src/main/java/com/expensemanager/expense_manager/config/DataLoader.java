package com.expensemanager.expense_manager.config;

import com.expensemanager.expense_manager.entity.VendorCategory;
import com.expensemanager.expense_manager.repository.VendorCategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final VendorCategoryRepository vendorCategoryRepository;

    public DataLoader(VendorCategoryRepository vendorCategoryRepository) {
        this.vendorCategoryRepository = vendorCategoryRepository;
    }

    @Override
    public void run(String... args) {
        if (vendorCategoryRepository.count() > 0) return;

        List<VendorCategory> defaults = List.of(
                new VendorCategory("Swiggy", "Food"),
                new VendorCategory("Zomato", "Food"),
                new VendorCategory("Amazon", "Shopping"),
                new VendorCategory("Flipkart", "Shopping"),
                new VendorCategory("Uber", "Transport"),
                new VendorCategory("Ola", "Transport"),
                new VendorCategory("Netflix", "Entertainment"),
                new VendorCategory("Spotify", "Entertainment"),
                new VendorCategory("Blinkit", "Groceries"),
                new VendorCategory("BigBasket", "Groceries")
        );
        vendorCategoryRepository.saveAll(defaults);
    }
}
