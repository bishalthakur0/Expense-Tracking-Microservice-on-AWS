package com.expensetracker.expense.service;

import com.expensetracker.expense.model.Expense;
import com.expensetracker.expense.repository.ExpenseRepository;
import com.expensetracker.user.model.User;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Expense addExpense(Expense expense, User user) {
        expense.setUser(user);
        return expenseRepository.save(expense);
    }

    public Optional<Expense> getExpenseById(Long id, User user) {
        return expenseRepository.findById(id).filter(expense -> expense.getUser().equals(user));
    }

    public List<Expense> getAllExpensesByUser(User user) {
        return expenseRepository.findByUser(user);
    }

    public Expense updateExpense(Long id, Expense updatedExpense, User user) {
        return expenseRepository.findById(id).map(expense -> {
            if (!expense.getUser().equals(user)) {
                throw new SecurityException("User not authorized to update this expense");
            }
            expense.setDescription(updatedExpense.getDescription());
            expense.setAmount(updatedExpense.getAmount());
            expense.setCategory(updatedExpense.getCategory());
            expense.setDate(updatedExpense.getDate());
            return expenseRepository.save(expense);
        }).orElseThrow(() -> new RuntimeException("Expense not found"));
    }

    public void deleteExpense(Long id, User user) {
        expenseRepository.findById(id).ifPresent(expense -> {
            if (!expense.getUser().equals(user)) {
                throw new SecurityException("User not authorized to delete this expense");
            }
            expenseRepository.delete(expense);
        });
    }

    public List<Expense> getExpensesByDateRange(User user, LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByUserAndDateBetween(user, startDate, endDate);
    }

    public List<Expense> getExpensesByCategory(User user, String category) {
        return expenseRepository.findByUserAndCategory(user, category);
    }
}