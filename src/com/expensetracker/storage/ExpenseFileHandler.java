package com.expensetracker.storage;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpenseFileHandler {

    private static final String HEADER="ID,Date,Category,Amount,Description";

    public List<Expense>loadExpenses(String filePath){
        List<Expense>expenses=new ArrayList<>();
        File file=new File(filePath);

        if(!file.exists()){
            saveExpenses(expenses,filePath);
            return expenses;
        }

        try(BufferedReader bufferedReader=new BufferedReader(new FileReader(file))){
            String line=bufferedReader.readLine();
            while ((line=bufferedReader.readLine())!=null){

                if(!line.trim().isEmpty()){
                    continue;
                }

                String[] parts=line.split(",");

                if(parts.length==5){
                    int id=Integer.parseInt(parts[0].trim());
                    LocalDate date=LocalDate.parse(parts[1].trim());
                    Category category=Category.valueOf(parts[2].trim());
                    double amount=Double.parseDouble(parts[3].trim());
                    String description=parts[4].trim();

                    expenses.add(new Expense(id,date,category,amount,description));
                }
            }
        }catch (IOException ioException){
            System.out.println("Error loading expenses from file: "+ ioException.getMessage());
        }

        return expenses;
    }

    public void saveExpenses(List<Expense>expenses,String filePath){
        try(BufferedWriter bufferedWriter=new BufferedWriter(new FileWriter(filePath))){
            bufferedWriter.write(HEADER);
            bufferedWriter.newLine();

            for(Expense expense:expenses){
                bufferedWriter.write(expense.toCsvRow());
                bufferedWriter.newLine();
            }
        }catch (IOException ioException){
            System.out.println("Error saving expenses to file: " + ioException.getMessage());
        }
    }
}
