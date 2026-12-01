
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Collections;
import java.util.Scanner;

// ================= MEMBER CLASS =================
class Member {
    private final String id;
    private final String name;

    public Member(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID is required");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Member name is required");
        }

        this.id = id.trim();
        this.name = name.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}

// ================= EXPENSE CLASS =================
class Expense {
    private final String id;
    private final String payerId;
    private final String category;
    private final String description;
    private final double amount;

    private final HashMap<String, Double> shares;

    public Expense(String id, String payerId,
                   String category, String description,
                   double amount,
                   HashMap<String, Double> shares) {

        this.id = id;
        this.payerId = payerId;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.shares = new HashMap<>(shares);
    }

    public String getId() {
        return id;
    }

    public String getPayerId() {
        return payerId;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public HashMap<String, Double> getShares() {
        return new HashMap<>(shares);
    }
}

// ================= SETTLEMENT CLASS =================
class Settlement {
    private final String fromId;
    private final String toId;
    private final double amount;

    private boolean completed;

    public Settlement(String fromId, String toId, double amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException(
                    "Sender and receiver cannot be same");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Settlement amount must be positive");
        }

        this.fromId = fromId;
        this.toId = toId;
        this.amount = amount;
        this.completed = false;
    }

    public String getFromId() {
        return fromId;
    }

    public String getToId() {
        return toId;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}

// ================= MAIN APPLICATION =================
public class ExpenseSplitCalculator {

    private String groupName = "My Expense Group";

    private final ArrayList<Member> members =
            new ArrayList<>();

    private final ArrayList<Expense> expenses =
            new ArrayList<>();

    private final ArrayList<Settlement> settlements =
            new ArrayList<>();

    private final HashMap<String, Double> balances =
            new HashMap<>();

    private final Scanner sc = new Scanner(System.in);

    private int expenseCounter = 1;

    // ================= MEMBER METHODS =================

    private boolean memberExists(String id) {
        return balances.containsKey(id);
    }

    private Member findMember(String id) {
        for (Member m : members) {
            if (m.getId().equalsIgnoreCase(id)) {
                return m;
            }
        }

        return null;
    }

    private String getMemberName(String id) {
        Member m = findMember(id);

        if (m == null) {
            return id;
        }

        return m.getName();
    }

    private void createGroup() {
        System.out.print("Enter group name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Group name cannot be empty");
        }

        groupName = name;

        System.out.println("Group created successfully!");
    }

    private void addMember() {
        System.out.print("Enter member ID: ");
        String id = sc.nextLine().trim();

        System.out.print("Enter member name: ");
        String name = sc.nextLine().trim();

        if (memberExists(id)) {
            throw new IllegalArgumentException(
                    "Member ID already exists");
        }

        Member member = new Member(id, name);

        members.add(member);

        balances.put(id, 0.0);

        System.out.println("Member added successfully!");
    }

    private void listMembers() {
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }

        System.out.println("\n------ GROUP MEMBERS ------");

