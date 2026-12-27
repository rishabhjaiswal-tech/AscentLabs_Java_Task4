import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class MessBillSplitter {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Mess Bill Splitter ===");
        List<String> members = readInitialMembers();
        ArrayList<Expense> expenses = new ArrayList<>();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addExpense(members, expenses);
                    break;
                case "2":
                    viewExpenses(expenses);
                    break;
                case "3":
                    showBalances(members, calculateBalances(members, expenses));
                    break;
                case "4":
                    showSettlements(calculateBalances(members, expenses));
                    break;
                case "5":
                    addMember(members);
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please choose 0 to 5.");
            }
        }

        scanner.close();
    }

    private static List<String> readInitialMembers() {
        while (true) {
            System.out.print("Enter roommate names (comma-separated, at least 2): ");
            String line = scanner.nextLine();
            List<String> members = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();

            for (String part : line.split(",")) {
                String name = part.trim();
                if (!name.isEmpty() && seen.add(name.toLowerCase())) {
                    members.add(name);
                }
            }

            if (members.size() >= 2) {
                System.out.println("Roommates added: " + String.join(", ", members));
                return members;
            }
            System.out.println("Please enter at least 2 unique names.");
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1. Add an expense");
        System.out.println("2. View all expenses");
        System.out.println("3. Show net balances");
        System.out.println("4. Show who owes whom");
        System.out.println("5. Add a roommate");
        System.out.println("0. Quit");
        System.out.print("Choose an option: ");
    }

    private static void addExpense(List<String> members, ArrayList<Expense> expenses) {
        System.out.println("\nWho paid?");
        printNumberedMembers(members);
        int payerIdx = readIntInRange("Select payer (1-" + members.size() + "): ", 1, members.size()) - 1;
        String payer = members.get(payerIdx);

        double amount = readPositiveDouble("Amount (Rs.): ");
        String description = readNonEmpty("What was it for? ");
        List<String> participants = selectParticipants(members);

        Expense expense = new Expense(payer, amount, description, participants);
        expenses.add(expense);
        System.out.println("Logged: " + expense);
    }

    private static List<String> selectParticipants(List<String> members) {
        System.out.print("Split among all roommates? (y/n): ");
        String answer = scanner.nextLine().trim();
        if (answer.isEmpty() || answer.equalsIgnoreCase("y")) {
            return new ArrayList<>(members);
        }

        printNumberedMembers(members);
        while (true) {
            System.out.print("Enter participant numbers (comma-separated, e.g. 1,3): ");
            String line = scanner.nextLine().trim();
            Set<Integer> indices = new LinkedHashSet<>();
            boolean valid = !line.isEmpty();

            for (String token : line.split(",")) {
                try {
                    int idx = Integer.parseInt(token.trim());
                    if (idx < 1 || idx > members.size()) {
                        valid = false;
                        break;
                    }
                    indices.add(idx - 1);
                } catch (NumberFormatException e) {
                    valid = false;
                    break;
                }
            }

            if (valid && !indices.isEmpty()) {
                List<String> selected = new ArrayList<>();
                for (int idx : indices) {
                    selected.add(members.get(idx));
                }
                return selected;
            }
            System.out.println("Invalid selection. Use numbers between 1 and " + members.size() + ".");
        }
    }

    private static void viewExpenses(ArrayList<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("\nNo expenses logged yet.");
            return;
        }
        System.out.println("\n--- Expenses (" + expenses.size() + ") ---");
        long totalPaise = 0;
        for (int i = 0; i < expenses.size(); i++) {
            Expense exp = expenses.get(i);
            System.out.printf("%d. %s%n", i + 1, exp);
            totalPaise += exp.getAmountPaise();
        }
        System.out.printf("Total spent: Rs. %.2f%n", totalPaise / 100.0);
    }

    // Stores balances in exact integer paise so uneven splits (e.g. 100 / 3) always sum to zero.
    public static HashMap<String, Long> calculateBalances(List<String> members, List<Expense> expenses) {
        HashMap<String, Long> balances = new HashMap<>();
        for (String member : members) {
            balances.put(member, 0L);
        }

        for (Expense expense : expenses) {
            long totalPaise = expense.getAmountPaise();
            List<String> participants = expense.getParticipants();
            int count = participants.size();

            long baseShare = totalPaise / count;
            long remainder = totalPaise % count;

            balances.put(expense.getPayer(), balances.getOrDefault(expense.getPayer(), 0L) + totalPaise);

            for (int i = 0; i < count; i++) {
                long share = baseShare + (i < remainder ? 1 : 0);
                String person = participants.get(i);
                balances.put(person, balances.getOrDefault(person, 0L) - share);
            }
        }

        return balances;
    }

    private static void showBalances(List<String> members, HashMap<String, Long> balances) {
        System.out.println("\n--- Net Balances ---");
        long sumCheck = 0;

        for (String member : members) {
            long bal = balances.getOrDefault(member, 0L);
            sumCheck += bal;
            String label = bal > 0 ? "is owed" : (bal < 0 ? "owes" : "settled");
            System.out.printf("- %-15s : %s Rs. %.2f%n", member, label, Math.abs(bal) / 100.0);
        }

        System.out.printf("Balance sum check: Rs. %.2f%n", sumCheck / 100.0);
    }

    private static void showSettlements(HashMap<String, Long> balances) {
        List<Map.Entry<String, Long>> debtors = new ArrayList<>();
        List<Map.Entry<String, Long>> creditors = new ArrayList<>();

        for (Map.Entry<String, Long> entry : balances.entrySet()) {
            if (entry.getValue() < 0) {
                debtors.add(Map.entry(entry.getKey(), -entry.getValue()));
            } else if (entry.getValue() > 0) {
                creditors.add(Map.entry(entry.getKey(), entry.getValue()));
            }
        }

        debtors.sort(Comparator.comparingLong((Map.Entry<String, Long> e) -> e.getValue()).reversed());
        creditors.sort(Comparator.comparingLong((Map.Entry<String, Long> e) -> e.getValue()).reversed());

        System.out.println("\n--- Who Owes Whom (Settlement Plan) ---");
        if (debtors.isEmpty() && creditors.isEmpty()) {
            System.out.println("Everyone is all settled up!");
            return;
        }

        int d = 0;
        int c = 0;
        long debtorLeft = debtors.get(0).getValue();
        long creditorLeft = creditors.get(0).getValue();

        while (d < debtors.size() && c < creditors.size()) {
            long payment = Math.min(debtorLeft, creditorLeft);
            System.out.printf("- %s pays %s Rs. %.2f%n",
                    debtors.get(d).getKey(), creditors.get(c).getKey(), payment / 100.0);

            debtorLeft -= payment;
            creditorLeft -= payment;

            if (debtorLeft == 0) {
                d++;
                if (d < debtors.size()) {
                    debtorLeft = debtors.get(d).getValue();
                }
            }
            if (creditorLeft == 0) {
                c++;
                if (c < creditors.size()) {
                    creditorLeft = creditors.get(c).getValue();
                }
            }
        }
    }

    private static void addMember(List<String> members) {
        String name = readNonEmpty("New roommate name: ");
        for (String existing : members) {
            if (existing.equalsIgnoreCase(name)) {
                System.out.println(existing + " is already in the group.");
                return;
            }
        }
        members.add(name);
        System.out.println("Added roommate: " + name);
    }

    private static void printNumberedMembers(List<String> members) {
        for (int i = 0; i < members.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, members.get(i));
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Value cannot be empty.");
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // fall through
            }
            System.out.println("Enter a whole number between " + min + " and " + max + ".");
        }
    }

    private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (Math.round(value * 100.0) > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // fall through
            }
            System.out.println("Enter a valid positive amount.");
        }
    }
}
