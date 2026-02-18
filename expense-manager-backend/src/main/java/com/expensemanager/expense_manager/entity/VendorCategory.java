package com.expensemanager.expense_manager.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vendor_category")
public class VendorCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String vendorName;

    @Column(nullable = false)
    private String category;

    public VendorCategory() {}

    public VendorCategory(String vendorName, String category) {
        this.vendorName = vendorName;
        this.category = category;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
