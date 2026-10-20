package com.daily_diary;

import com.daily_diary.entity.DiaryEntry;
import com.daily_diary.service.DiaryEntryService;
import com.daily_diary.util.HibernateUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class providing an interactive, menu-driven console interface
 * for the DailyDiary Personal Digital Diary Management System.
 */
public class Main {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DiaryEntryService diaryService = new DiaryEntryService();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        printWelcomeBanner();

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter your choice (1-10): ");
            String input = scanner.nextLine().trim();

            System.out.println(); // Spacing

            switch (input) {
                case "1":
                    handleCreateEntry(scanner);
                    break;
                case "2":
                    handleViewAllEntries();
                    break;
                case "3":
                    handleViewEntryById(scanner);
                    break;
                case "4":
                    handleUpdateEntry(scanner);
                    break;
                case "5":
                    handleDeleteEntry(scanner);
                    break;
                case "6":
                    handleSearchByTitle(scanner);
                    break;
                case "7":
                    handleFilterByMood(scanner);
                    break;
                case "8":
                    handleViewByDateRange(scanner);
                    break;
                case "9":
                    handleViewTotalCount();
                    break;
                case "10":
                    running = false;
                    System.out.println("====================================================================");
                    System.out.println("  Thank you for using DailyDiary! Your memories are safely stored.  ");
                    System.out.println("  Have a wonderful day! Goodbye!                                    ");
                    System.out.println("====================================================================");
                    break;
                default:
                    System.out.println("[!] Invalid choice. Please enter a number between 1 and 10.\n");
            }

