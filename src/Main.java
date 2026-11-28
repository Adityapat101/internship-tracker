import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Internship Tracker");
        ArrayList<Internship> internships = new ArrayList<>();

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
                    addInternship(scanner, internships);
                } else if (choice.equals("2")) {
                    if (internships.isEmpty()) {
                        System.out.println("No internships yet.");
                    }
                    for (Internship internship : internships) {
                        printInternship(internship);
                    }
                } else if (choice.equals("3")) {
                    break;
                } else {
                    System.out.println("Choose 1, 2, or 3.");
                }
            }
        }
        System.out.println("Goodbye!");
    }

    private static void addInternship(Scanner scanner, ArrayList<Internship> internships) {
        System.out.println("Company:");
        if (!scanner.hasNextLine()) {
            return;
        }
        String company = scanner.nextLine().strip();

        System.out.println("Role:");
        if (!scanner.hasNextLine()) {
            return;
        }
        String role = scanner.nextLine().strip();

        if (company.isEmpty() || role.isEmpty()) {
            System.out.println("Company and role are required.");
            return;
        }

        int id = internships.size() + 1;
        internships.add(new Internship(id, company, role, Internship.Status.INTERESTED, "",
                null, null, ""));
        System.out.println("Added internship #" + id + ".");
    }

    private static void printInternship(Internship internship) {
        System.out.println();
        System.out.println("#" + internship.getId() + " " + internship.getRole()
                + " at " + internship.getCompany());
        System.out.println("  Status: " + internship.getStatus());
        if (!internship.getLink().isBlank()) {
            System.out.println("  Link: " + internship.getLink());
        }
        if (internship.getDeadline() != null) {
            System.out.println("  Deadline: " + internship.getDeadline());
        }
        if (internship.getFollowUpDate() != null) {
            System.out.println("  Follow-up: " + internship.getFollowUpDate());
        }
        if (!internship.getNotes().isBlank()) {
            System.out.println("  Notes: " + internship.getNotes());
        }
    }
}
