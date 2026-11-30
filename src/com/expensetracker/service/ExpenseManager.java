package com.expensetracker.service;

import com.expensetracker.exception.InvalidExpenseException;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.storage.ExpenseFileHandler;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ExpenseManager {

    private List<Expense>expenses;
    private ExpenseFileHandler expenseFileHandler;
    private String defaultFilePath;
    private int nextId;

    public ExpenseManager( ExpenseFileHandler expenseFileHandler, String defaultFilePath) {
        this.expenseFileHandler = expenseFileHandler;
        this.defaultFilePath =defaultFilePath;
        this.expenses=expenseFileHandler.loadExpenses(defaultFilePath);
        this.nextId =calculateNextId();
    }

    private int calculateNextId(){
        return expenses.stream().mapToInt(Expense::getId).max().orElse(0)+1;
    }

    public Expense addExpense(LocalDate date, Category category,double amount,String description){

        if(amount<=0){
            throw new InvalidExpenseException("Amount must be greater than 0");
        }

        if(description==null||description.trim().isEmpty()){
            throw new InvalidExpenseException("Description cannot be empty");
        }

        Expense newExpense=new Expense(nextId++,date,category,amount,description);
        expenses.add(newExpense);
        return newExpense;
    }

    public List<Expense>getAllExpensesSorted(){
        return expenses.stream()
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<Expense>filterByCategory(Category category){
        return expenses.stream()
                .filter(expense -> expense.getCategory()==category)
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<Expense>filterByMonthAndYear(int year,int month){
        return expenses.stream()
                .filter(expense -> expense.getDate().getYear()==year&&expense.getDate().getMonthValue()==month)
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .collect(Collectors.toList());
    }

    public boolean deleteExpense(int id){
        boolean removed=expenses.removeIf(expense -> expense.getId()==id);

        if (removed){
            save();
        }

        return removed;
    }

    public boolean updateExpense(int id,LocalDate newDate,Category newCategory,double newAmount,String newDescription){

        if (newAmount<=0){
            throw new InvalidExpenseException("Amount must be grater than 0.");
        }

        if(newDescription==null||newDescription.trim().isEmpty()){
            throw new InvalidExpenseException("Description cannot be empty.");
        }

        for (Expense expense:expenses){

            if (expense.getId()==id){
                expense.setDate(newDate);
                expense.setCategory(newCategory);
                expense.setAmount(newAmount);
                expense.setDescription(newDescription);
                save();
                return true;
            }
        }

        return false;
    }

    public double calculateTotal(List<Expense>list){
        return list.stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public Map<Category,Double>getCategoryTotals(){
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    public Optional<Expense>getHighestExpense(){
        return expenses.stream()
                .max(Comparator.comparing(Expense::getAmount));
    }

    public Optional<Map.Entry<Category, Double>>getHighestSpendingCategory(){
        return getCategoryTotals().entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

    public void exportToCsv(List<Expense> listToExport,String customFilePath){
        expenseFileHandler.saveExpenses(listToExport,customFilePath);
    }
    public void save(){
        expenseFileHandler.saveExpenses(expenses,defaultFilePath);
    }
}
