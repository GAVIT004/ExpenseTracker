package com.expensetracker.storage;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpenseFileHandler {

    private static final String HEADER="ID,Date,Category,Amount,Description";


    public List<Expense> loadExpenses(String filePath) {
        List<Expense> expenses = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            saveExpenses(expenses, filePath);
            return expenses;
        }

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
            String line = bufferedReader.readLine();
            int rowNumber = 1;

            while ((line = bufferedReader.readLine()) != null) {
                rowNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    List<String> parts = parseCsvLine(line);

                    if (parts.size()!= 5) {
                        throw new IllegalArgumentException("Invalid number of columns");
                    }


                    int id = Integer.parseInt(parts.get(0).trim());
                    LocalDate date = LocalDate.parse(parts.get(1).trim());
                    Category category = Category.valueOf(parts.get(2).trim());
                    double amount = Double.parseDouble(parts.get(3).trim());
                    String description = parts.get(4).trim();

                    if (id <= 0) {
                        throw new IllegalArgumentException("ID must be positive");
                    }

                    if (!Double.isFinite(amount) || amount <= 0) {
                        throw new IllegalArgumentException("Amount must be positive and finite");
                    }

                    if (description.isEmpty()) {
                        throw new IllegalArgumentException("Description cannot be empty");
                    }

                    expenses.add(new Expense(id, date, category, amount, description));

                } catch (RuntimeException exception) {
                    System.out.println(
                            "Skipping invalid CSV row " + rowNumber
                                    + ": " + exception.getMessage()
                    );
                }
            }
        } catch (IOException exception) {
            System.out.println("Error loading expenses from file: " + exception.getMessage());
        }

        return expenses;
    }


    private List<String> parseCsvLine(String line) {

        List<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char currentChar = line.charAt(i);

            if (currentChar == '"') {

                if (insideQuotes &&
                        i + 1 < line.length() &&
                        line.charAt(i + 1) == '"') {

                    currentValue.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (currentChar == ',' && !insideQuotes) {

                values.add(currentValue.toString());
                currentValue.setLength(0);

            } else {
                currentValue.append(currentChar);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("Unclosed CSV quotation mark");
        }

        values.add(currentValue.toString());

        return values;
    }




    public boolean saveExpenses(List<Expense> expenses, String filePath) {
        File file = new File(filePath);

        try {
            File parent = file.getParentFile();

            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                System.out.println("Error: Could not create storage directory.");
                return false;
            }

            try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(file))) {
                bufferedWriter.write(HEADER);
                bufferedWriter.newLine();

                for (Expense expense : expenses) {
                    bufferedWriter.write(expense.toCsvRow());
                    bufferedWriter.newLine();
                }
            }

            return true;

        } catch (IOException exception) {
            System.out.println("Error saving expenses: " + exception.getMessage());
            return false;
        }
    }

}

