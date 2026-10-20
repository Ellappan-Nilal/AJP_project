package com.daily_diary;

import com.daily_diary.dao.DiaryEntryDAO;
import com.daily_diary.entity.DiaryEntry;
import com.daily_diary.service.DiaryEntryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DiaryEntryService validation and business logic.
 * Uses a mock/in-memory test stub for DiaryEntryDAO to test business rules independently of MySQL.
 */
public class DiaryEntryServiceTest {

    private DiaryEntryService diaryService;
    private MockDiaryEntryDAO mockDAO;

    // In-memory DAO fake implementation for isolated unit testing
    static class MockDiaryEntryDAO extends DiaryEntryDAO {
        private final List<DiaryEntry> storage = new ArrayList<>();
        private long idCounter = 1L;

        @Override
        public void save(DiaryEntry entry) {
            entry.setId(idCounter++);
            storage.add(entry);
        }

        @Override
        public DiaryEntry findById(Long id) {
            return storage.stream()
                    .filter(e -> e.getId().equals(id))
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public void update(DiaryEntry entry) {
            // Updated in memory
        }

        @Override
        public boolean delete(Long id) {
            return storage.removeIf(e -> e.getId().equals(id));
        }

        @Override
        public List<DiaryEntry> findAll() {
            return new ArrayList<>(storage);
        }

        @Override
        public List<DiaryEntry> searchByTitle(String keyword) {
            return storage.stream()
                    .filter(e -> e.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                    .toList();
        }

        @Override
        public List<DiaryEntry> findByMood(String mood) {
            return storage.stream()
                    .filter(e -> e.getMood().equalsIgnoreCase(mood))
                    .toList();
        }

        @Override
        public List<DiaryEntry> findByDateRange(LocalDate start, LocalDate end) {
            return storage.stream()
                    .filter(e -> (e.getEntryDate().isEqual(start) || e.getEntryDate().isAfter(start)) &&
                                 (e.getEntryDate().isEqual(end) || e.getEntryDate().isBefore(end)))
                    .toList();
        }

        @Override
        public long count() {
            return storage.size();
        }
    }

    @BeforeEach
    void setUp() {
        mockDAO = new MockDiaryEntryDAO();
        diaryService = new DiaryEntryService(mockDAO);
    }

    @Test
    @DisplayName("Should successfully create a valid diary entry")
    void testCreateValidEntry() {
        DiaryEntry entry = diaryService.createEntry("My First Day", "Today was awesome!", "Happy", LocalDate.now());
        assertNotNull(entry);
        assertNotNull(entry.getId());
        assertEquals("My First Day", entry.getTitle());
        assertEquals("Happy", entry.getMood());
    }

    @Test
    @DisplayName("Should reject blank title with IllegalArgumentException")
    void testRejectEmptyTitle() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                diaryService.createEntry("   ", "Valid Content", "Neutral", LocalDate.now()));
        assertTrue(ex.getMessage().contains("Title is mandatory"));
    }

    @Test
    @DisplayName("Should reject empty content with IllegalArgumentException")
    void testRejectEmptyContent() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                diaryService.createEntry("Valid Title", "   ", "Neutral", LocalDate.now()));
        assertTrue(ex.getMessage().contains("content is mandatory"));
    }

    @Test
    @DisplayName("Should reject invalid mood string")
    void testRejectInvalidMood() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                diaryService.createEntry("Valid Title", "Valid Content", "SuperDuper", LocalDate.now()));
        assertTrue(ex.getMessage().contains("Invalid mood"));
    }

    @Test
    @DisplayName("Should normalize lowercase mood string (e.g. 'excited' -> 'Excited')")
    void testNormalizeMood() {
        DiaryEntry entry = diaryService.createEntry("Exam Passed", "Passed my exam with 95%!", "excited", LocalDate.now());
        assertEquals("Excited", entry.getMood());
    }

    @Test
    @DisplayName("Should reject invalid date range where start is after end")
    void testRejectInvalidDateRange() {
        LocalDate start = LocalDate.of(2026, 10, 20);
        LocalDate end = LocalDate.of(2026, 10, 10);
        assertThrows(IllegalArgumentException.class, () -> diaryService.getEntriesByDateRange(start, end));
    }

    @Test
    @DisplayName("Should find entry by ID and return null for nonexistent ID")
    void testFindByIdAndNonexistent() {
        DiaryEntry created = diaryService.createEntry("A Note", "Body note", "Neutral", LocalDate.now());
        DiaryEntry found = diaryService.getEntryById(created.getId());
        assertNotNull(found);
        assertEquals("A Note", found.getTitle());

        DiaryEntry notFound = diaryService.getEntryById(9999L);
        assertNull(notFound);
    }

    @Test
    @DisplayName("Should search entries by title keyword")
    void testSearchByTitleKeyword() {
        diaryService.createEntry("Learning Hibernate", "Learned session and entities", "Happy", LocalDate.now());
        diaryService.createEntry("Grocery Shopping", "Bought vegetables and milk", "Neutral", LocalDate.now());

        List<DiaryEntry> results = diaryService.searchByTitle("Hibernate");
        assertEquals(1, results.size());
        assertEquals("Learning Hibernate", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should delete entry and confirm deletion")
    void testDeleteEntry() {
        DiaryEntry entry = diaryService.createEntry("To be deleted", "Delete me please", "Sad", LocalDate.now());
        long initialCount = diaryService.getTotalEntryCount();

        boolean deleted = diaryService.deleteEntry(entry.getId());
        assertTrue(deleted);
        assertEquals(initialCount - 1, diaryService.getTotalEntryCount());
        assertNull(diaryService.getEntryById(entry.getId()));
    }
}
