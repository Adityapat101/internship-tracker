import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

final class TrackerCommands {
    private static final int PAGE_SIZE = 5;

    private TrackerCommands() {
    }

    static void run(InternshipTracker tracker, String[] args) throws IOException {
        switch (args[0]) {
            case "add" -> {
                if (args.length < 3 || args.length > 4) {
                    throw new IllegalArgumentException("Usage: add COMPANY ROLE [LINK]");
                }
                String link = args.length == 4 ? args[3] : "";
                Internship entry = tracker.add(args[1], args[2], link);
                System.out.println("Added internship #" + entry.getId() + ".");
            }
            case "list" -> {
                checkArguments(args, 1, "list");
                printInternships(tracker.list());
            }
            case "update" -> {
                checkArguments(args, 4, "update ID FIELD VALUE");
                Internship entry = tracker.update(readId(args[1]), args[2], args[3]);
                System.out.println("Updated internship #" + entry.getId() + ".");
            }
            case "upcoming" -> {
                checkArguments(args, 1, "upcoming");
                printUpcoming(tracker.upcoming(LocalDate.now()));
            }
            case "search" -> {
                if (args.length < 2 || args.length > 3) {
                    throw new IllegalArgumentException("Usage: search TEXT [STATUS]");
                }
                Internship.Status status = args.length == 3 ? InternshipTracker.parseStatus(args[2]) : null;
                List<Internship> matches = tracker.search(args[1], status);
                if (matches.isEmpty()) {
                    System.out.println("No matching internships.");
                } else {
                    printInternships(matches);
                }
            }
            case "find" -> {
                checkArguments(args, 1, "find");
                List<InternshipFeed.Posting> postings = InternshipFeed.fetch();
                int next = printLivePage(postings, 0);
                if (next < postings.size()) {
                    System.out.println("Choose option 2 in the menu to see more pages.");
                }
            }
            default -> throw new IllegalArgumentException("Choose add, list, update, upcoming, search, or find.");
        }
    }

    static int printLivePage(List<InternshipFeed.Posting> postings, int start) {
        if (postings.isEmpty()) {
            System.out.println("No internships found on Jobicy.");
            return 0;
        }
        int end = Math.min(start + PAGE_SIZE, postings.size());
        System.out.println("Remote internships from Jobicy (" + (start + 1) + "-" + end
                + " of " + postings.size() + ")");
        for (int i = start; i < end; i++) {
            InternshipFeed.Posting posting = postings.get(i);
            System.out.println();
            System.out.println(posting.title() + " | " + posting.company() + " | " + posting.location());
            System.out.println(posting.link());
        }
        return end;
    }

    private static void checkArguments(String[] args, int count, String usage) {
        if (args.length != count) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }

    private static int readId(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("The ID must be a positive number.");
        }
    }

    private static void printUpcoming(List<InternshipTracker.UpcomingDate> dates) {
        if (dates.isEmpty()) {
            System.out.println("No upcoming dates.");
        }
        for (InternshipTracker.UpcomingDate date : dates) {
            Internship entry = date.internship();
            System.out.println(date.date() + " " + date.kind() + " - #" + entry.getId()
                    + " " + entry.getRole() + " at " + entry.getCompany());
        }
    }

    static void printInternships(List<Internship> internships) {
        if (internships.isEmpty()) {
            System.out.println("No internships yet.");
        }
        for (Internship entry : internships) {
            System.out.println();
            System.out.println("#" + entry.getId() + " " + entry.getRole()
                    + " at " + entry.getCompany());
            System.out.println("  Status: " + entry.getStatus());
            if (!entry.getLink().isBlank()) {
                System.out.println("  Link: " + entry.getLink());
            }
            if (entry.getDeadline() != null) {
                System.out.println("  Deadline: " + entry.getDeadline());
            }
            if (entry.getFollowUpDate() != null) {
                System.out.println("  Follow-up: " + entry.getFollowUpDate());
            }
            if (!entry.getNotes().isBlank()) {
                System.out.println("  Notes: " + entry.getNotes());
            }
        }
    }
}
