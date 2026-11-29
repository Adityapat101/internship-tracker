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
        if (id < 1) {
            throw new IllegalArgumentException("The ID must be a positive number.");
        }
        checkText(company, "Company", true);
        checkText(role, "Role", true);
        checkText(link, "Link", false);
        checkText(notes, "Notes", false);
        if (status == null) {
            throw new IllegalArgumentException("Status is required.");
        }

        this.id = id;
        this.company = company.strip();
        this.role = role.strip();
        this.status = status;
        this.link = link;
        this.deadline = deadline;
        this.followUpDate = followUpDate;
        this.notes = notes;
    }

    private static void checkText(String value, String label, boolean required) {
        if (value == null || (required && value.isBlank())) {
            throw new IllegalArgumentException(label + " is required.");
        }
        // Tabs and line breaks are reserved for separating fields and records in the file.
        if (value.contains("\t") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(label + " cannot contain tabs or line breaks.");
        }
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
