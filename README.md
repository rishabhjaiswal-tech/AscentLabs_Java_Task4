# AscentLabs_Java_Task4 - Mess Bill Splitter

A Java console app for tracking shared hostel or mess expenses using `ArrayList`, `HashMap`, and an exact settlement calculator.

## What It Does
- Logs shared expenses (payer, amount, description, and participants) in an **`ArrayList<Expense>`** backed by an encapsulated **`Expense`** class.
- Supports splitting an expense among **all roommates** or a **selected subset**.
- Computes net balances in a **`HashMap<String, Long>`** using **exact integer paise** so uneven splits (like Rs. 100 split 3 ways) always sum to **`Rs. 0.00`**.
- Generates a greedy **who-owes-whom settlement plan** matching the largest debtor with the largest creditor to minimize transfers.
- Lets you view logged expenses, check the balance sum, and add new roommates anytime.

## How to Run
1. Make sure Java (JDK 9+) is installed (`java -version`).
2. Compile all Java files:
   ```bash
   javac *.java
   ```
3. Run the program:
   ```bash
   java MessBillSplitter
   ```

## Sample Run
```text
=== Mess Bill Splitter ===
Enter roommate names (comma-separated, at least 2): rishabh
Please enter at least 2 unique names.
Enter roommate names (comma-separated, at least 2): rishabh shailesh
Please enter at least 2 unique names.
Enter roommate names (comma-separated, at least 2): rishabh, shailesh
Roommates added: rishabh, shailesh

--- Menu ---
1. Add an expense
2. View all expenses
3. Show net balances
4. Show who owes whom
5. Add a roommate
0. Quit
Choose an option: 1

Who paid?
  1. rishabh
  2. shailesh
Select payer (1-2): 1
Amount (Rs.): 3000
What was it for? cake cutting
Split among all roommates? (y/n): y
Logged: rishabh paid Rs. 3000.00 for "cake cutting" (split among: rishabh, shailesh)

--- Menu ---
1. Add an expense
2. View all expenses
3. Show net balances
4. Show who owes whom
5. Add a roommate
0. Quit
Choose an option: 2

--- Expenses (1) ---
1. rishabh paid Rs. 3000.00 for "cake cutting" (split among: rishabh, shailesh)
Total spent: Rs. 3000.00

--- Menu ---
1. Add an expense
2. View all expenses
3. Show net balances
4. Show who owes whom
5. Add a roommate
0. Quit
Choose an option: 4

--- Who Owes Whom (Settlement Plan) ---
- shailesh pays rishabh Rs. 1500.00

--- Menu ---
1. Add an expense
2. View all expenses
3. Show net balances
4. Show who owes whom
5. Add a roommate
0. Quit
Choose an option: 0
Goodbye!
```

## Reflection
I built a Mess Bill Splitter in Java with a dedicated `Expense` model class, an `ArrayList<Expense>` to log shared bills, and a `HashMap<String, Long>` inside `calculateBalances()` to compute net balances cleanly.

The biggest trap with bill splitting is floating-point rounding — splitting Rs. 100 among 3 people as `33.33` leaves `Rs. 0.01` missing so balances don't add up to zero. To fix that, I converted amounts to exact integer paise (`Math.round(amount * 100.0)`) and distributed the remainder 1 paisa at a time, guaranteeing the balance sum is always `Rs. 0.00`. For extras, I added subset splitting (only selected roommates share an expense), a greedy settlement planner that minimizes transactions, and a dynamic option to add new roommates. Next, I would add file persistence to save expenses between sessions.
