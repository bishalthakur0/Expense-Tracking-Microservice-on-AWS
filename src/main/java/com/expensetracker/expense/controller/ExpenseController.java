package com.expensetracker.expense.controller;

import com.expensetracker.expense.model.Expense;
import com.expensetracker.expense.service.ExpenseService;
import com.expensetracker.user.model.User;
import com.expensetracker.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final UserService userService;

    public ExpenseController(ExpenseService expenseService, UserService userService) {
        this.expenseService = expenseService;
        this.userService = userService;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PostMapping
    public ResponseEntity<Expense> addExpense(@RequestBody Expense expense) {
        User currentUser = getCurrentUser();
        Expense newExpense = expenseService.addExpense(expense, currentUser);
        return new ResponseEntity<>(newExpense, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Expense> getExpenseById(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        return expenseService.getExpenseById(id, currentUser)
                .map(expense -> new ResponseEntity<>(expense, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping
    public ResponseEntity<List<Expense>> getAllExpenses() {
        User currentUser = getCurrentUser();
        List<Expense> expenses = expenseService.getAllExpensesByUser(currentUser);
        return new ResponseEntity<>(expenses, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Expense> updateExpense(@PathVariable Long id, @RequestBody Expense expense) {
        User currentUser = getCurrentUser();
        try {
            Expense updatedExpense = expenseService.updateExpense(id, expense, currentUser);
            return new ResponseEntity<>(updatedExpense, HttpStatus.OK);
        } catch (SecurityException e) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        try {
            expenseService.deleteExpense(id, currentUser);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (SecurityException e) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/filterByDate")
    public ResponseEntity<List<Expense>> getExpensesByDateRange(
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate) {
        User currentUser = getCurrentUser();
        List<Expense> expenses = expenseService.getExpensesByDateRange(currentUser, startDate, endDate);
        return new ResponseEntity<>(expenses, HttpStatus.OK);
    }

    @GetMapping("/filterByCategory")
    public ResponseEntity<List<Expense>> getExpensesByCategory(
            @RequestParam("category") String category) {
        User currentUser = getCurrentUser();
        List<Expense> expenses = expenseService.getExpensesByCategory(currentUser, category);
        return new ResponseEntity<>(expenses, HttpStatus.OK);
    }
}