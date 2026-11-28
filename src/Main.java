import java.time.LocalDate;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        System.out.println("Internship Tracker");
        System.out.println("Sample internships");

        ArrayList<Internship> internships = new ArrayList<>();
        internships.add(new Internship(1, "Maple Robotics", "Software Engineering Intern",
                Internship.Status.INTERESTED, "https://example.com/robotics-internship",
                LocalDate.of(2027, 1, 15), null, "Prepare a project summary."));
        internships.add(new Internship(2, "Harbor Analytics", "Data Engineering Intern",
                Internship.Status.APPLIED, "", null, LocalDate.of(2027, 1, 22), ""));

        for (Internship internship : internships) {
            printInternship(internship);
        }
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
