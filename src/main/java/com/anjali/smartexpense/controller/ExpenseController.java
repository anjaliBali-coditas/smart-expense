package com.anjali.smartexpense.controller;

import com.anjali.smartexpense.dto.ApiResponse;
import com.anjali.smartexpense.model.Expense;
import com.anjali.smartexpense.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
public class ExpenseController {
    LocalDate today = LocalDate.now();
    private final ExpenseRepository expenseRepository;

    @PostMapping
    public ApiResponse createExpense(@RequestBody Expense expense){
        Expense savedExpense = expenseRepository.save(expense);
        return new ApiResponse("success","Expense added successfully",savedExpense);
    }
    @GetMapping
    public List<Expense> getAllExpenses(){
        return expenseRepository.findAll();
    }
    @GetMapping("/category/{category}")
    public List<Expense> getByCategory(@PathVariable String category){
        return expenseRepository.findByCategory(category);
    }
    @GetMapping("/date")
    public List<Expense> getByDate(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate){
        return expenseRepository.findByDateBetween(startDate,endDate);
    }
    @GetMapping("total")
    public Double getTotalExpense(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate){
        return expenseRepository.sumOfAmount(startDate,endDate);
    }
    @GetMapping("category-summary")
    public List<Object[]> getCategorySum(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate){
        return expenseRepository.groupingWithCategory(startDate,endDate);
    }
    @GetMapping("maximum-spent")
    public List<Object[]> getMaximumSpend(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate){
        return expenseRepository.highestSpent(startDate,endDate);
    }

    @GetMapping("monthly-spent")
    public String getMonthlySpent(){
        Double currentMonth = expenseRepository.sumOfAmount(today.withDayOfMonth(1),today);
        Double previousMonth = expenseRepository.sumOfAmount(today.minusMonths(1).withDayOfMonth(1),today.withDayOfMonth(1).minusDays(1));
        currentMonth = currentMonth == null ? 0 : currentMonth;
        previousMonth = previousMonth == null ? 0 : previousMonth;
        Double percentage = ((currentMonth - previousMonth)/previousMonth)*100;
        if(percentage == 0){
            return "No change in spending";
        } else if (percentage > 0) {
            return "You spent "+Math.round(Math.abs(percentage))+"% more than last month";
        } else{
            return "You spent "+Math.round(Math.abs(percentage))+"% less than last month";
        }
    }

    @GetMapping("budget-alert")
    public String getBudget(@RequestParam Integer totalBudget){
        Double currentMonth = expenseRepository.sumOfAmount(today.withDayOfMonth(1),today);
        currentMonth = currentMonth == null ? 0 : currentMonth;
        Double budgetPercent = (currentMonth/totalBudget)*100;
        if(budgetPercent > 100){
            return "You have exceeded your budget!";
        } else if (budgetPercent > 80) {
            return "You have used "+Math.round(Math.abs(totalBudget))+"% of your budget";
        }else {
            return "You are within budget";
        }
    }

    @GetMapping("predict-expense")
    public String predictExpense(){
        Double currentMonth = expenseRepository.sumOfAmount(today.withDayOfMonth(1),today);
        Integer daysPassed = today.getDayOfMonth();
        Integer totalDays = today.lengthOfMonth();
        Double average = currentMonth / daysPassed;
        Double predicted = average * totalDays;
        return "At this rate, you'll spend Rs."+Math.round(predicted)+" this month";
    }

    @DeleteMapping("/{id}")
    public ApiResponse deleteExpense(@PathVariable Long id) {
        if (expenseRepository.existsById(id)) {
            expenseRepository.deleteById(id);
            return new ApiResponse("Success", "Expense deleted successfully", null);
        } else {
            return new ApiResponse("Success", "Expense not found", null);
        }
    }

    @PutMapping("/{id}")
    public ApiResponse updateExpense(@PathVariable Long id, @RequestBody Expense expense){
        if(expenseRepository.existsById(id)){
            Expense updatedExpense = expenseRepository.findById(id).get();
            updatedExpense.setAmount(expense.getAmount());
            updatedExpense.setCategory(expense.getCategory());
            updatedExpense.setDescription(expense.getDescription());
            updatedExpense.setDate(expense.getDate());

            Expense saved = expenseRepository.save(updatedExpense);
            return new ApiResponse("Success","Expense updated successfully",saved);
        }else{
            return new ApiResponse("Success","Expense not found",null);
        }
    }
}
