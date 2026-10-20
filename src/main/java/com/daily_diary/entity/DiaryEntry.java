package com.daily_diary.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * DiaryEntry represents a personal diary record in the DailyDiary application.
 * Mapped to the 'diary_entries' table in MySQL database.
 * 
 * Uses Jakarta Persistence annotations compatible with Hibernate 6.6+.
 */
@Entity
@Table(name = "diary_entries")
public class DiaryEntry {

    /**
     * Unique identifier for each diary entry.
     * Auto-generated using MySQL AUTO_INCREMENT.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Title or headline of the diary entry (mandatory).
     * Maximum length: 150 characters.
     */
    @Column(name = "title", nullable = false, length = 150)
    private String title;

    /**
     * Detailed personal thoughts/content of the entry (mandatory).
     * Mapped as TEXT to allow long entries.
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * Emotional mood associated with this entry.
     * e.g., Happy, Sad, Excited, Angry, Neutral.
     */
    @Column(name = "mood", length = 30)
    private String mood;

    /**
     * The calendar date of the diary entry.
     * Mapped to SQL DATE.
     */
    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Default no-argument constructor required by Hibernate ORM.
     */
    public DiaryEntry() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Parameterized constructor without ID (used when creating new entries before persistence).
     *
     * @param title     Title of the diary entry
     * @param content   Content/body of the diary entry
     * @param mood      Emotional state (Happy, Sad, Excited, Angry, Neutral)
     * @param entryDate Calendar date of the entry
     */
    public DiaryEntry(String title, String content, String mood, LocalDate entryDate) {
        this();
        this.title = title;
        this.content = content;
        this.mood = mood;
        this.entryDate = entryDate;
    }

    public DiaryEntry(User user, String title, String content, String mood, LocalDate entryDate) {
        this(title, content, mood, entryDate);
        this.user = user;
    }

    /**
     * Full constructor including ID (used for cloning or testing).
     *
     * @param id        Primary key ID
     * @param title     Title of the diary entry
     * @param content   Content of the diary entry
     * @param mood      Mood associated with the entry
     * @param entryDate Calendar date of the entry
     */
    public DiaryEntry(Long id, String title, String content, String mood, LocalDate entryDate) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.mood = mood;
        this.entryDate = entryDate;
    }

    // ==========================================
    // Getters and Setters
    // ==========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // ==========================================
    // equals, hashCode, and toString
    // ==========================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DiaryEntry that = (DiaryEntry) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "DiaryEntry{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", mood='" + mood + '\'' +
                ", entryDate=" + entryDate +
                '}';
    }

    /**
     * Formats the diary entry as an attractive card for console display.
     * 
     * @return Multi-line formatted string representing this entry.
     */
    public String toFormattedCard() {
        String formattedDate = (entryDate != null)
                ? entryDate.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy (EEEE)"))
                : "N/A";
        String moodDisplay = (mood != null && !mood.trim().isEmpty()) ? mood : "Neutral";
        
        StringBuilder sb = new StringBuilder();
        sb.append("+--------------------------------------------------------------------------------+\n");
        sb.append(String.format("| Entry ID: %-8d | Date: %-32s | Mood: %-15s |\n", id, formattedDate, moodDisplay));
        sb.append("+--------------------------------------------------------------------------------+\n");
        sb.append(String.format("| Title: %-71s |\n", title != null ? (title.length() > 70 ? title.substring(0, 67) + "..." : title) : "Untitled"));
        sb.append("+--------------------------------------------------------------------------------+\n");
        sb.append("| Content:                                                                       |\n");
        
        // Wrap content lines nicely
        if (content != null) {
            String[] lines = content.split("\\r?\\n");
            for (String rawLine : lines) {
                int start = 0;
                while (start < rawLine.length()) {
                    int end = Math.min(start + 76, rawLine.length());
                    sb.append(String.format("|   %-76s |\n", rawLine.substring(start, end)));
                    start = end;
                }
            }
        }
        sb.append("+--------------------------------------------------------------------------------+\n");
        return sb.toString();
    }
}
