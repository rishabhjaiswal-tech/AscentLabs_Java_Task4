import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Expense {
    private final String payer;
    private final double amount;
    private final long amountPaise;
    private final String description;
    private final List<String> participants;

    public Expense(String payer, double amount, String description, List<String> participants) {
        if (payer == null || payer.trim().isEmpty()) {
            throw new IllegalArgumentException("Payer cannot be empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("At least one participant is required.");
        }
        this.payer = payer.trim();
        this.amountPaise = Math.round(amount * 100.0);
        if (this.amountPaise <= 0) {
            throw new IllegalArgumentException("Amount must be at least Rs. 0.01.");
        }
        this.amount = this.amountPaise / 100.0;
        this.description = description.trim();
        this.participants = Collections.unmodifiableList(new ArrayList<>(participants));
    }

    public String getPayer() {
        return payer;
    }

    public double getAmount() {
        return amount;
    }

    public long getAmountPaise() {
        return amountPaise;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getParticipants() {
        return participants;
    }

    @Override
    public String toString() {
        return String.format("%s paid Rs. %.2f for \"%s\" (split among: %s)",
                payer, amount, description, String.join(", ", participants));
    }
}
