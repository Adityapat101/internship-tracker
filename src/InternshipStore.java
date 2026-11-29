import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

final class InternshipStore {
    private final Path file;

    InternshipStore(Path file) {
        this.file = file.toAbsolutePath().normalize();
    }

    ArrayList<Internship> load() throws IOException {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (NoSuchFileException e) {
            return new ArrayList<>();
        }

        ArrayList<Internship> internships = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        for (int i = 0; i < lines.size(); i++) {
            try {
                Internship internship = parseLine(lines.get(i));
                if (!ids.add(internship.getId())) {
                    throw new IllegalArgumentException("Duplicate internship ID.");
                }
                internships.add(internship);
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new IOException("Invalid data in " + file + " at line " + (i + 1)
                        + ": " + e.getMessage(), e);
            }
        }
        return internships;
    }

    Internship edit(Function<ArrayList<Internship>, Internship> change) throws IOException {
        // Serialize edits so two runs cannot read the same old list and lose one update.
        synchronized (InternshipStore.class) {
            Files.createDirectories(file.getParent());
            Path lockFile = file.resolveSibling(file.getFileName() + ".lock");
            try (FileChannel channel = FileChannel.open(lockFile,
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                FileLock lock = channel.lock();
                try {
                    ArrayList<Internship> internships = load();
                    Internship result = change.apply(internships);
                    save(internships);
                    return result;
                } finally {
                    lock.release();
                }
            }
        }
    }

    private void save(List<Internship> internships) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Internship internship : internships) {
            lines.add(String.join("\t",
                    Integer.toString(internship.getId()),
                    internship.getCompany(),
                    internship.getRole(),
                    internship.getStatus().name(),
                    internship.getLink(),
                    formatDate(internship.getDeadline()),
                    formatDate(internship.getFollowUpDate()),
                    internship.getNotes()));
        }

        // Replace the old file only after writing a complete copy next to it.
        Path tempFile = Files.createTempFile(file.getParent(), "internships-", ".tmp");
        try {
            Files.write(tempFile, lines);
            Files.move(tempFile, file, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static Internship parseLine(String line) {
        String[] fields = line.split("\t", -1);
        if (fields.length != 8) {
            throw new IllegalArgumentException("Expected eight fields.");
        }
        return new Internship(Integer.parseInt(fields[0]), fields[1], fields[2],
                Internship.Status.valueOf(fields[3]), fields[4], parseDate(fields[5]),
                parseDate(fields[6]), fields[7]);
    }

    private static LocalDate parseDate(String value) {
        return value.isEmpty() ? null : LocalDate.parse(value);
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "" : date.toString();
    }
}
