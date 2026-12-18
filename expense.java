# Student-expense
  package studentexpenses;

import java.util.Scanner;
import java.io.*;

enum Category {
    FOOD, TRAVEL, EDUCATION, ENTERTAINMENT
}

class InvalidAmountException extends Exception {
    InvalidAmountException(String message) {
        super(message);
    }
}

class BudgetExceededException extends Exception {
    BudgetExceededException(String message) {
        super(message);
    }
}

interface Reportable {
    void generateReport();
}

class Student {
    private String usn;
    private String name;

    Student(String usn, String name) {
        this.usn = usn;
        this.name = name;
    }

    void displayStudent() {
        System.out.println("Student Name: " + name);
        System.out.println("USN: " + usn);
    }
}

abstract class Expense {
    protected int id;
    protected double amount;
    protected String description;
    protected String date;

    Expense(int id, double amount, String description, String date) {
        this.id = id;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    Expense(int id, double amount, String description) {
        this(id, amount, description, "Not specified");
    }

    abstract Category getCategory();

    void display() {
        System.out.println("ID: " + id);
        System.out.println("Category: " + getCategory());
        System.out.println("Amount: Rs. " + amount);
        System.out.println("Description: " + description);
        System.out.println("Date: " + date);
    }
}

class FoodExpense extends Expense {

    FoodExpense(int id, double amount, String description, String date) {
        super(id, amount, description, date);
    }

    Category getCategory() {
        return Category.FOOD;
    }
}

class TravelExpense extends Expense {

    TravelExpense(int id, double amount, String description, String date) {
        super(id, amount, description, date);
    }

    Category getCategory() {
        return Category.TRAVEL;
    }
}

class EducationExpense extends Expense {

    EducationExpense(int id, double amount, String description, String date) {
        super(id, amount, description, date);
    }

    Category getCategory() {
        return Category.EDUCATION;
    }
}

class EntertainmentExpense extends Expense {

    EntertainmentExpense(int id, double amount, String description, String date) {
        super(id, amount, description, date);
    }

    Category getCategory() {
        return Category.ENTERTAINMENT;
    }
}

class Budget {

    private double monthlyLimit;

    Budget(double monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }

    void setMonthlyLimit(double monthlyLimit)
            throws InvalidAmountException {

        if (monthlyLimit <= 0) {
            throw new InvalidAmountException(
                "Budget must be greater than zero."
            );
        }

        this.monthlyLimit = monthlyLimit;
    }

    double getMonthlyLimit() {
        return monthlyLimit;
    }

    void check(double total) throws BudgetExceededException {

        if (total > monthlyLimit) {
            throw new BudgetExceededException(
                "Monthly budget exceeded! Expense not added."
            );
        }
    }
}

class ExpenseManager implements Reportable {

    private Expense[] expenses = new Expense[100];
    private int count = 0;
    private int nextId = 1;
    private Budget budget;

    ExpenseManager(Budget budget) {
        this.budget = budget;
    }

    // Add expense
    void addExpense(int category, double amount,
                    String description, String date)
            throws InvalidAmountException, BudgetExceededException {

        if (amount <= 0) {
            throw new InvalidAmountException(
                "Amount must be greater than zero."
            );
        }

        if (count >= expenses.length) {
            System.out.println("Expense list is full.");
            return;
        }

        Expense newExpense;

        switch (category) {

            case 1:
                newExpense = new FoodExpense(
                    nextId, amount, description, date);
                break;

            case 2:
                newExpense = new TravelExpense(
                    nextId, amount, description, date);
                break;

            case 3:
                newExpense = new EducationExpense(
                    nextId, amount, description, date);
                break;

            case 4:
                newExpense = new EntertainmentExpense(
                    nextId, amount, description, date);
                break;

            default:
                System.out.println("Invalid category.");
                return;
        }

        double newTotal = getMonthlyTotal();

        if (isCurrentMonth(date)) {
            newTotal = newTotal + amount;
        }

        budget.check(newTotal);

        expenses[count] = newExpense;
        count++;
        nextId++;

        saveToFile();

        System.out.println("Expense added successfully.");
    }

    // Method overloading
    void addExpense(int category, double amount,
                    String description)
            throws InvalidAmountException, BudgetExceededException {

        addExpense(category, amount, description, "Not specified");
    }

    // Method overloading
    double getTotal() {

        double total = 0;

        for (int i = 0; i < count; i++) {
            total = total + expenses[i].amount;
        }

        return total;
    }

    // Method overloading
    double getTotal(Category category) {

        double total = 0;

        for (int i = 0; i < count; i++) {

            if (expenses[i].getCategory() == category) {
                total = total + expenses[i].amount;
            }
        }

        return total;
    }

