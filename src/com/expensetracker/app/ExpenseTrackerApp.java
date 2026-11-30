package com.expensetracker.app;

import com.expensetracker.exception.InvalidExpenseException;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.service.ExpenseManager;
import com.expensetracker.storage.ExpenseFileHandler;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class ExpenseTrackerApp {

    private static final String DEFAULT_FILE="expenses.csv";
    private static final Scanner scanner=new Scanner(System.in);
    private static  ExpenseManager manager;

    public static void main(String[] args) {
        ExpenseFileHandler expenseFileHandler=new ExpenseFileHandler();
        manager=new ExpenseManager(expenseFileHandler,DEFAULT_FILE);

        System.out.println("=========================================");
        System.out.println("   WELCOME TO PERSONAL EXPENSE TRACKER   ");
        System.out.println("=========================================");

        boolean running=true;

        while (running){
            printMenu();
            String choice=scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleAddExpenses();
                    break;
                case "2":
                    handleViewAll();
                    break;
                case "3":
                    handleFilterByCategory();
                    break;
                case "4":
                    handleFilterByMonthAndYear();
                    break;
                case "5":
                    handleEditExpense();
                    break;
                case "6":
                    handleDeleteExpense();
                    break;
                case "7":
                    handleAnalyticsReport();
                    break;
                case "8":
                    manager.save();
                    System.out.println("All changes saved to " + DEFAULT_FILE + ". Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please enter a number from 1 to 8.");
            }
        }
    }

    private static void printMenu(){
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Add New Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. Filter by Category");
        System.out.println("4. Filter by Month & Year (with CSV Export)");
        System.out.println("5. Edit an Expense");
        System.out.println("6. Delete an Expense");
        System.out.println("7. Analytics & Summary Report");
        System.out.println("8. Exit");
        System.out.print("Choose an option (1-8): ");
    }

    private static void handleAddExpenses(){
        System.out.println("\n--- ADD NEW EXPENSE ---");

        try{
            double amount=promptAmount();
            Category category=prpmptCategory();
            String description=promptDescription();
            LocalDate date=promptDate();

            Expense added=manager.addExpense(date,category,amount,description);
            System.out.println("Success! Added expense with ID: " + added.getId());
        }catch (InvalidExpenseException invalidExpenseException){
            System.out.println("Invalid Expense! "+invalidExpenseException.getMessage());
        }
    }

    static private void handleViewAll(){
        System.out.println("\n--- ALL EXPENSES (Newest First) ---");
        List<Expense>all=manager.getAllExpensesSorted();
        printExpenseTable(all);
        System.out.printf("Grand Total: %.2f%n",manager.calculateTotal(all));
    }

    private static void handleFilterByCategory(){
        System.out.println("\n--- FILTER BY CATEGORY ---");
        Category category=prpmptCategory();
        List<Expense> filtered=manager.filterByCategory(category);
        printExpenseTable(filtered);
        System.out.printf("Subtotal for %s: %.2f%n", category, manager.calculateTotal(filtered));
    }

    private static void handleFilterByMonthAndYear(){
        System.out.println("\n--- FILTER BY MONTH & YEAR ---");
        int year = promptInt("Enter Year (e.g., 2026): ", 1900, 2100);
        int month = promptInt("Enter Month (1-12): ", 1, 12);

        List<Expense>filtered=manager.filterByMonthAndYear(year,month);
        printExpenseTable(filtered);
        System.out.printf("Total for %d-%02d: %.2f%n",year,month,manager.calculateTotal(filtered));

        if(!filtered.isEmpty()){
            System.out.println("Do you want to export this report to CSV? (y/n): ");
            String exportChoice=scanner.nextLine().trim().toLowerCase();

            if (exportChoice.equals("y")){
                String fileName=String.format("report_%d_%02d.csv",year,month);
                manager.exportToCsv(filtered,fileName);
                System.out.println("Export successfully to "+fileName);
            }
        }
    }

    private static void handleEditExpense(){
        System.out.println("\n--- EDIT EXPENSE ---");
        int id=promptInt("Enter Expense Id to edit: ",1,Integer.MAX_VALUE);

        try {

            double newAmount=promptAmount();
            Category newCategory=prpmptCategory();
            String newDescription=promptDescription();
            LocalDate newDate=promptDate();

            boolean updated= manager.updateExpense(id,newDate,newCategory,newAmount,newDescription);

            if (updated){
                System.out.println("Expense ID "+id+" updated successfully!");
            }else {
                System.out.println("Invalid Expense ID "+id+" not found!");
            }
        }catch (InvalidExpenseException invalidExpenseException){
            System.out.println("Invalid Expense!"+invalidExpenseException.getMessage());
        }
    }

    private static void handleDeleteExpense(){
        System.out.println("\n--- DELETE EXPENSE ---");
        int id=promptInt("Enter Expense Id to Delete: ",1,Integer.MAX_VALUE);

        if(manager.deleteExpense(id)){
            System.out.println("Expense ID "+id+" Deleted Successfully!");
        }else {
            System.out.println("Invalid Expense ID "+id+" Not Found!");
        }
    }

    private static void handleAnalyticsReport(){
        System.out.println("\n=========================================");
        System.out.println("       ANALYTICS & SUMMARY REPORT        ");
        System.out.println("=========================================");

        List<Expense>all=manager.getAllExpensesSorted();

        if(all.isEmpty()){
            System.out.println("No Expenses Found!");
            return;
        }

        double grandTotal= manager.calculateTotal(all);
        System.out.printf("Overall Total Expenditure: %.2f%n%n",grandTotal);

        System.out.println("--- Spending by Category ---");
        System.out.printf("%-15s | %-12s | %-10s%n", "Category", "Total", "Share (%)");
        System.out.println("-------------------------------------------");

        Map<Category,Double>CategoryTable=manager.getCategoryTotals();

        for (Map.Entry<Category,Double> entry:CategoryTable.entrySet()){
            double catTotal=entry.getValue();
            double percentage=(catTotal/grandTotal)*100.0;
            System.out.printf("%-15s | %-12.2f | %6.2f%%%n",entry.getKey(),catTotal,percentage);
        }

        Optional<Expense> highestExpense = manager.getHighestExpense();

        highestExpense.ifPresent(expense ->
                System.out.printf(
                        "Highest Expense: %.2f | Date: %s | Category: %s | Description: %s%n",
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getCategory(),
                        expense.getDescription()
                ));

        Optional<Map.Entry<Category, Double>> highestCategory = manager.getHighestSpendingCategory();
        highestCategory.ifPresent(entry ->
                System.out.printf("Highest-Spending Category: %s (%.2f)%n",
                        entry.getKey(), entry.getValue()));

    }

    private static int promptInt(String message, int min, int max){

        while (true){
            System.out.println(message);
            String input=scanner.nextLine().trim();

            try {
                int value=Integer.parseInt(input);
                if(value>=min && value<=max){
                    return value;
                }

                System.out.println("Please enter a number between " + min + " and " + max + ".");
            }catch (NumberFormatException numberFormatException){
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static void printExpenseTable(List<Expense>list){

        if (list.isEmpty()){
            System.out.println("No Expenses Found!");
            return;
        }

        System.out.println("+-----+------------+---------------+------------+------------------------------+");
        System.out.printf("| %-3s | %-10s | %-13s | %-10s | %-28s |%n",
                "ID", "Date", "Category", "Amount", "Description");
        System.out.println("+-----+------------+---------------+------------+------------------------------+");

        for (Expense expense:list){
            String desc= expense.getDescription();

            if (desc.length() > 28) {
                desc = desc.substring(0, 25) + "...";
            }

            System.out.printf("| %-3d | %-10s | %-13s | %10.2f | %-28s |%n",
                    expense.getId(),
                    expense.getDate(),
                    expense.getCategory(),
                    expense.getAmount(),
                    desc);

            System.out.println("+-----+------------+---------------+------------+------------------------------+");
        }

    }

    private static double promptAmount(){

        while (true){
            System.out.println("Enter Amount: ");
            String input=scanner.nextLine().trim();

            try {
                double amount=Double.parseDouble(input);

                if (Double.isFinite(amount) && amount > 0) {
                    return amount;
                }

                System.out.println("Amount must be a finite number greater than zero.");

                System.out.println("Amount must be greater than zero!");
            }catch (NumberFormatException numberFormatException){
                System.out.println("Invalid Amount! Please enter a valid decimal (e.g.,250.00");
            }
        }
    }

    private static Category prpmptCategory(){
        Category[] categories=Category.values();

        while (true){
            System.out.println("Select Category: ");

            for (int i=0;i< categories.length;i++){
                System.out.println((i+1)+". "+categories[i]);
            }

            System.out.println("Enter choice (1-"+categories.length+"):");
            String input=scanner.nextLine().trim();

            try{
                int choice=Integer.parseInt(input);

                if(choice>=1&&choice<=categories.length){
                    return categories[choice-1];
                }

                System.out.println("Please choose a number between 1 and " + categories.length + ".");
            }catch (NumberFormatException numberFormatException){
                System.out.println("Invalid input. Enter a number.");
            }
        }
    }


    private static String promptDescription() {

        while (true) {
            System.out.print("Enter Description: ");
            String desc = scanner.nextLine().trim();

            if (desc.isEmpty()) {
                System.out.println("Description cannot be blank.");
                continue;
            }

            if (desc.length() > 100) {
                System.out.println(
                        "Description cannot exceed 100 characters."
                );
                continue;
            }

            if (desc.chars().anyMatch(Character::isISOControl)) {
                System.out.println(
                        "Description cannot contain control characters."
                );
                continue;
            }

            return desc;
        }
    }


    private static LocalDate promptDate(){

        while (true){
            System.out.print("Enter Date (YYYY-MM-DD) or press Enter for today: ");
            String input=scanner.nextLine().trim();

            if(input.isEmpty()){
               return LocalDate.now();
            }

            try {
                return LocalDate.parse(input, DateTimeFormatter.ISO_LOCAL_DATE);
            }catch (DateTimeParseException dateTimeParseException){
                System.out.println("Invalid date format. Please use YYYY-MM-DD (e.g., 2026-11-28).");
            }
        }
    }
}

