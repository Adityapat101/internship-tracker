import java.time.LocalDate;

public record Internship(
        int id,
        String company,
        String role,
        Status status,
        String link,
        LocalDate deadline,
        LocalDate followUpDate,
        String notes) {

    public enum Status {
        INTERESTED("Interested"),
        APPLIED("Applied"),
        INTERVIEWING("Interviewing"),
        OFFER("Offer"),
        REJECTED("Rejected");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
