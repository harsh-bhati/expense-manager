package com.expensemanager.expense_manager.controller;

import com.expensemanager.expense_manager.dto.DashboardResponse;
import com.expensemanager.expense_manager.entity.Expense;
import com.expensemanager.expense_manager.service.ExpenseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin("*")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public Expense addExpense(@RequestBody Expense expense) {
        return expenseService.saveExpense(expense);
    }

    @GetMapping
    public List<Expense> getAll() {
        return expenseService.getAllExpenses();
    }

    @GetMapping("/category/{category}")
    public List<Expense> getByCategory(@PathVariable String category) {
        return expenseService.getByCategory(category);
    }

    @PostMapping("/upload")
    public ResponseEntity<List<Expense>> uploadCsv(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            if (!file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
                return ResponseEntity.badRequest().build();
            }
            List<Expense> saved = expenseService.uploadFromCsv(file);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard(
            @RequestParam(defaultValue = "2026") int year,
            @RequestParam(defaultValue = "2") int month) {
        return expenseService.getDashboard(year, month);
    }
}
