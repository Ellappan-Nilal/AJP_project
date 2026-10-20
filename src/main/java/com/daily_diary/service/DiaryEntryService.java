package com.daily_diary.service;

import com.daily_diary.dao.DiaryEntryDAO;
import com.daily_diary.dao.UserDAO;
import com.daily_diary.entity.DiaryEntry;
import com.daily_diary.entity.User;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * DiaryEntryService handles business logic, input validation, and data formatting
 * before delegating operations to {@link DiaryEntryDAO}.
 */
public class DiaryEntryService {

    // Valid mood options allowed by the application
    public static final List<String> ALLOWED_MOODS = Arrays.asList(
            "Happy", "Sad", "Excited", "Angry", "Neutral"
    );

    private final DiaryEntryDAO diaryEntryDAO;

    /**
     * Default constructor initializing DiaryEntryDAO.
     */
    public DiaryEntryService() {
        this.diaryEntryDAO = new DiaryEntryDAO();
    }

    /**
     * Constructor for dependency injection (useful for unit testing).
     *
     * @param diaryEntryDAO DAO instance to use
     */
    public DiaryEntryService(DiaryEntryDAO diaryEntryDAO) {
        this.diaryEntryDAO = diaryEntryDAO;
    }

    /**
     * Validates and creates a new DiaryEntry.
     *
     * @param title     Mandatory headline (max 150 characters)
     * @param content   Mandatory diary body text
     * @param mood      Emotional state (Happy, Sad, Excited, Angry, Neutral)
     * @param entryDate Calendar date of the diary entry
     * @return Saved DiaryEntry with generated ID
     * @throws IllegalArgumentException if validation fails
     */
    public DiaryEntry createEntry(String title, String content, String mood, LocalDate entryDate) {
        validateTitle(title);
        validateContent(content);
        String normalizedMood = normalizeMood(mood);
        validateDate(entryDate);

        DiaryEntry entry = new DiaryEntry(title.trim(), content.trim(), normalizedMood, entryDate);
        diaryEntryDAO.save(entry);
        return entry;
    }

    public DiaryEntry createEntry(Long userId, String title, String content, String mood, LocalDate entryDate) {
        validateUserId(userId);
        validateTitle(title);
        validateContent(content);
        String normalizedMood = normalizeMood(mood);
        validateDate(entryDate);

        User user = new UserDAO().findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        DiaryEntry entry = new DiaryEntry(user, title.trim(), content.trim(), normalizedMood, entryDate);
        diaryEntryDAO.save(entry);
        return entry;
    }

    /**
     * Retrieves an entry by its ID.
     *
     * @param id Primary key ID
     * @return DiaryEntry if found, or null
     * @throws IllegalArgumentException if ID is null or non-positive
     */
    public DiaryEntry getEntryById(Long id) {
        validateId(id);
        return diaryEntryDAO.findById(id);
    }

    /**
     * Retrieves all diary entries sorted by date descending.
     *
     * @return List of DiaryEntry records
     */
    public List<DiaryEntry> getAllEntries() {
        return diaryEntryDAO.findAll();
    }

    /**
     * Updates an existing diary entry.
     *
     * @param id          Unique ID of the entry to update
     * @param newTitle    New title (cannot be blank)
     * @param newContent  New content (cannot be blank)
     * @param newMood     New mood
     * @param newDate     New entry date
     * @return The updated DiaryEntry
     * @throws IllegalArgumentException if validation fails or entry not found
     */
    public DiaryEntry updateEntry(Long id, String newTitle, String newContent, String newMood, LocalDate newDate) {
        validateId(id);

        DiaryEntry existingEntry = diaryEntryDAO.findById(id);
        if (existingEntry == null) {
            throw new IllegalArgumentException("Diary entry with ID #" + id + " does not exist.");
        }

        validateTitle(newTitle);
        validateContent(newContent);
        String normalizedMood = normalizeMood(newMood);
        validateDate(newDate);

        existingEntry.setTitle(newTitle.trim());
        existingEntry.setContent(newContent.trim());
        existingEntry.setMood(normalizedMood);
        existingEntry.setEntryDate(newDate);

        diaryEntryDAO.update(existingEntry);
        return existingEntry;
    }

    public DiaryEntry updateEntry(Long userId, Long id, String newTitle, String newContent, String newMood, LocalDate newDate) {
        validateUserId(userId);
        DiaryEntry existingEntry = diaryEntryDAO.findById(id);
        if (existingEntry == null || !existingEntry.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You are not allowed to edit this diary entry.");
        }
        return updateEntry(id, newTitle, newContent, newMood, newDate);
    }

