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
        System.out.printf("%n#%d %s at %s%n", internship.id(), internship.role(), internship.company());
        System.out.println("  Status: " + internship.status());
        if (!internship.link().isBlank()) {
            System.out.println("  Link: " + internship.link());
        }
        if (internship.deadline() != null) {
            System.out.println("  Deadline: " + internship.deadline());
        }
        if (internship.followUpDate() != null) {
            System.out.println("  Follow-up: " + internship.followUpDate());
        }
        if (!internship.notes().isBlank()) {
            System.out.println("  Notes: " + internship.notes());
        }
    }
}
