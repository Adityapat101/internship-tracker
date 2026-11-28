import java.time.LocalDate;

public class Internship {
    private final int id;
    private final String company;
    private final String role;
    private final Status status;
    private final String link;
    private final LocalDate deadline;
    private final LocalDate followUpDate;
    private final String notes;

    public Internship(int id, String company, String role, Status status, String link,
            LocalDate deadline, LocalDate followUpDate, String notes) {
        this.id = id;
        this.company = company;
        this.role = role;
        this.status = status;
        this.link = link;
        this.deadline = deadline;
        this.followUpDate = followUpDate;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public String getCompany() {
        return company;
    }

    public String getRole() {
        return role;
    }

    public Status getStatus() {
        return status;
    }

    public String getLink() {
        return link;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public String getNotes() {
        return notes;
    }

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
