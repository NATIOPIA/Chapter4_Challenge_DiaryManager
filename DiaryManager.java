import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.*;
import java.util.zip.*;

public class DiaryManager {

    private static final String DIARY_DIR = "diary_entries"; // folder to store entries
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm_ss");

    public static void main(String[] args) {
        try {
            Files.createDirectories(Paths.get(DIARY_DIR)); // ensure directory exists
        } catch (IOException e) {
            System.out.println("Failed to create diary directory: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Personal Diary Manager ===");
            System.out.println("1. Write a new entry");
            System.out.println("2. Read an entry");
            System.out.println("3. Search entries");
            System.out.println("4. Backup all entries");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1" -> writeEntry(scanner);
                case "2" -> readEntry(scanner);
                case "3" -> searchEntries(scanner);
                case "4" -> backupEntries();
                case "5" -> {
                    System.out.println("Exiting Diary Manager. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 1-5.");
            }
        }
    }

    // --- Write a new diary entry ---
    private static void writeEntry(Scanner scanner) {
        System.out.println("\nEnter your diary entry (type 'END' on a new line to finish):");
        StringBuilder entryText = new StringBuilder();
        while (true) {
            String line = scanner.nextLine();
            if ("END".equalsIgnoreCase(line))
                break;
            entryText.append(line).append(System.lineSeparator());
        }

        String timestamp = LocalDateTime.now().format(FORMATTER);
        String fileName = "diary_" + timestamp + ".txt";
        Path filePath = Paths.get(DIARY_DIR, fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(entryText.toString());
            System.out.println("Diary entry saved as: " + fileName);
        } catch (IOException e) {
            System.out.println("Failed to save entry: " + e.getMessage());
        }
    }

    // --- Read a diary entry ---
    private static void readEntry(Scanner scanner) {
        try {
            List<Path> entries = listDiaryFiles();
            if (entries.isEmpty()) {
                System.out.println("No diary entries found.");
                return;
            }

            System.out.println("\nDiary Entries:");
            for (int i = 0; i < entries.size(); i++) {
                System.out.println((i + 1) + ". " + entries.get(i).getFileName());
            }

            System.out.print("Choose an entry number to read: ");
            int choice = Integer.parseInt(scanner.nextLine());
            if (choice < 1 || choice > entries.size()) {
                System.out.println("Invalid entry number.");
                return;
            }

            Path selectedEntry = entries.get(choice - 1);
            System.out.println("\n--- Entry Content ---");
            try (BufferedReader reader = Files.newBufferedReader(selectedEntry)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading entries: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Enter a number.");
        }
    }

    // --- Search diary entries for a keyword ---
    private static void searchEntries(Scanner scanner) {
        System.out.print("\nEnter keyword to search: ");
        String keyword = scanner.nextLine().toLowerCase();

        try {
            List<Path> entries = listDiaryFiles();
            boolean found = false;

            for (Path entry : entries) {
                List<String> lines = Files.readAllLines(entry);
                for (String line : lines) {
                    if (line.toLowerCase().contains(keyword)) {
                        System.out.println("Found in " + entry.getFileName());
                        found = true;
                        break;
                    }
                }
            }

            if (!found)
                System.out.println("No entries found containing: " + keyword);
        } catch (IOException e) {
            System.out.println("Error searching entries: " + e.getMessage());
        }
    }

    // --- Backup all entries to a ZIP file ---
    private static void backupEntries() {
        String backupFileName = "diary_backup_" + LocalDateTime.now().format(FORMATTER) + ".zip";
        Path backupPath = Paths.get(backupFileName);

        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(backupPath))) {
            List<Path> entries = listDiaryFiles();
            for (Path file : entries) {
                zos.putNextEntry(new ZipEntry(file.getFileName().toString()));
                Files.copy(file, zos);
                zos.closeEntry();
            }
            System.out.println("Backup created successfully: " + backupFileName);
        } catch (IOException e) {
            System.out.println("Failed to create backup: " + e.getMessage());
        }
    }

    // --- Utility: List all diary files ---
    private static List<Path> listDiaryFiles() throws IOException {
        try (Stream<Path> stream = Files.list(Paths.get(DIARY_DIR))) {
            return stream.filter(Files::isRegularFile)
                    .sorted()
                    .collect(Collectors.toList()); // compatible with Java 8+
        }
    }
}
