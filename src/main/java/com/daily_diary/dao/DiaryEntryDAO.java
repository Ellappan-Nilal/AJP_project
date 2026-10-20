package com.daily_diary.dao;

import com.daily_diary.entity.DiaryEntry;
import com.daily_diary.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.List;

/**
 * DiaryEntryDAO manages all CRUD and HQL search operations for DiaryEntry.
 *
 * Implements best practices:
 * - try-with-resources for automatic Session closing
 * - Explicit Transaction demarcation (begin, commit, rollback on failure)
 * - Hibernate 6 standard methods (persist, get, merge, remove)
 * - Parameterized HQL queries to eliminate SQL/HQL injection risks
 */
public class DiaryEntryDAO {

    /**
     * Persists a new diary entry into the database.
     *
     * @param entry DiaryEntry entity in transient state
     */
    public void save(DiaryEntry entry) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            if (entry.getUser() == null) {
                com.daily_diary.entity.User defaultUser = session.get(com.daily_diary.entity.User.class, 1L);
                if (defaultUser != null) {
                    entry.setUser(defaultUser);
                }
            }
            if (entry.getCreatedAt() == null) {
                entry.setCreatedAt(java.time.LocalDateTime.now());
            }
            entry.setUpdatedAt(entry.getCreatedAt());
            session.persist(entry);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to save diary entry: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves an entry by its primary key ID.
     *
     * @param id Unique ID of the entry
     * @return DiaryEntry if found, or null if not found
     */
    public DiaryEntry findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(DiaryEntry.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to find diary entry by ID: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing diary entry in the database.
     *
     * @param entry DiaryEntry entity with modified fields
     */
    public void update(DiaryEntry entry) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            entry.setUpdatedAt(java.time.LocalDateTime.now());
            session.merge(entry);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to update diary entry: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a diary entry by ID.
     *
     * @param id Unique ID of the entry to delete
     * @return true if entry existed and was deleted, false if entry was not found
     */
    public boolean delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            DiaryEntry entry = session.get(DiaryEntry.class, id);
            if (entry != null) {
                session.remove(entry);
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to delete diary entry: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all diary entries ordered by date in descending order (newest first).
     *
     * @return List of all DiaryEntry records
     */
    public List<DiaryEntry> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM DiaryEntry e ORDER BY e.entryDate DESC, e.id DESC";
            return session.createQuery(hql, DiaryEntry.class).getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve all diary entries: " + e.getMessage(), e);
        }
    }

    /**
     * Searches diary entries whose title contains the given keyword (case-insensitive).
     *
     * @param keyword Substring to search within title
     * @return List of matching DiaryEntry records
     */
    public List<DiaryEntry> searchByTitle(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM DiaryEntry e WHERE LOWER(e.title) LIKE :keyword ORDER BY e.entryDate DESC, e.id DESC";
            return session.createQuery(hql, DiaryEntry.class)
                    .setParameter("keyword", "%" + keyword.trim().toLowerCase() + "%")
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to search diary entries by title: " + e.getMessage(), e);
        }
    }

    public List<DiaryEntry> searchByTitle(Long userId, String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM DiaryEntry e WHERE e.user.id = :userId AND LOWER(e.title) LIKE :keyword ORDER BY e.entryDate DESC, e.id DESC";
            return session.createQuery(hql, DiaryEntry.class)
                    .setParameter("userId", userId)
                    .setParameter("keyword", "%" + keyword.trim().toLowerCase() + "%")
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to search diary entries by title for user: " + e.getMessage(), e);
        }
    }

    /**
     * Filters diary entries by mood (case-insensitive).
     *
     * @param mood Mood filter string (e.g. Happy, Sad, Excited, Angry, Neutral)
     * @return List of matching DiaryEntry records
     */
    public List<DiaryEntry> findByMood(String mood) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM DiaryEntry e WHERE LOWER(e.mood) = :mood ORDER BY e.entryDate DESC, e.id DESC";
            return session.createQuery(hql, DiaryEntry.class)
                    .setParameter("mood", mood.trim().toLowerCase())
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to filter diary entries by mood: " + e.getMessage(), e);
        }
    }

    public List<DiaryEntry> findByUser(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM DiaryEntry e WHERE e.user.id = :userId ORDER BY e.entryDate DESC, e.id DESC";
            return session.createQuery(hql, DiaryEntry.class)
                    .setParameter("userId", userId)
                    .getResultList();
        }
    }

    /**
     * Retrieves diary entries within a specified date range (inclusive).
     *
     * @param startDate Beginning date
     * @param endDate   Ending date
     * @return List of matching DiaryEntry records
     */
    public List<DiaryEntry> findByDateRange(LocalDate startDate, LocalDate endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM DiaryEntry e WHERE e.entryDate BETWEEN :startDate AND :endDate ORDER BY e.entryDate DESC, e.id DESC";
            return session.createQuery(hql, DiaryEntry.class)
                    .setParameter("startDate", startDate)
                    .setParameter("endDate", endDate)
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve diary entries by date range: " + e.getMessage(), e);
        }
    }

    /**
     * Computes the total count of diary entries in the database.
     *
     * @return total count of entries
     */
    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(e) FROM DiaryEntry e";
            Long result = session.createQuery(hql, Long.class).getSingleResult();
            return (result != null) ? result : 0L;
        } catch (Exception e) {
            throw new RuntimeException("Failed to count diary entries: " + e.getMessage(), e);
        }
    }

    public long countByUser(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(e) FROM DiaryEntry e WHERE e.user.id = :userId";
            Long result = session.createQuery(hql, Long.class)
                    .setParameter("userId", userId)
                    .getSingleResult();
            return result != null ? result : 0L;
        }
    }

    public long countTodayByUser(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(e) FROM DiaryEntry e WHERE e.user.id = :userId AND e.entryDate = :today";
            Long result = session.createQuery(hql, Long.class)
                    .setParameter("userId", userId)
                    .setParameter("today", java.time.LocalDate.now())
                    .getSingleResult();
            return result != null ? result : 0L;
        }
    }

    public List<DiaryEntry> findRecentByUser(Long userId, int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM DiaryEntry e WHERE e.user.id = :userId ORDER BY e.entryDate DESC, e.id DESC";
            return session.createQuery(hql, DiaryEntry.class)
                    .setParameter("userId", userId)
                    .setMaxResults(limit)
                    .getResultList();
        }
    }

    public java.util.Map<String, Long> getMoodSummary(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT e.mood, COUNT(e) FROM DiaryEntry e WHERE e.user.id = :userId GROUP BY e.mood";
            java.util.List<Object[]> rows = session.createQuery(hql, Object[].class)
                    .setParameter("userId", userId)
                    .getResultList();
            java.util.Map<String, Long> summary = new java.util.HashMap<>();
            for (Object[] row : rows) {
                summary.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
            }
            return summary;
        }
    }
}