    /**
     * Deletes an entry by ID.
     *
     * @param id Unique ID of the entry to delete
     * @return true if deleted, false if not found
     * @throws IllegalArgumentException if ID is null or non-positive
     */
    public boolean deleteEntry(Long id) {
        validateId(id);
        return diaryEntryDAO.delete(id);
    }

    /**
     * Searches entries containing the keyword in the title.
     *
     * @param keyword Search term
     * @return List of matching DiaryEntry records
     * @throws IllegalArgumentException if keyword is blank
     */
    public List<DiaryEntry> searchByTitle(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        return diaryEntryDAO.searchByTitle(keyword.trim());
    }

    public List<DiaryEntry> searchByTitle(Long userId, String keyword) {
        validateUserId(userId);
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        return diaryEntryDAO.searchByTitle(userId, keyword.trim());
    }

    /**
     * Filters entries by mood.
     *
     * @param mood Mood string
     * @return List of matching DiaryEntry records
     * @throws IllegalArgumentException if mood is invalid
     */
    public List<DiaryEntry> filterByMood(String mood) {
        String normalizedMood = normalizeMood(mood);
        return diaryEntryDAO.findByMood(normalizedMood);
    }

    /**
     * Retrieves entries within a date range.
     *
     * @param startDate Starting date (inclusive)
     * @param endDate   Ending date (inclusive)
     * @return List of matching DiaryEntry records
     * @throws IllegalArgumentException if dates are null or start date is after end date
     */
    public List<DiaryEntry> getEntriesByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and End date must not be null.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date (" + startDate + ") cannot be after End date (" + endDate + ").");
        }
        return diaryEntryDAO.findByDateRange(startDate, endDate);
    }

    /**
     * Retrieves the total count of diary entries.
     *
     * @return total entry count
     */
    public long getTotalEntryCount() {
        return diaryEntryDAO.count();
    }

    public List<DiaryEntry> getEntriesByUser(Long userId) {
        validateUserId(userId);
        return diaryEntryDAO.findByUser(userId);
    }

    public long getTotalEntryCountByUser(Long userId) {
        validateUserId(userId);
        return diaryEntryDAO.countByUser(userId);
    }

    public long getEntriesCreatedToday(Long userId) {
        validateUserId(userId);
        return diaryEntryDAO.countTodayByUser(userId);
    }

    public List<DiaryEntry> getRecentEntries(Long userId, int limit) {
        validateUserId(userId);
        return diaryEntryDAO.findRecentByUser(userId, limit);
    }

    public Map<String, Long> getMoodSummary(Long userId) {
        validateUserId(userId);
        return diaryEntryDAO.getMoodSummary(userId);
    }

    // ==========================================
    // Validation Helper Methods
    // ==========================================

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Entry ID must be a positive integer greater than zero.");
        }
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("User ID must be a positive integer greater than zero.");
        }
    }

    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title is mandatory and cannot be blank.");
        }
        if (title.trim().length() > 150) {
            throw new IllegalArgumentException("Title cannot exceed 150 characters (current: " + title.trim().length() + ").");
        }
    }

    private void validateContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Diary content is mandatory and cannot be empty.");
        }
    }

    private void validateDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Entry date is mandatory.");
        }
    }

    /**
     * Normalizes and validates mood input to standard casing (e.g. 'happy' -> 'Happy').
     * If user enters an unlisted mood, defaults or validates.
     *
     * @param mood Input mood string
     * @return Standardized mood string
     */
    public String normalizeMood(String mood) {
        if (mood == null || mood.trim().isEmpty()) {
            return "Neutral";
        }
        String trimmed = mood.trim();
        for (String allowed : ALLOWED_MOODS) {
            if (allowed.equalsIgnoreCase(trimmed)) {
                return allowed;
            }
        }
        throw new IllegalArgumentException("Invalid mood '" + mood + "'. Allowed moods are: " + ALLOWED_MOODS);
    }

    /**
     * Checks if a mood string is valid.
     *
     * @param mood Mood to check
     * @return true if valid, false otherwise
     */
    public boolean isValidMood(String mood) {
        if (mood == null || mood.trim().isEmpty()) return false;
        for (String allowed : ALLOWED_MOODS) {
            if (allowed.equalsIgnoreCase(mood.trim())) {
                return true;
            }
        }
        return false;
    }
}