        for (Member m : members) {
            System.out.println(
                    m.getId() + " - " + m.getName());
        }
    }

    // ================= INPUT METHODS =================

    private double readAmount() {
        System.out.print("Enter expense amount: ");

        double amount = Double.parseDouble(sc.nextLine());

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be positive and valid");
        }

        return amount;
    }

    private String readPayer() {
        System.out.print("Enter payer member ID: ");

        String payer = sc.nextLine().trim();

        if (!memberExists(payer)) {
            throw new IllegalArgumentException(
                    "Payer is not registered");
        }

        return payer;
    }

    private String readCategory() {
        System.out.print("Enter category: ");

        String category = sc.nextLine().trim();

        if (category.isEmpty()) {
            throw new IllegalArgumentException(
                    "Category cannot be empty");
        }

        return category;
    }

    private String readDescription() {
        System.out.print("Enter expense description: ");

        return sc.nextLine().trim();
    }

    private ArrayList<String> readParticipants() {
        listMembers();

        System.out.print(
                "Enter participant IDs separated by commas: ");

        String input = sc.nextLine();

        String[] parts = input.split(",");

        ArrayList<String> participantIds =
                new ArrayList<>();

        for (String part : parts) {
            String id = part.trim();

            if (id.isEmpty()) {
                continue;
            }

            if (!memberExists(id)) {
                throw new IllegalArgumentException(
                        "Unknown member ID: " + id);
            }

            if (participantIds.contains(id)) {
                throw new IllegalArgumentException(
                        "Duplicate participant: " + id);
            }

            participantIds.add(id);
        }

        if (participantIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one participant is required");
        }

        return participantIds;
    }

    // ================= EQUAL SPLIT =================

    private HashMap<String, Double> equalShares(
            double amount,
            ArrayList<String> participantIds) {

        if (amount <= 0 || participantIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid amount or participants");
        }

        HashMap<String, Double> shares =
                new HashMap<>();

        double each = amount / participantIds.size();

        for (String id : participantIds) {
            if (!memberExists(id)) {
                throw new IllegalArgumentException(
                        "Unknown member: " + id);
            }

            shares.put(id, each);
        }

        return shares;
    }

    // ================= PERCENTAGE SPLIT =================

    private HashMap<String, Double> percentageShares(
            double amount,
            HashMap<String, Double> percentages) {

        if (amount <= 0 || percentages.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid amount or percentages");
        }

        double totalPercentage = 0;

        for (double percentage : percentages.values()) {
            if (!Double.isFinite(percentage)
                    || percentage < 0
                    || percentage > 100) {

                throw new IllegalArgumentException(
                        "Percentage must be between 0 and 100");
            }

            totalPercentage += percentage;
        }

        if (Math.abs(totalPercentage - 100) > 0.001) {
            throw new IllegalArgumentException(
                    "Percentages must total 100");
        }

        HashMap<String, Double> shares =
                new HashMap<>();

        for (String id : percentages.keySet()) {
            if (!memberExists(id)) {
                throw new IllegalArgumentException(
                        "Unknown member: " + id);
            }

            double percentage = percentages.get(id);

            double share = amount * percentage / 100.0;

            shares.put(id, share);
        }

        return shares;
    }

    // ================= RECORD EXPENSE =================

    private void recordExpense(
            String payer,
            String category,
            String description,
            double amount,
            HashMap<String, Double> shares) {

        if (!memberExists(payer)) {
            throw new IllegalArgumentException(
                    "Unknown payer");
        }

        if (!shares.containsKey(payer)) {
            throw new IllegalArgumentException(
                    "Payer must be included in participants");
        }

        // Payer receives credit for full payment
        balances.put(
                payer,
                balances.get(payer) + amount);

        // Participants are charged their individual shares
        for (String id : shares.keySet()) {
            balances.put(
                    id,
                    balances.get(id) - shares.get(id));
        }

        String expenseId = "E" + expenseCounter++;

        Expense expense = new Expense(
                expenseId,
                payer,
                category,
                description,
                amount,
                shares);

        expenses.add(expense);

        // New expense invalidates old pending suggestions
        settlements.removeIf(s -> !s.isCompleted());

        System.out.println(
                "Expense recorded successfully: " + expenseId);
    }

    // ================= EQUAL EXPENSE =================

    private void enterEqualExpense() {
        String payer = readPayer();

        double amount = readAmount();

        String category = readCategory();

        String description = readDescription();

        ArrayList<String> participants =
                readParticipants();

        if (!participants.contains(payer)) {
            throw new IllegalArgumentException(
                    "Payer must be a participant");
        }

        HashMap<String, Double> shares =
                equalShares(amount, participants);

        recordExpense(
                payer,
                category,
                description,
                amount,
                shares);
    }

    // ================= PERCENTAGE EXPENSE =================

    private void enterPercentageExpense() {
        String payer = readPayer();

        double amount = readAmount();

        String category = readCategory();

        String description = readDescription();

        ArrayList<String> participants =
                readParticipants();

        if (!participants.contains(payer)) {
            throw new IllegalArgumentException(
                    "Payer must be a participant");
        }

        HashMap<String, Double> percentages =
                new HashMap<>();

        for (String id : participants) {
            System.out.print(
                    "Enter percentage for " +
                    getMemberName(id) + ": ");

            double percentage =
                    Double.parseDouble(sc.nextLine());

            percentages.put(id, percentage);
        }

        HashMap<String, Double> shares =
                percentageShares(amount, percentages);

        recordExpense(
                payer,
                category,
                description,
                amount,
                shares);
    }

    // ================= SHOW EXPENSES =================

    private void showExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded.");
            return;
        }

        System.out.println("\n------ EXPENSE HISTORY ------");

        for (Expense e : expenses) {
            System.out.println("\nExpense ID: " + e.getId());

            System.out.println(
                    "Payer: " + getMemberName(e.getPayerId()));

            System.out.println(
                    "Category: " + e.getCategory());

            System.out.println(
                    "Description: " + e.getDescription());

            System.out.printf(
                    "Amount: Rs. %.2f%n", e.getAmount());

            System.out.println("Participant shares:");

            HashMap<String, Double> shares =
                    e.getShares();

            for (String id : shares.keySet()) {
                System.out.printf(
                        "%s : Rs. %.2f%n",
                        getMemberName(id),
                        shares.get(id));
            }
        }
    }

    // ================= SHOW BALANCES =================

    private void showBalances() {
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }

        System.out.println("\n------ MEMBER BALANCES ------");

        for (Member m : members) {
            double balance = balances.get(m.getId());

            if (balance > 0.005) {
                System.out.printf(
                        "%s receives Rs. %.2f%n",
                        m.getName(),
                        balance);

            } else if (balance < -0.005) {
                System.out.printf(
                        "%s owes Rs. %.2f%n",
                        m.getName(),
                        -balance);

            } else {
                System.out.println(
                        m.getName() + " is settled");
            }
        }
    }

    // ================= SETTLEMENT SUGGESTIONS =================

    private ArrayList<Settlement> suggestSettlements() {

        HashMap<String, Double> temp =
                new HashMap<>(balances);

        ArrayList<String> debtors =
                new ArrayList<>();

        ArrayList<String> creditors =
                new ArrayList<>();

        for (String id : temp.keySet()) {
            if (temp.get(id) < -0.005) {
                debtors.add(id);
            }

            if (temp.get(id) > 0.005) {
                creditors.add(id);
            }
        }

        Collections.sort(debtors);
        Collections.sort(creditors);

        ArrayList<Settlement> result =
                new ArrayList<>();

        int i = 0;
        int j = 0;

        while (i < debtors.size()
                && j < creditors.size()) {

            String debtor = debtors.get(i);

            String creditor = creditors.get(j);

            double debt = -temp.get(debtor);

            double credit = temp.get(creditor);

            double payment = Math.min(debt, credit);

            result.add(
                    new Settlement(
                            debtor,
                            creditor,
                            payment));

            temp.put(
                    debtor,
                    temp.get(debtor) + payment);

            temp.put(
                    creditor,
                    temp.get(creditor) - payment);

            if (Math.abs(temp.get(debtor)) < 0.005) {
                i++;
            }

            if (Math.abs(temp.get(creditor)) < 0.005) {
                j++;
            }
        }

        return result;
    }

    // ================= DISPLAY SUGGESTIONS =================

    private void printSuggestions() {

        ArrayList<Settlement> suggestions =
                suggestSettlements();

        if (suggestions.isEmpty()) {
            System.out.println("All members are settled.");
            return;
        }

        // Remove old pending suggestions
        settlements.removeIf(s -> !s.isCompleted());

        settlements.addAll(suggestions);

        System.out.println("\n------ SETTLEMENT SUGGESTIONS ------");

        for (int i = 0; i < suggestions.size(); i++) {
            Settlement s = suggestions.get(i);

            System.out.printf(
                    "%d. %s pays %s Rs. %.2f%n",
                    i + 1,
                    getMemberName(s.getFromId()),
                    getMemberName(s.getToId()),
                    s.getAmount());
        }
    }

    // ================= COMPLETE SETTLEMENT =================

    private void completeSettlement() {

        ArrayList<Settlement> pending =
                new ArrayList<>();

        for (Settlement s : settlements) {
            if (!s.isCompleted()) {
                pending.add(s);
            }
        }

        if (pending.isEmpty()) {
            System.out.println(
                    "No pending settlements. Generate suggestions first.");
            return;
        }

        System.out.println("\n------ PENDING SETTLEMENTS ------");

        for (int i = 0; i < pending.size(); i++) {
            Settlement s = pending.get(i);

            System.out.printf(
                    "%d. %s pays %s Rs. %.2f%n",
                    i + 1,
                    getMemberName(s.getFromId()),
                    getMemberName(s.getToId()),
                    s.getAmount());
        }

        System.out.print(
                "Enter settlement number to complete: ");

        int choice = Integer.parseInt(sc.nextLine());

        if (choice < 1 || choice > pending.size()) {
            throw new IllegalArgumentException(
                    "Invalid settlement number");
        }

        Settlement s = pending.get(choice - 1);

        // Update debtor balance
        balances.put(
                s.getFromId(),
                balances.get(s.getFromId()) + s.getAmount());

        // Update creditor balance
        balances.put(
                s.getToId(),
                balances.get(s.getToId()) - s.getAmount());

        s.setCompleted(true);

        System.out.println(
                "Settlement completed successfully!");
    }

    // ================= OUTSTANDING REPORT =================

    private void outstandingReport() {

        System.out.println("\n====== OUTSTANDING REPORT ======");

        showBalances();

        System.out.println("\nPending settlement records:");

        boolean found = false;

        for (Settlement s : settlements) {
            if (!s.isCompleted()) {
                found = true;

                System.out.printf(
                        "%s -> %s : Rs. %.2f%n",
                        getMemberName(s.getFromId()),
                        getMemberName(s.getToId()),
                        s.getAmount());
            }
        }

        if (!found) {
            System.out.println("No pending settlement records.");
        }
    }

    // ================= MAIN MENU =================

    private void run() {

        boolean running = true;

        while (running) {

            System.out.println(
                    "\n====================================");

            System.out.println(
                    " GROUP EXPENSE SPLIT CALCULATOR");

            System.out.println(
                    " Group: " + groupName);

            System.out.println(
                    "====================================");

            System.out.println("1. Create group");
            System.out.println("2. Add member");
            System.out.println("3. List members");
            System.out.println("4. Record equal expense");
            System.out.println("5. Record percentage expense");
            System.out.println("6. Show expenses");
            System.out.println("7. Show balances");
            System.out.println("8. Generate settlement suggestions");
            System.out.println("9. Complete settlement");
            System.out.println("10. Outstanding report");
            System.out.println("0. Exit");

            System.out.print("Enter your choice: ");

            String choice = sc.nextLine();

            try {
                switch (choice) {

                    case "1":
                        createGroup();
                        break;

                    case "2":
                        addMember();
                        break;

                    case "3":
                        listMembers();
                        break;

                    case "4":
                        enterEqualExpense();
                        break;

                    case "5":
                        enterPercentageExpense();
                        break;

                    case "6":
                        showExpenses();
                        break;

                    case "7":
                        showBalances();
                        break;

                    case "8":
                        printSuggestions();
                        break;

                    case "9":
                        completeSettlement();
                        break;

                    case "10":
                        outstandingReport();
                        break;

                    case "0":
                        running = false;
                        System.out.println("Thank you!");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (NumberFormatException e) {
                System.out.println(
                        "Please enter a valid number.");

            } catch (IllegalArgumentException e) {
                System.out.println(
                        "Input error: " + e.getMessage());
            }
        }

        sc.close();
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        ExpenseSplitCalculator app =
                new ExpenseSplitCalculator();

        app.run();
    }
}
