package com.expensemanager.expense_manager.repository;

import com.expensemanager.expense_manager.entity.VendorCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VendorCategoryRepository extends JpaRepository<VendorCategory, Long> {

    Optional<VendorCategory> findByVendorNameIgnoreCase(String vendorName);
}