            if (running) {
                System.out.print("\nPress ENTER to return to the main menu...");
                scanner.nextLine();
                System.out.println();
            }
        }

        // Clean up resources on exit
        scanner.close();
        HibernateUtil.shutdown();
    }

    // =========================================================================
    // Menu & Banners
    // =========================================================================

    private static void printWelcomeBanner() {
        System.out.println("====================================================================");
        System.out.println("       * * *  DAILYDIARY - PERSONAL DIGITAL DIARY SYSTEM  * * *     ");
        System.out.println("       Capture your daily thoughts, reflections, and emotions       ");
        System.out.println("====================================================================");
    }

    private static void printMenu() {
        System.out.println("--------------------------------------------------------------------");
        System.out.println("                         MAIN MENU                                  ");
        System.out.println("--------------------------------------------------------------------");
        System.out.println("  [1] Add New Diary Entry");
        System.out.println("  [2] View All Diary Entries (Newest first)");
        System.out.println("  [3] View Diary Entry by ID");
        System.out.println("  [4] Update Diary Entry");
        System.out.println("  [5] Delete Diary Entry");
        System.out.println("  [6] Search Entries by Title Keyword");
        System.out.println("  [7] Filter Entries by Mood");
        System.out.println("  [8] View Entries by Date Range");
        System.out.println("  [9] View Total Number of Entries");
        System.out.println("  [10] Exit Application");
        System.out.println("--------------------------------------------------------------------");
    }

    // =========================================================================
    // Core Feature Handlers
    // =========================================================================

    /**
     * Feature A: Create Diary Entry
     */
    private static void handleCreateEntry(Scanner scanner) {
        System.out.println(">>> [1] ADD NEW DIARY ENTRY");
        System.out.println("--------------------------------------------------");

        String title = readMandatoryString(scanner, "Enter diary title: ");
        
        System.out.println("Enter content (Type your text below. Enter '/done' on a new line when finished):");
        String content = readMultiLineContent(scanner);
        if (content.trim().isEmpty()) {
            System.out.println("[x] Error: Content cannot be empty! Entry creation cancelled.");
            return;
        }

        String mood = selectMood(scanner, "Neutral");
        LocalDate date = readDate(scanner, "Enter entry date (YYYY-MM-DD) [Press ENTER for today]: ", true, LocalDate.now());

        try {
            DiaryEntry created = diaryService.createEntry(title, content, mood, date);
            System.out.println("\n[✓] Diary entry saved successfully with ID: #" + created.getId() + "!");
            System.out.println(created.toFormattedCard());
        } catch (Exception e) {
            System.out.println("[x] Error saving diary entry: " + e.getMessage());
        }
    }

    /**
     * Feature B: View All Diary Entries
     */
    private static void handleViewAllEntries() {
        System.out.println(">>> [2] ALL DIARY ENTRIES (Latest First)");
        System.out.println("--------------------------------------------------");

        try {
            List<DiaryEntry> entries = diaryService.getAllEntries();
            if (entries.isEmpty()) {
                System.out.println("[i] Your diary is currently empty. Start writing by selecting option 1!");
            } else {
                System.out.println("Found " + entries.size() + " entry/entries:\n");
                for (DiaryEntry entry : entries) {
                    System.out.println(entry.toFormattedCard());
                }
            }
        } catch (Exception e) {
            System.out.println("[x] Error fetching entries: " + e.getMessage());
        }
    }

    /**
     * Feature B2: View Diary Entry by ID
     */
    private static void handleViewEntryById(Scanner scanner) {
        System.out.println(">>> [3] VIEW DIARY ENTRY BY ID");
        System.out.println("--------------------------------------------------");

        Long id = readLong(scanner, "Enter entry ID to view: ");
        if (id == null) return;

        try {
            DiaryEntry entry = diaryService.getEntryById(id);
            if (entry == null) {
                System.out.println("[!] No diary entry found with ID #" + id + ".");
            } else {
                System.out.println(entry.toFormattedCard());
            }
        } catch (Exception e) {
            System.out.println("[x] Error: " + e.getMessage());
        }
    }

    /**
     * Feature C: Update Diary Entry
     */
    private static void handleUpdateEntry(Scanner scanner) {
        System.out.println(">>> [4] UPDATE DIARY ENTRY");
        System.out.println("--------------------------------------------------");

        Long id = readLong(scanner, "Enter entry ID to update: ");
        if (id == null) return;

        try {
            DiaryEntry existing = diaryService.getEntryById(id);
            if (existing == null) {
                System.out.println("[!] No diary entry found with ID #" + id + ".");
                return;
            }

            System.out.println("\nExisting Entry Details:");
            System.out.println(existing.toFormattedCard());
            System.out.println("Provide new details (Leave blank and press ENTER to keep existing value):");

            // Title
            System.out.print("New Title [" + existing.getTitle() + "]: ");
            String newTitle = scanner.nextLine().trim();
            if (newTitle.isEmpty()) {
                newTitle = existing.getTitle();
            }

            // Content
            System.out.println("Update Content? (y/n) [Current: " + existing.getContent().replace("\n", " ").substring(0, Math.min(40, existing.getContent().length())) + "...]: ");
            String updateContentChoice = scanner.nextLine().trim();
            String newContent = existing.getContent();
            if (updateContentChoice.equalsIgnoreCase("y") || updateContentChoice.equalsIgnoreCase("yes")) {
                System.out.println("Enter new content (Enter '/done' on a new line when finished):");
                String entered = readMultiLineContent(scanner);
                if (!entered.trim().isEmpty()) {
                    newContent = entered;
                }
            }

            // Mood
            System.out.println("Current Mood: " + existing.getMood());
            System.out.print("Do you want to change the mood? (y/n): ");
            String changeMoodChoice = scanner.nextLine().trim();
            String newMood = existing.getMood();
            if (changeMoodChoice.equalsIgnoreCase("y") || changeMoodChoice.equalsIgnoreCase("yes")) {
                newMood = selectMood(scanner, existing.getMood());
            }

            // Date
            LocalDate newDate = readDate(scanner,
                    "New Date (YYYY-MM-DD) [Press ENTER to keep " + existing.getEntryDate() + "]: ",
                    true,
                    existing.getEntryDate());

            DiaryEntry updated = diaryService.updateEntry(id, newTitle, newContent, newMood, newDate);
            System.out.println("\n[✓] Diary entry #" + id + " updated successfully!");
            System.out.println(updated.toFormattedCard());

        } catch (Exception e) {
            System.out.println("[x] Error updating entry: " + e.getMessage());
        }
    }

    /**
     * Feature D: Delete Diary Entry
     */
    private static void handleDeleteEntry(Scanner scanner) {
        System.out.println(">>> [5] DELETE DIARY ENTRY");
        System.out.println("--------------------------------------------------");

        Long id = readLong(scanner, "Enter entry ID to delete: ");
        if (id == null) return;

        try {
            DiaryEntry existing = diaryService.getEntryById(id);
            if (existing == null) {
                System.out.println("[!] No diary entry found with ID #" + id + ".");
                return;
            }

            System.out.println("\nEntry to be deleted:");
            System.out.println(existing.toFormattedCard());

            System.out.print("[?] Are you sure you want to permanently delete entry #" + id + "? (y/N): ");
            String confirmation = scanner.nextLine().trim();

            if (confirmation.equalsIgnoreCase("y") || confirmation.equalsIgnoreCase("yes")) {
                boolean deleted = diaryService.deleteEntry(id);
                if (deleted) {
                    System.out.println("[✓] Diary entry #" + id + " has been successfully deleted.");
                } else {
                    System.out.println("[x] Failed to delete entry #" + id + ".");
                }
            } else {
                System.out.println("[i] Deletion cancelled by user.");
            }
        } catch (Exception e) {
            System.out.println("[x] Error deleting entry: " + e.getMessage());
        }
    }

    /**
     * Feature E: Search Diary Entries by Title Keyword
     */
    private static void handleSearchByTitle(Scanner scanner) {
        System.out.println(">>> [6] SEARCH ENTRIES BY TITLE KEYWORD");
        System.out.println("--------------------------------------------------");

        String keyword = readMandatoryString(scanner, "Enter title keyword to search: ");

        try {
            List<DiaryEntry> results = diaryService.searchByTitle(keyword);
            if (results.isEmpty()) {
                System.out.println("[i] No entries found containing '" + keyword + "' in title.");
            } else {
                System.out.println("Found " + results.size() + " matching entry/entries:\n");
                for (DiaryEntry entry : results) {
                    System.out.println(entry.toFormattedCard());
                }
            }
        } catch (Exception e) {
            System.out.println("[x] Error searching entries: " + e.getMessage());
        }
    }

    /**
     * Feature F1: Filter Entries by Mood
     */
    private static void handleFilterByMood(Scanner scanner) {
        System.out.println(">>> [7] FILTER ENTRIES BY MOOD");
        System.out.println("--------------------------------------------------");

        String mood = selectMood(scanner, "Neutral");

        try {
            List<DiaryEntry> results = diaryService.filterByMood(mood);
            if (results.isEmpty()) {
                System.out.println("[i] No entries found with mood: " + mood);
            } else {
                System.out.println("Found " + results.size() + " entry/entries with mood '" + mood + "':\n");
                for (DiaryEntry entry : results) {
                    System.out.println(entry.toFormattedCard());
                }
            }
        } catch (Exception e) {
            System.out.println("[x] Error filtering by mood: " + e.getMessage());
        }
    }

    /**
     * Feature F2: View Entries by Date Range
     */
    private static void handleViewByDateRange(Scanner scanner) {
        System.out.println(">>> [8] VIEW ENTRIES BY DATE RANGE");
        System.out.println("--------------------------------------------------");

        LocalDate startDate = readDate(scanner, "Enter Start Date (YYYY-MM-DD): ", false, null);
        LocalDate endDate = readDate(scanner, "Enter End Date (YYYY-MM-DD): ", false, null);

        if (startDate.isAfter(endDate)) {
            System.out.println("[!] Start date (" + startDate + ") cannot be after End date (" + endDate + ").");
            return;
        }

        try {
            List<DiaryEntry> results = diaryService.getEntriesByDateRange(startDate, endDate);
            if (results.isEmpty()) {
                System.out.println("[i] No entries found between " + startDate + " and " + endDate + ".");
            } else {
                System.out.println("Found " + results.size() + " entry/entries between " + startDate + " and " + endDate + ":\n");
                for (DiaryEntry entry : results) {
                    System.out.println(entry.toFormattedCard());
                }
            }
        } catch (Exception e) {
            System.out.println("[x] Error retrieving entries by date range: " + e.getMessage());
        }
    }

    /**
     * Feature F3: View Total Number of Entries
     */
    private static void handleViewTotalCount() {
        System.out.println(">>> [9] TOTAL NUMBER OF ENTRIES");
        System.out.println("--------------------------------------------------");

        try {
            long total = diaryService.getTotalEntryCount();
            System.out.println("+------------------------------------------------------+");
            System.out.println(String.format("|  Total Recorded Diary Entries: %-21d |", total));
            System.out.println("+------------------------------------------------------+");
        } catch (Exception e) {
            System.out.println("[x] Error counting entries: " + e.getMessage());
        }
    }

    // =========================================================================
    // Console Input Helpers
    // =========================================================================

    private static String readMandatoryString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[!] This field is mandatory and cannot be empty. Please try again.");
        }
    }

    private static String readMultiLineContent(Scanner scanner) {
        StringBuilder sb = new StringBuilder();
        while (true) {
            String line = scanner.nextLine();
            if (line.trim().equalsIgnoreCase("/done")) {
                break;
            }
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(line);
        }
        return sb.toString();
    }

    private static Long readLong(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("[!] Input cancelled.");
                return null;
            }
            try {
                long val = Long.parseLong(input);
                if (val <= 0) {
                    System.out.println("[!] Please enter a positive number greater than 0.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid number format. Please enter a valid integer ID (e.g., 1, 2, 3).");
            }
        }
    }

    private static LocalDate readDate(Scanner scanner, String prompt, boolean allowDefault, LocalDate defaultVal) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty() && allowDefault) {
                return defaultVal;
            }
            try {
                return LocalDate.parse(input, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("[!] Invalid date format. Please use the YYYY-MM-DD format (e.g., 2026-10-19).");
            }
        }
    }

    private static String selectMood(Scanner scanner, String defaultMood) {
        System.out.println("Select Mood:");
        System.out.println("  1. Happy");
        System.out.println("  2. Sad");
        System.out.println("  3. Excited");
        System.out.println("  4. Angry");
        System.out.println("  5. Neutral");
        System.out.print("Enter choice (1-5) [Press ENTER for " + defaultMood + "]: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1": return "Happy";
            case "2": return "Sad";
            case "3": return "Excited";
            case "4": return "Angry";
            case "5": return "Neutral";
            case "": return defaultMood;
            default:
                if (diaryService.isValidMood(choice)) {
                    return diaryService.normalizeMood(choice);
                }
                System.out.println("[!] Invalid choice. Defaulting to '" + defaultMood + "'.");
                return defaultMood;
        }
    }
}
