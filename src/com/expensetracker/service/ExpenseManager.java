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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExpenseManager {

    private List<Expense>expenses;
    private ExpenseFileHandler expenseFileHandler;
    private String defaultFilePath;
    private int nextId;
    private String idCounterFilePath;

    public ExpenseManager( ExpenseFileHandler expenseFileHandler, String defaultFilePath) {
        this.expenseFileHandler = expenseFileHandler;
        this.defaultFilePath =defaultFilePath;
        this.expenses=expenseFileHandler.loadExpenses(defaultFilePath);
        this.idCounterFilePath = defaultFilePath + ".id";
        this.nextId = Math.max(
                calculateNextId(),
                loadNextId()
        );
    }

    private int calculateNextId(){
        return expenses.stream().mapToInt(Expense::getId).max().orElse(0)+1;
    }

    private int loadNextId() {

        Path path = Path.of(idCounterFilePath);

        if (!Files.exists(path)) {
            return 1;
        }

        try {
            String value = Files.readString(path).trim();

            int savedId = Integer.parseInt(value);

            return savedId > 0 ? savedId : 1;

        } catch (IOException | NumberFormatException exception) {

            System.out.println(
                    "Warning: Could not read ID counter. "
                            + "Using existing expense IDs."
            );

            return 1;
        }
    }

    private boolean saveNextId() {

        try {
            Files.writeString(
                    Path.of(idCounterFilePath),
                    String.valueOf(nextId)
            );

            return true;

        } catch (IOException exception) {

            System.out.println(
                    "Error saving ID counter: " + exception.getMessage()
            );

            return false;
        }
    }


    public Expense addExpense(LocalDate date,
                              Category category,
                              double amount,
                              String description) {

        if (date == null) {
            throw new InvalidExpenseException("Date cannot be empty.");
        }

        if (category == null) {
            throw new InvalidExpenseException("Category cannot be empty.");
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidExpenseException(
                    "Amount must be greater than 0."
            );
        }

        if (description == null || description.trim().isEmpty()) {
            throw new InvalidExpenseException(
                    "Description cannot be empty."
            );
        }

        int assignedId = nextId;
        nextId++;

        if (!saveNextId()) {
            nextId--;
            throw new InvalidExpenseException(
                    "Could not reserve a unique expense ID."
            );
        }

        Expense newExpense = new Expense(
                assignedId,
                date,
                category,
                amount,
                description
        );

        expenses.add(newExpense);

        if (!save()) {

            expenses.remove(newExpense);

            // Do not reuse the reserved ID.
            throw new InvalidExpenseException(
                    "Expense could not be saved. ID has been reserved."
            );
        }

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


    public boolean deleteExpense(int id) {
        Expense expenseToDelete = expenses.stream()
                .filter(expense -> expense.getId() == id)
                .findFirst()
                .orElse(null);

        if (expenseToDelete == null) {
            return false;
        }

        expenses.remove(expenseToDelete);

        if (!save()) {
            expenses.add(expenseToDelete);

            throw new InvalidExpenseException(
                    "Could not delete expense because saving failed."
            );
        }

        return true;
    }



    public boolean updateExpense(int id, LocalDate newDate, Category newCategory,double newAmount, String newDescription) {

        if (newDate == null) {
            throw new InvalidExpenseException("Date cannot be empty.");
        }

        if (newCategory == null) {
            throw new InvalidExpenseException("Category cannot be empty.");
        }

        if (!Double.isFinite(newAmount) || newAmount <= 0) {
            throw new InvalidExpenseException("Amount must be greater than 0.");
        }

        if (newDescription == null || newDescription.trim().isEmpty()) {
            throw new InvalidExpenseException("Description cannot be empty.");
        }

        for (Expense expense : expenses) {

            if (expense.getId() == id) {

                // Store original values before updating
                LocalDate oldDate = expense.getDate();
                Category oldCategory = expense.getCategory();
                double oldAmount = expense.getAmount();
                String oldDescription = expense.getDescription();

                // Apply new values
                expense.setDate(newDate);
                expense.setCategory(newCategory);
                expense.setAmount(newAmount);
                expense.setDescription(newDescription);

                // Save updated data
                if (!save()) {

                    // Restore original values if saving fails
                    expense.setDate(oldDate);
                    expense.setCategory(oldCategory);
                    expense.setAmount(oldAmount);
                    expense.setDescription(oldDescription);

                    throw new InvalidExpenseException(
                            "Could not update expense because saving failed."
                    );
                }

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

    public boolean save() {
        return expenseFileHandler.saveExpenses(expenses, defaultFilePath);
    }

}
