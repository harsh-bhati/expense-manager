package com.expensemanager.expense_manager.repository;

import com.expensemanager.expense_manager.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByCategory(String category);

    List<Expense> findByAnomalyTrue();

    @Query("SELECT e FROM Expense e WHERE e.date >= :startDate AND e.date <= :endDate")
    List<Expense> findByDateRange(LocalDate startDate, LocalDate endDate);

}
