import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BackendTest {
    public static void main(String[] args) throws IOException {
        Path work = Path.of(args[0]);
        testRestartAndUpdates(work.resolve("new").resolve("internships.tsv"));
        testSparseIds(work.resolve("sparse.tsv"));
        testUpcomingDates(work.resolve("upcoming.tsv"));
        testSearch(work.resolve("search.tsv"));
        testInternshipFeed();
        testLivePages();
        testInvalidRecords(work.resolve("invalid.tsv"));
        testUnreadablePath(work.resolve("directory.tsv"));
        System.out.println("Backend tests passed.");
    }

    private static void testRestartAndUpdates(Path file) throws IOException {
        InternshipTracker tracker = new InternshipTracker(file);
        check(!Files.exists(file), "Creating a tracker should not create a data file.");
        check(tracker.list().isEmpty(), "First run should be empty.");

        Internship first = tracker.add("  Café Labs  ", "  Software Intern  ", "");
        Internship second = tracker.add("Harbor Analytics", "Data Intern", "");
        check(first.getId() == 1 && second.getId() == 2, "New IDs should start at 1.");
        check(first.getCompany().equals("Café Labs") && first.getRole().equals("Software Intern"),
                "Company and role should be trimmed.");
        check(second.getStatus() == Internship.Status.INTERESTED, "New internships should be Interested.");

        String link = "https://example.org/internship";
        String notes = "  Ask about the summer start date.  ";
        tracker.update(second.getId(), "status", "aPpLiEd");
        tracker.update(second.getId(), "link", link);
        tracker.update(second.getId(), "deadline", "2028-02-29");
        tracker.update(second.getId(), "follow-up", "2028-03-03");
        Internship updated = tracker.update(second.getId(), "notes", notes);
        check(updated.getId() == second.getId() && updated.getRole().equals("Data Intern")
                && updated.getCompany().equals("Harbor Analytics"), "Updates should preserve identity.");

        String saved = Files.readString(file);
        expectInvalidUpdate(tracker, 99, "status", "OFFER");
        expectInvalidUpdate(tracker, second.getId(), "deadline", "2027-02-29");
        expectInvalidUpdate(tracker, second.getId(), "notes", "Extra\tcolumn");
        check(Files.readString(file).equals(saved), "Invalid updates should leave the file alone.");

        List<Internship> loaded = new InternshipTracker(file).list();
        check(loaded.size() == 2, "Restart should restore both records.");
        Internship unchanged = loaded.get(0);
        check(unchanged.getId() == 1 && unchanged.getCompany().equals("Café Labs"),
                "Restart should restore stable IDs and Unicode text.");
        check(unchanged.getStatus() == Internship.Status.INTERESTED && unchanged.getLink().isEmpty()
                && unchanged.getDeadline() == null && unchanged.getFollowUpDate() == null
                && unchanged.getNotes().isEmpty(), "The first entry should keep all its original fields.");
        Internship restored = loaded.get(1);
        check(restored.getStatus() == Internship.Status.APPLIED && restored.getLink().equals(link)
                && restored.getNotes().equals(notes), "Status, link, and untrimmed notes should survive restart.");
        check(restored.getDeadline().equals(LocalDate.of(2028, 2, 29))
                && restored.getFollowUpDate().equals(LocalDate.of(2028, 3, 3)),
                "Both dates should survive restart.");

        tracker.update(second.getId(), "notes", "");
        tracker.update(second.getId(), "follow-up", "");
        Internship cleared = new InternshipTracker(file).list().get(1);
        check(cleared.getFollowUpDate() == null && cleared.getNotes().isEmpty(),
                "Empty values should clear optional fields, including trailing TSV columns.");
    }

    private static void testSparseIds(Path file) throws IOException {
        Files.writeString(file, "7\tHarbor\tIntern\tINTERESTED\t\t\t\t\n"
                + "3\tMaple\tIntern\tAPPLIED\t\t\t\t\n");
        InternshipTracker tracker = new InternshipTracker(file);
        check(tracker.add("Northstar", "Intern", "").getId() == 8,
                "New IDs should follow the highest saved ID.");
        check(new InternshipTracker(file).list().stream().map(Internship::getId).toList()
                .equals(List.of(7, 3, 8)), "Round-trip should preserve all IDs and insertion order.");

        Files.writeString(file, "");
        check(new InternshipTracker(file).list().isEmpty(), "An empty file should load as an empty list.");
    }

    private static void testUpcomingDates(Path file) throws IOException {
        InternshipTracker tracker = new InternshipTracker(file);
        LocalDate today = LocalDate.of(2027, 1, 10);
        check(tracker.upcoming(today).isEmpty(), "An empty tracker should have no upcoming dates.");
        int first = tracker.add("Maple", "Intern", "").getId();
        int second = tracker.add("Harbor", "Intern", "").getId();
        int third = tracker.add("Northstar", "Intern", "").getId();

        tracker.update(first, "deadline", "2027-01-12");
        tracker.update(first, "follow-up", "2027-01-12");
        tracker.update(second, "deadline", "2027-01-09");
        tracker.update(second, "follow-up", "2027-01-10");
        tracker.update(third, "deadline", "2027-01-12");

        List<String> events = tracker.upcoming(today).stream()
                .map(event -> event.date() + " " + event.internship().getId() + " " + event.kind())
                .toList();
        check(events.equals(List.of("2027-01-10 2 Follow-up", "2027-01-12 1 Deadline",
                "2027-01-12 1 Follow-up", "2027-01-12 3 Deadline")),
                "Upcoming dates should include today, omit past or absent dates, and sort ties.");
    }

    private static void testInvalidRecords(Path file) throws IOException {
        String valid = "7\tHarbor\tIntern\tINTERESTED\t\t\t\t\n";
        expectInvalidFile(file, "0\tMaple\tIntern\tINTERESTED\t\t\t\t\n", 1);
        expectInvalidFile(file, valid + valid, 2);
        expectInvalidFile(file, valid + "8\tMaple\tIntern\tINTERESTED\t\t2027-02-29\t\t\n", 2);
        expectInvalidFile(file, valid + "8\tMaple\tIntern\tUNKNOWN\t\t\t\t\n", 2);
        expectInvalidFile(file, valid + "8\tMaple\tIntern\n", 2);
    }

    private static void testSearch(Path file) throws IOException {
        InternshipTracker tracker = new InternshipTracker(file);
        check(tracker.search("data", null).isEmpty(), "Search should work on an empty list.");
        Internship first = tracker.add("Café Data", "Software Intern", "");
        Internship second = tracker.add("Harbor Analytics", "Data Intern", "");
        tracker.update(second.getId(), "status", "Applied");

        List<Integer> matches = tracker.search("  DATA  ", null).stream()
                .map(Internship::getId).toList();
        check(matches.equals(List.of(first.getId(), second.getId())),
                "Search should match part of the company or role and ignore case and spaces.");
        check(tracker.search("CAFÉ", null).getFirst().getId() == first.getId(),
                "Search should match non-ASCII letters case-insensitively.");
        check(tracker.search("data", Internship.Status.APPLIED).getFirst().getId() == second.getId(),
                "Status should narrow the text search.");
        check(tracker.search("", Internship.Status.INTERESTED).getFirst().getId() == first.getId(),
                "An empty query with a status should search by status alone.");
        check(tracker.search("sales", null).isEmpty(), "A missing match should return an empty list.");
    }

    private static void testInternshipFeed() throws IOException {
        String rss = """
                <rss xmlns:j="https://jobicy.com"><channel>
                  <item>
                    <title>Software Intern &amp; Research Assistant</title>
                    <link>https://jobicy.com/jobs/example</link>
                    <j:company>Maple Robotics</j:company>
                    <j:location>USA</j:location>
                    <j:job_type>Internship</j:job_type>
                  </item>
                  <item>
                    <title>Full-Time Engineer</title>
                    <link>https://jobicy.com/jobs/full-time</link>
                    <j:job_type>Full Time</j:job_type>
                  </item>
                  <item>
                    <title>Intern 2</title>
                    <j:job_type>Internship</j:job_type>
                  </item>
                </channel></rss>
                """;
        List<InternshipFeed.Posting> postings = InternshipFeed.read(
                new ByteArrayInputStream(rss.getBytes(StandardCharsets.UTF_8)));
        check(postings.equals(List.of(new InternshipFeed.Posting(
                "Software Intern & Research Assistant", "Maple Robotics", "USA",
                "https://jobicy.com/jobs/example"))), "Read only internship posts with working fields.");

        String unsafeRss = "<!DOCTYPE rss [<!ENTITY example SYSTEM 'file:///example'>]><rss/>";
        try {
            InternshipFeed.read(new ByteArrayInputStream(unsafeRss.getBytes(StandardCharsets.UTF_8)));
            throw new AssertionError("The feed parser should reject document type declarations.");
        } catch (IOException expected) {
            check(expected.getMessage().contains("could not be parsed"), "Parse errors should be readable.");
        }
    }

    private static void testUnreadablePath(Path directory) throws IOException {
        Files.createDirectory(directory);
        try {
            new InternshipTracker(directory).list();
            throw new AssertionError("A directory is not a missing data file.");
        } catch (IOException expected) {
            check(Files.isDirectory(directory), "A failed load should preserve the directory.");
        }
    }

    private static void testLivePages() {
        List<InternshipFeed.Posting> postings = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            postings.add(new InternshipFeed.Posting("Intern " + i, "Company " + i, "Location " + i,
                    "https://example.org/intern-" + i));
        }

        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);

            int next = TrackerCommands.printLivePage(postings, 0);
            String first = output.toString(StandardCharsets.UTF_8);
            check(next == 5 && first.contains("Remote internships from Jobicy (1-5 of 7)"),
                    "The first page should advance past the first five results.");
            check(first.contains("Intern 1") && first.contains("Company 1")
                    && first.contains("Location 1") && first.contains("https://example.org/intern-1"),
                    "Each listing should show the title, company, location, and link.");
            check(first.contains("https://example.org/intern-5")
                    && !first.contains("https://example.org/intern-6"),
                    "The first page should stop after five postings.");

            output.reset();
            int end = TrackerCommands.printLivePage(postings, next);
            String last = output.toString(StandardCharsets.UTF_8);
            check(end == 7 && last.contains("Remote internships from Jobicy (6-7 of 7)")
                    && last.contains("https://example.org/intern-6")
                    && last.contains("https://example.org/intern-7")
                    && !last.contains("https://example.org/intern-5"),
                    "The final page should show only the remaining postings.");

            output.reset();
            check(TrackerCommands.printLivePage(List.of(), 0) == 0
                    && output.toString(StandardCharsets.UTF_8).strip().equals("No internships found on Jobicy."),
                    "An empty feed should explain that there are no results.");
        } finally {
            System.setOut(original);
        }
    }

    private static void expectInvalidFile(Path file, String contents, int line) throws IOException {
        Files.writeString(file, contents);
        try {
            new InternshipTracker(file).list();
            throw new AssertionError("Malformed records should fail to load.");
        } catch (IOException e) {
            check(e.getMessage().contains("line " + line), "Load failures should identify the bad line.");
        }
        try {
            new InternshipTracker(file).add("Northstar", "Intern", "");
            throw new AssertionError("Adding to a malformed file should fail.");
        } catch (IOException e) {
            check(Files.readString(file).equals(contents), "Load errors must not overwrite existing data.");
        }
    }

    private static void expectInvalidUpdate(InternshipTracker tracker, int id, String field, String value)
            throws IOException {
        try {
            tracker.update(id, field, value);
            throw new AssertionError("Expected invalid update to be rejected: " + field);
        } catch (IllegalArgumentException expected) {
            // The update must fail before the stored record changes.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
