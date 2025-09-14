package com.expensetracker.report.controller;

import com.expensetracker.expense.model.Expense;
import com.expensetracker.report.service.ReportService;
import com.expensetracker.user.model.User;
import com.expensetracker.user.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final UserService userService;

    public ReportController(ReportService reportService, UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/totalExpenses")
    public ResponseEntity<BigDecimal> getTotalExpenses(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User currentUser = getCurrentUser();
        BigDecimal totalExpenses = reportService.getTotalExpenses(currentUser, startDate, endDate);
        return new ResponseEntity<>(totalExpenses, HttpStatus.OK);
    }

    @GetMapping("/categoryDistribution")
    public ResponseEntity<Map<String, BigDecimal>> getCategoryDistribution(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User currentUser = getCurrentUser();
        Map<String, BigDecimal> categoryDistribution = reportService.getCategoryDistribution(currentUser, startDate, endDate);
        return new ResponseEntity<>(categoryDistribution, HttpStatus.OK);
    }

    @GetMapping("/dailySpending")
    public ResponseEntity<Map<LocalDate, BigDecimal>> getDailySpending(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User currentUser = getCurrentUser();
        Map<LocalDate, BigDecimal> dailySpending = reportService.getDailySpending(currentUser, startDate, endDate);
        return new ResponseEntity<>(dailySpending, HttpStatus.OK);
    }

    @GetMapping("/allExpenses")
    public ResponseEntity<List<Expense>> getAllExpensesForUser() {
        User currentUser = getCurrentUser();
        List<Expense> expenses = reportService.getExpensesForUser(currentUser);
        return new ResponseEntity<>(expenses, HttpStatus.OK);
    }
}