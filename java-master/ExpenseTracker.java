public class ExpenseTracker {
    public static void main(String[] args) {
        String userName = "Kabita";
        String[] expenseNames = {"Food", "Transport", "Shopping", "Phone Bill", "Coffee"};
        double[] expenseAmounts = {45.50, 22.75, 120.00, 55.25, 18.00};
        double budget = 300.00;

        double totalExpense = calculateTotalExpense(expenseAmounts);
        double remainingBudget = budget - totalExpense;
        double highestExpense = findHighestExpense(expenseAmounts);

        System.out.println("Expense Tracker");
        System.out.println("----------------------------");
        System.out.println("User Name: " + userName);
        System.out.println("Budget: $" + budget);
        System.out.println();

        for (int i = 0; i < expenseNames.length; i++) {
            System.out.println(expenseNames[i] + ": $" + expenseAmounts[i]);
        }

        System.out.println();
        System.out.println("Total Expense: $" + totalExpense);
        System.out.println("Remaining Budget: $" + remainingBudget);
        System.out.println("Highest Expense: $" + highestExpense);

        if (remainingBudget >= 0) {
            System.out.println("Status: You are inside your budget");
        } else {
            System.out.println("Status: You are over your budget");
        }
    }

    public static double calculateTotalExpense(double[] expenseAmounts) {
        double total = 0;

        for (double amount : expenseAmounts) {
            total += amount;
        }

        return total;
    }

    public static double findHighestExpense(double[] expenseAmounts) {
        double highest = expenseAmounts[0];

        for (double amount : expenseAmounts) {
            if (amount > highest) {
                highest = amount;
            }
        }

        return highest;
    }
}
