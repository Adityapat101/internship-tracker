import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class InternshipTracker {
    private final InternshipStore store;

    public InternshipTracker(Path file) {
        store = new InternshipStore(file);
    }

    public List<Internship> list() throws IOException {
        return List.copyOf(store.load());
    }

    public List<Internship> search(String text, Internship.Status status) throws IOException {
        if (text == null) {
            throw new IllegalArgumentException("A search needs a query.");
        }
        String query = text.strip().toLowerCase(Locale.ROOT);
        List<Internship> matches = new ArrayList<>();
        for (Internship internship : list()) {
            if (status != null && internship.getStatus() != status) {
                continue;
            }
            String company = internship.getCompany().toLowerCase(Locale.ROOT);
            String role = internship.getRole().toLowerCase(Locale.ROOT);
            if (company.contains(query) || role.contains(query)) {
                matches.add(internship);
            }
        }
        return List.copyOf(matches);
    }

    public Internship add(String company, String role, String link) throws IOException {
        if (company == null || role == null || company.isBlank() || role.isBlank()) {
            throw new IllegalArgumentException("Company and role are required.");
        }

        return store.edit(internships -> {
            int lastId = 0;
            for (Internship internship : internships) {
                lastId = Math.max(lastId, internship.getId());
            }
            if (lastId == Integer.MAX_VALUE) {
                throw new IllegalArgumentException("No more internship IDs are available.");
            }
            Internship internship = new Internship(lastId + 1, company, role,
                    Internship.Status.INTERESTED, link, null, null, "");
            internships.add(internship);
            return internship;
        });
    }

    public Internship update(int id, String field, String value) throws IOException {
        if (id < 1) {
            throw new IllegalArgumentException("The ID must be a positive number.");
        }
        if (field == null || value == null) {
            throw new IllegalArgumentException("An update needs a field and value.");
        }
        return store.edit(internships -> {
            for (int i = 0; i < internships.size(); i++) {
                Internship current = internships.get(i);
                if (current.getId() == id) {
                    Internship updated = updateField(current, field, value);
                    internships.set(i, updated);
                    return updated;
                }
            }
            throw new IllegalArgumentException("No internship found with ID " + id + ".");
        });
    }

    private static Internship updateField(Internship current, String field, String value) {
        Internship.Status status = current.getStatus();
        String link = current.getLink();
        LocalDate deadline = current.getDeadline();
        LocalDate followUp = current.getFollowUpDate();
        String notes = current.getNotes();

        switch (field.strip().toLowerCase(Locale.ROOT)) {
            case "status" -> status = parseStatus(value);
            case "link" -> link = value;
            case "deadline" -> deadline = readDate(value);
            case "follow-up" -> followUp = readDate(value);
            case "notes" -> notes = value;
            default -> throw new IllegalArgumentException(
                    "Choose status, link, deadline, follow-up, or notes.");
        }
        return new Internship(current.getId(), current.getCompany(), current.getRole(),
                status, link, deadline, followUp, notes);
    }

    static Internship.Status parseStatus(String value) {
        try {
            return Internship.Status.valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Choose Interested, Applied, Interviewing, Offer, or Rejected.");
        }
    }

    private static LocalDate readDate(String value) {
        if (value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.strip());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Enter a valid date in YYYY-MM-DD format.");
        }
    }

    public List<UpcomingDate> upcoming(LocalDate from) throws IOException {
        List<UpcomingDate> dates = new ArrayList<>();
        for (Internship internship : list()) {
            LocalDate deadline = internship.getDeadline();
            if (deadline != null && !deadline.isBefore(from)) {
                dates.add(new UpcomingDate(internship, deadline, "Deadline"));
            }
            LocalDate followUp = internship.getFollowUpDate();
            if (followUp != null && !followUp.isBefore(from)) {
                dates.add(new UpcomingDate(internship, followUp, "Follow-up"));
            }
        }
        dates.sort(Comparator.comparing(UpcomingDate::date)
                .thenComparingInt(date -> date.internship().getId())
                .thenComparing(UpcomingDate::kind));
        return List.copyOf(dates);
    }

    public record UpcomingDate(Internship internship, LocalDate date, String kind) {
    }
}