    // Check current month
    boolean isCurrentMonth(String date) {

        if (date.length() != 10 ||
            date.charAt(2) != '-' ||
            date.charAt(5) != '-') {
            return false;
        }

        try {

            int day = Integer.parseInt(date.substring(0, 2));
            int month = Integer.parseInt(date.substring(3, 5));
            int year = Integer.parseInt(date.substring(6, 10));

            if (day < 1 || day > 31 ||
                month < 1 || month > 12 ||
                year < 1) {
                return false;
            }

            java.util.Calendar today =
                java.util.Calendar.getInstance();

            int currentMonth =
                today.get(java.util.Calendar.MONTH) + 1;

            int currentYear =
                today.get(java.util.Calendar.YEAR);

            return month == currentMonth && year == currentYear;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Calculate monthly expenses
    double getMonthlyTotal() {

        double total = 0;

        for (int i = 0; i < count; i++) {

            if (isCurrentMonth(expenses[i].date)) {
                total = total + expenses[i].amount;
            }
        }

        return total;
    }

    // Display expenses
    void displayExpenses() {

        if (count == 0) {
            System.out.println("No expenses recorded.");
            return;
        }

        for (int i = 0; i < count; i++) {
            System.out.println("\n--------------------");
            expenses[i].display();
        }
    }

    // Interface method
    public void generateReport() {

        System.out.println("\n===== EXPENSE REPORT =====");

        System.out.println("Total expenses: Rs. " + getTotal());

        System.out.println(
            "Current month expenses: Rs. " + getMonthlyTotal()
        );

        System.out.println(
            "Monthly budget: Rs. " + budget.getMonthlyLimit()
        );

        System.out.println("Food: Rs. " + getTotal(Category.FOOD));
        System.out.println("Travel: Rs. " + getTotal(Category.TRAVEL));
        System.out.println("Education: Rs. " + getTotal(Category.EDUCATION));

        System.out.println(
            "Entertainment: Rs. " + getTotal(Category.ENTERTAINMENT)
        );
    }

    // Save expenses to file
    void saveToFile() {

        try {

            PrintWriter writer =
                new PrintWriter(new FileWriter("expenses.txt"));

            for (int i = 0; i < count; i++) {

                writer.println(
                    expenses[i].id + "|" +
                    expenses[i].amount + "|" +
                    expenses[i].description + "|" +
                    expenses[i].date + "|" +
                    expenses[i].getCategory()
                );
            }

            writer.close();

        } catch (IOException e) {
            System.out.println("Error saving expenses.");
        }
    }
}

public class StudentExpenseManager {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        System.out.print("Enter USN: ");
        String usn = sc.nextLine();

        Student student = new Student(usn, name);

        double limit = 0;

        while (limit <= 0) {

            try {

                System.out.print("Enter monthly budget: ");
                limit = Double.parseDouble(sc.nextLine());

                if (limit <= 0) {
                    System.out.println(
                        "Budget must be greater than zero."
                    );
                }

            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }

        Budget budget = new Budget(limit);

        ExpenseManager manager = new ExpenseManager(budget);

        // Old expenses are not loaded.

        int choice = 0;

        do {

            System.out.println("\n===== STUDENT EXPENSE MANAGER =====");
            System.out.println("1. Add Expense");
            System.out.println("2. View Expenses");
            System.out.println("3. Generate Report");
            System.out.println("4. Change Monthly Budget");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");

            try {

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:

                        System.out.println(
                            "1. Food  2. Travel  3. Education  4. Entertainment"
                        );

                        System.out.print("Enter category: ");
                        int category =
                            Integer.parseInt(sc.nextLine());

                        System.out.print("Enter amount: ");
                        double amount =
                            Double.parseDouble(sc.nextLine());

                        System.out.print("Enter description: ");
                        String description = sc.nextLine();

                        System.out.print("Enter date (DD-MM-YYYY): ");
                        String date = sc.nextLine();

                        manager.addExpense(
                            category, amount, description, date
                        );

                        break;

                    case 2:
                        manager.displayExpenses();
                        break;

                    case 3:
                        student.displayStudent();
                        manager.generateReport();
                        break;

                    case 4:

                        System.out.print("Enter new monthly budget: ");

                        double newLimit =
                            Double.parseDouble(sc.nextLine());

                        budget.setMonthlyLimit(newLimit);

                        System.out.println("Budget updated successfully.");

                        break;

                    case 5:

                        manager.saveToFile();

                        System.out.println("Data saved. Thank you!");

                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number.");

            } catch (InvalidAmountException e) {

                System.out.println(e.getMessage());

            } catch (BudgetExceededException e) {

                System.out.println(e.getMessage());
            }

        } while (choice != 5);

        sc.close();
    }
}
