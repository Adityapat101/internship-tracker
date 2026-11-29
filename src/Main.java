import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        InternshipTracker tracker = new InternshipTracker(Path.of("data", "internships.tsv"));
        try {
            if (args.length == 0) {
                runMenu(tracker);
            } else {
                TrackerCommands.run(tracker, args);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Internship Tracker: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void runMenu(InternshipTracker tracker) throws IOException {
        // Check the saved entries when opening the menu so a bad file is reported right away.
        tracker.list();
        System.out.println("Internship Tracker");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println();
                System.out.println("1. Add internship");
                System.out.println("2. View internships");
                System.out.println("3. Exit");
                System.out.println("Enter a choice:");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String choice = scanner.nextLine().strip();
                if (choice.equals("1")) {
                    addInternship(scanner, tracker);
                } else if (choice.equals("2")) {
                    TrackerCommands.printInternships(tracker.list());
                } else if (choice.equals("3")) {
                    break;
                } else {
                    System.out.println("Choose 1, 2, or 3.");
                }
            }
        }
        System.out.println("Goodbye!");
    }

    private static void addInternship(Scanner scanner, InternshipTracker tracker) throws IOException {
        System.out.println("Company:");
        if (!scanner.hasNextLine()) {
            return;
        }
        String company = scanner.nextLine();

        System.out.println("Role:");
        if (!scanner.hasNextLine()) {
            return;
        }
        String role = scanner.nextLine();
        try {
            Internship internship = tracker.add(company, role, "");
            System.out.println("Added internship #" + internship.getId() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
