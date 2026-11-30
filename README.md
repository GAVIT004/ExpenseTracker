Console-Based Expense Tracker (Core Java)
A single-user, command-line personal finance application built with Core Java (Java 8+) that manages daily expenses in memory and persists all records to a local CSV file (expenses.csv).

Features
Automatic CSV Persistence: Automatically creates expenses.csv on first launch, loads existing records on startup, and auto-saves changes after every add, edit, or delete operation.

Full CRUD Support: Add, view, edit, and delete daily expenses with sequential, auto-incremented unique IDs.

Input Validation & Custom Exceptions: Rejects invalid amounts, blank descriptions, and malformed dates using InvalidExpenseException and safe CLI parsing. Commas in descriptions are automatically escaped to protect CSV formatting.

Formatted ASCII Tables & Filtering:

View all expenses sorted by date (newest first).

Filter expenses by Category with category subtotals.

Filter expenses by Month & Year with monthly totals.

CSV Report Export: Export filtered monthly views to custom CSV files (e.g., report_2026_11.csv).

Analytics & Summary Report (Java 8 Streams):

Calculates overall total expenditure.

Groups expenses by category using Collectors.groupingBy to display category totals and percentage shares.

Identifies the highest single expense and the highest-spending category.

Tech Stack
Language: Core Java (Java 8+)

Standard I/O: java.io (BufferedReader, BufferedWriter, FileReader, FileWriter)

Date & Time API: java.time (LocalDate, DateTimeFormatter)

Collections & Streams: java.util (List, Map, Optional, Scanner, Streams API)

Project Architecture
The codebase is organized into distinct packages to separate domain models, business logic, file storage, exception handling, and console UI:

src/
└── com/
    └── expensetracker/
        ├── model/
        │   ├── Category.java               # Enum of supported expense categories
        │   └── Expense.java                # Expense data model & CSV row formatter
        ├── exception/
        │   └── InvalidExpenseException.java # Custom unchecked domain exception
        ├── storage/
        │   └── ExpenseFileHandler.java     # CSV read/write and export operations
        ├── service/
        │   └── ExpenseManager.java         # Business logic, filtering & Streams analytics
        └── app/
            └── ExpenseTrackerApp.java      # Entry point and interactive CLI menu

Getting Started
Prerequisites
Java Development Kit (JDK 8 or higher) installed.

Any Java IDE (IntelliJ IDEA, Eclipse, VS Code) or terminal with javac and java.

Clone & Run
Clone the repository:

git clone https://github.com/GAVIT004/ExpenseTracker.git
cd ExpenseTracker

Run in IntelliJ IDEA (Recommended):

Open the ExpenseTracker folder in IntelliJ IDEA.

Navigate to src/com/expensetracker/app/ExpenseTrackerApp.java.

Click the Run button next to the main method.

Or compile and run via Terminal:

javac -d out src/com/expensetracker/*/*.java
java -cp out com.expensetracker.app.ExpenseTrackerApp

Sample CLI Output
=========================================
   WELCOME TO PERSONAL EXPENSE TRACKER   
=========================================

--- MAIN MENU ---
1. Add New Expense
2. View All Expenses
3. Filter by Category
4. Filter by Month & Year (with CSV Export)
5. Edit an Expense
6. Delete an Expense
7. Analytics & Summary Report
8. Exit
Choose an option (1-8): 2

--- ALL EXPENSES (Newest First) ---
+-----+------------+---------------+------------+------------------------------+
| ID  | Date       | Category      | Amount     | Description                  |
+-----+------------+---------------+------------+------------------------------+
| 1   | 2026-11-30 | FOOD          |     250.50 | Lunch; coffee                |
| 2   | 2026-11-30 | TRANSPORT     |    1200.00 | Fuel                         |
+-----+------------+---------------+------------+------------------------------+
Grand Total: 1450.50

Author
GitHub: @GAVIT004

