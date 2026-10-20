# DailyDiary – Personal Digital Diary Management System
> **A beginner-friendly, console-based digital diary built with Core Java (Java 17), Hibernate ORM 6.6, Maven, and MySQL 8.**

---

## Table of Contents
1. [Project Overview](#1-project-overview)
2. [Technology Stack](#2-technology-stack)
3. [Architecture & Project Structure](#3-architecture--project-structure)
4. [Core Concepts Explained (with Tamil Analogies)](#4-core-concepts-explained-with-tamil-analogies)
   - [What is ORM & Hibernate?](#what-is-orm--hibernate)
   - [Hibernate Entity Lifecycle States](#hibernate-entity-lifecycle-states)
   - [Transaction Management](#transaction-management)
   - [Hibernate Dirty Checking](#hibernate-dirty-checking)
   - [HQL vs SQL & Parameterized Queries](#hql-vs-sql--parameterized-queries)
5. [Prerequisites & Environment Setup](#5-prerequisites--environment-setup)
6. [Database Setup (MySQL)](#6-database-setup-mysql)
7. [Step-by-Step Code Walkthrough](#7-step-by-step-code-walkthrough)
8. [How to Build and Run the Application](#8-how-to-build-and-run-the-application)
9. [Sample Console Outputs](#9-sample-console-outputs)
10. [Testing Scenarios & Test Suite](#10-testing-scenarios--test-suite)
11. [Troubleshooting & Common Errors](#11-troubleshooting--common-errors)
12. [Future Enhancements](#12-future-enhancements)

---

## 1. Project Overview

**DailyDiary** is a console-based personal digital diary application. It allows you to:
- Write and persist daily diary entries with emotional moods (Happy, Sad, Excited, Angry, Neutral).
- Browse your previous thoughts ordered chronologically (newest entries first).
- Look up memories by entry ID or search by keywords in the title.
- Filter reflections by mood or inspect entries within a specific date range.
- Safely update entries or delete memories with an explicit confirmation step.
- Ensure all entries are securely persisted in a MySQL relational database.

This project uses a clean **Layered Architecture** without external frameworks like Spring, making it ideal for mastering Core Java, Hibernate ORM internals, Maven build configurations, and JDBC concepts.

---

## 2. Technology Stack

| Component | Technology | Version | Description |
|---|---|---|---|
| **Language** | Java SE | 17 (LTS) | Modern Core Java features (`LocalDate`, records, try-with-resources) |
| **ORM Framework** | Hibernate ORM | 6.6.5.Final | Object-Relational Mapping with `jakarta.persistence` annotations |
| **Database** | MySQL Server | 8.0 / 8.4 | Relational database engine |
| **Database Driver** | MySQL Connector/J | 8.4.0 | Official Type-4 JDBC driver for MySQL |
| **Build Tool** | Apache Maven | 3.8+ | Dependency management and build automation |
| **Logging** | SLF4J Simple | 2.0.16 | Lightweight console logging configuration |
| **Unit Testing** | JUnit 5 Jupiter | 5.11.3 | Unit tests for service and validation rules |

---

## 3. Architecture & Project Structure

The project follows the standard **Layered Architecture Pattern**:

```
+-------------------------------------------------------------+
|                     Main (Console UI)                       |
|   Interactive menu, user prompts, input validation display  |
+-------------------------------------------------------------+
                              |
                              v
+-------------------------------------------------------------+
|                 DiaryEntryService (Business)                |
|      Mandatory checks, mood validation, date range logic    |
+-------------------------------------------------------------+
                              |
                              v
+-------------------------------------------------------------+
|                   DiaryEntryDAO (Data Access)               |
|      Hibernate Session, Transactions, HQL queries, CRUD     |
+-------------------------------------------------------------+
            |                                     |
            v                                     v
+-----------------------+             +-----------------------+
|   DiaryEntry Entity   |             |     HibernateUtil     |
|   Table & Column map  |             |  SessionFactory setup |
+-----------------------+             +-----------------------+
            \                                     /
             \                                   /
              v                                 v
   +--------------------------------------------------+
   |            MySQL Database (daily_diary)          |
   +--------------------------------------------------+
```

### Complete Folder Structure

```
DailyDiary/
├── pom.xml                                 # Maven dependencies and build plugin configurations
├── README.md                               # Project documentation and beginner tutorial
├── schema.sql                              # SQL schema and seed data script
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── daily_diary/
    │   │           ├── Main.java                   # Console menu and user interface
    │   │           ├── entity/
    │   │           │   └── DiaryEntry.java         # JPA entity mapped to 'diary_entries'
    │   │           ├── dao/
    │   │           │   └── DiaryEntryDAO.java       # Database CRUD and HQL queries
    │   │           ├── service/
    │   │           │   └── DiaryEntryService.java   # Validation and business rules
    │   │           └── util/
    │   │               └── HibernateUtil.java       # Singleton SessionFactory provider
    │   └── resources/
    │       ├── hibernate.cfg.xml           # Hibernate DB connection & dialect settings
    │       ├── simplelogger.properties     # SLF4J console log filtering
    │       └── schema.sql                  # Duplicate schema file for resource bundling
    └── test/
        └── java/
            └── com/
                └── daily_diary/
                    └── DiaryEntryServiceTest.java  # JUnit 5 test suite
```

---

## 4. Core Concepts Explained (with Tamil Analogies)

### What is ORM & Hibernate?
* **Plain English:** ORM (Object-Relational Mapping) is a bridge between object-oriented programming (Java classes and objects) and relational databases (SQL tables and rows). Instead of writing raw SQL strings (`INSERT INTO diary_entries...`), Hibernate allows you to interact with pure Java objects (`session.persist(diaryEntry)`).
* **தமிழ் விளக்கம்:** வழக்கமாக Java-வில் SQL Query-களை நாமே தட்டச்சு செய்து JDBC வழியே இயக்குவோம். ஆனால் ORM என்பது ஒரு மாயக் கண்ணாடி போன்றது. நமது Java Class-ஐ Database Table-ஆகவும், Java Object-ஐ Table-ன் ஒரு Row-ஆகவும் அதுவே தானாகப் பொருத்திக் கொள்ளும். நாம் `session.persist(entry)` என்று சொன்னால் போதும், Hibernate-ஏ பின்புலத்தில் சரியான `INSERT SQL` ஐ உருவாக்கி Database-ல் சேமித்துவிடும்.

---

### Hibernate Entity Lifecycle States

An entity object moves through 4 distinct states during its existence:

```
                  new DiaryEntry()
                         |
                         v
                  +--------------+
                  |  TRANSIENT   |  (In JVM memory only, no DB ID)
                  +--------------+
                         |
           session.persist() / session.get()
                         |
                         v
                  +--------------+
     +----------> |  PERSISTENT  | <----------+
     |            +--------------+            |
     |              |          |              |
     |  session.close()     session.remove()  | session.merge()
     |              |          |              |
     |              v          v              |
     |     +------------+  +-----------+      |
     |     |  DETACHED  |  |  REMOVED  |      |
     |     +------------+  +-----------+      |
     +-----------+               |            |
                                 v            |
                          Database DELETE     |
```

1. **Transient (புதியது / தற்காலிகமானது):**
   - Created using `new DiaryEntry(...)`.
   - It only lives in JVM memory. It has no database primary key ID and is NOT associated with any Hibernate Session.
2. **Persistent (கண்காணிக்கப்படும் நிலை):**
   - Associated with an active Hibernate `Session` and has a database ID.
   - Any modification made to its getter/setter fields will be automatically synchronized with the database when the transaction commits (Dirty Checking).
3. **Detached (தொடர்பு துண்டிக்கப்பட்டது):**
   - The entity has an ID and corresponds to a database row, but its Hibernate `Session` has been closed (`session.close()`). Changes to this object won't automatically sync to the database unless reattached using `session.merge()`.
4. **Removed (நீக்கப்பட்ட நிலை):**
   - Marked for deletion via `session.remove(entry)`. The row will be removed from the database table upon transaction commit.

---

### Transaction Management

* **What is a Transaction?**
  A transaction is a single atomic unit of work following **ACID** (Atomicity, Consistency, Isolation, Durability) principles. Either all operations succeed together, or if any error occurs, all changes are discarded.
* **In DailyDiary:**
  ```java
  Transaction transaction = null;
  try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      transaction = session.beginTransaction(); // தொடக்கம்
      session.persist(entry);
      transaction.commit(); // வெற்றி: Database-ல் நிரந்தரமாகப் பதிவாகும்
  } catch (Exception e) {
      if (transaction != null && transaction.isActive()) {
          transaction.rollback(); // தோல்வி: செய்த மாற்றங்கள் அனைத்தும் ரத்து செய்யப்படும்
      }
      throw e;
  }
  ```
* **தமிழ் விளக்கம்:** வங்கி பணப்பரிவர்த்தனை போன்றது. உங்கள் கணக்கிலிருந்து பணம் எடுக்கப்பட்டு, அடுத்தவர் கணக்கில் சேரும் வரை அது ஒரு முழுமையான செயல் (Transaction). இடையில் மின்சாரம் போனாலோ பிழை வந்தாலோ `rollback()` செய்யப்பட்டு பணம் திரும்ப உங்கள் கணக்கிற்கே வந்துவிடும்.

---

### Hibernate Dirty Checking

* **What is Dirty Checking?**
  When an entity is in the **Persistent** state, Hibernate tracks its initial state in an internal snapshot. If you change a property using `entry.setTitle("New Title")`, Hibernate detects that the object has become "dirty" (modified). During transaction `commit()`, Hibernate **automatically generates and executes an `UPDATE` SQL statement** without you having to explicitly call `session.update()`.
* **தமிழ் விளக்கம்:** நீங்கள் ஒரு DiaryEntry-ஐ `session.get()` மூலம் எடுத்தால், அது Hibernate-ன் நேரடி கண்காணிப்பில் இருக்கும். நீங்கள் அதன் தலைப்பை மாற்றினாலே போதும், Transaction முடியும் போது Hibernate "ஆஹா! இந்த Object-ல் மாற்றம் ஏற்பட்டுள்ளது" என்பதைக் கண்டறிந்து (Dirty Checking), தானாகவே SQL `UPDATE` அனுப்பிவிடும்.

---

### HQL vs SQL & Parameterized Queries

* **SQL (Structured Query Language):**
  Works on database tables and column names:
  `SELECT * FROM diary_entries WHERE title LIKE '%work%';`
* **HQL (Hibernate Query Language):**
  Works on Java entity classes and property names:
  `FROM DiaryEntry e WHERE LOWER(e.title) LIKE :keyword`
* **Why Parameterized Queries?**
  Notice the `:keyword` placeholder. We bind values safely:
  ```java
  query.setParameter("keyword", "%" + userInput + "%");
  ```
  This guarantees protection against **SQL Injection Attacks**, as user input is treated strictly as literal data, never as executable SQL commands.

---

## 5. Prerequisites & Environment Setup

Before running the application, make sure you have installed:

1. **Java Development Kit (JDK 17 or higher)**
   Verify in your terminal:
   ```bash
   java -version
   javac -version
   ```
2. **Apache Maven (3.8 or higher)**
   Verify in your terminal:
   ```bash
   mvn -version
   ```
3. **MySQL Server 8.x**
   Ensure MySQL service is running on default port `3306`.
   ```bash
   mysql -u root -p
   ```

---

## 6. Database Setup (MySQL)

Open your MySQL command line client, MySQL Workbench, or your favorite database GUI, and execute the following SQL commands:

```sql
-- 1. Create the database
CREATE DATABASE IF NOT EXISTS daily_diary
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 2. Select the database
USE daily_diary;

-- 3. Create the table (Optional: Hibernate hbm2ddl.auto='update' can do this automatically)
CREATE TABLE IF NOT EXISTS diary_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    mood VARCHAR(30) DEFAULT 'Neutral',
    entry_date DATE NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Insert optional sample data
INSERT INTO diary_entries (title, content, mood, entry_date) VALUES
('First Day at Work', 'Started my new job today as a software engineer. The team was super welcoming and I configured my development environment!', 'Excited', '2026-10-15'),
('Rainy Evening Reflections', 'It poured heavily this evening. Sat by the balcony, sipping filter coffee and reading a novel on design patterns.', 'Neutral', '2026-10-16'),
('Completed Hibernate Module', 'Finally mastered Hibernate ORM SessionFactory, Entity lifecycle, and HQL queries today! Feeling accomplished.', 'Happy', '2026-10-18');
```

> **Note on Database Password:**
> Check `src/main/resources/hibernate.cfg.xml` and ensure `hibernate.connection.password` matches your local MySQL root password (e.g. `root`, `admin`, or `password`).
> Alternatively, you can set an environment variable `DB_PASSWORD=your_password` without changing any files!

---

## 7. Step-by-Step Code Walkthrough

### Step 1: Maven Configuration (`pom.xml`)
Defines Java 17 compilation target, Hibernate 6.6.5.Final, MySQL Connector/J 8.4.0, SLF4J, and the `exec-maven-plugin` to run `com.daily_diary.Main` with a single command.

### Step 2: Hibernate Configuration (`src/main/resources/hibernate.cfg.xml`)
Configures the MySQL JDBC Driver, JDBC URL (`jdbc:mysql://localhost:3306/daily_diary`), credentials, MySQL Dialect (`org.hibernate.dialect.MySQLDialect`), schema auto-update (`update`), and registers `com.daily_diary.entity.DiaryEntry`.

### Step 3: Entity Mapping (`DiaryEntry.java`)
Represents the Java class mapped to the `diary_entries` table.
- `@Id` and `@GeneratedValue(strategy = GenerationType.IDENTITY)`: Auto-increment primary key.
- `@Column(name = "content", columnDefinition = "TEXT")`: Allows lengthy diary entries.
- `toFormattedCard()`: Formats diary entries into readable text cards with borders.

### Step 4: Singleton SessionFactory (`HibernateUtil.java`)
Builds a single `SessionFactory` using Hibernate 6 `StandardServiceRegistryBuilder`.
- Includes support for reading database credentials from environment variables (`DB_URL`, `DB_USER`, `DB_PASSWORD`).
- Includes a `shutdown()` method to cleanly close connection pools when quitting the program.

### Step 5: Data Access Object (`DiaryEntryDAO.java`)
Manages database operations with transactions and try-with-resources:
- `save(entry)`: calls `session.persist(entry)`.
- `findById(id)`: calls `session.get(DiaryEntry.class, id)`.
- `update(entry)`: calls `session.merge(entry)`.
- `delete(id)`: finds entry and calls `session.remove(entry)`.
- `findAll()`: parameterized HQL `FROM DiaryEntry e ORDER BY e.entryDate DESC, e.id DESC`.
- `searchByTitle(keyword)`: parameterized HQL using `LOWER(e.title) LIKE :keyword`.
- `findByMood(mood)`: parameterized HQL filtering by mood.
- `findByDateRange(start, end)`: parameterized HQL using `BETWEEN :startDate AND :endDate`.
- `count()`: HQL `SELECT COUNT(e) FROM DiaryEntry e`.

### Step 6: Service Layer (`DiaryEntryService.java`)
Enforces all business validation rules before touching the database:
- Validates title is not blank and does not exceed 150 characters.
- Validates content is not blank.
- Normalizes mood input to standard values (`Happy`, `Sad`, `Excited`, `Angry`, `Neutral`).
- Validates start date is not after end date for range queries.

### Step 7: Console User Interface (`Main.java`)
Presents a clear 1-10 interactive menu, handles multi-line content input (until `/done`), validates date inputs, confirms entry deletion with `(y/n)`, and cleanly shuts down Hibernate on exit.

---

## 8. How to Build and Run the Application

### Option A: Using Maven Command Line (Recommended)

1. Open your terminal or Command Prompt in the project folder:
   ```bash
   cd e:\Profile\AJP_project
   ```

2. Compile the project:
   ```bash
   mvn clean compile
   ```

3. Run the application:
   ```bash
   mvn exec:java
   ```

4. Run the unit test suite:
   ```bash
   mvn test
   ```

### Option B: Using IntelliJ IDEA

1. Open IntelliJ IDEA -> **File** -> **Open...**
2. Select the `AJP_project` folder (IntelliJ will automatically detect `pom.xml`).
3. Wait for Maven to sync dependencies.
4. Navigate to `src/main/java/com/daily_diary/Main.java`.
5. Right-click `Main.java` and select **Run 'Main.main()'**.

---

## 9. Sample Console Outputs

### Welcome Banner & Main Menu
```text
====================================================================
       * * *  DAILYDIARY - PERSONAL DIGITAL DIARY SYSTEM  * * *     
       Capture your daily thoughts, reflections, and emotions       
====================================================================
--------------------------------------------------------------------
                         MAIN MENU                                  
--------------------------------------------------------------------
  [1] Add New Diary Entry
  [2] View All Diary Entries (Newest first)
  [3] View Diary Entry by ID
  [4] Update Diary Entry
  [5] Delete Diary Entry
  [6] Search Entries by Title Keyword
  [7] Filter Entries by Mood
  [8] View Entries by Date Range
  [9] View Total Number of Entries
  [10] Exit Application
--------------------------------------------------------------------
Enter your choice (1-10): 
```

### Scenario 1: Add New Diary Entry
```text
Enter your choice (1-10): 1

>>> [1] ADD NEW DIARY ENTRY
--------------------------------------------------
Enter diary title: Completed Hibernate Project
Enter content (Type your text below. Enter '/done' on a new line when finished):
Today I built DailyDiary from scratch using Hibernate ORM and Java 17.
Mastered SessionFactory, Dirty checking, and HQL!
/done
Select Mood:
  1. Happy
  2. Sad
  3. Excited
  4. Angry
  5. Neutral
Enter choice (1-5) [Press ENTER for Neutral]: 3
Enter entry date (YYYY-MM-DD) [Press ENTER for today]: 

[✓] Diary entry saved successfully with ID: #4!
+--------------------------------------------------------------------------------+
| Entry ID: 4        | Date: 19-Oct-2026 (Monday)             | Mood: Excited         |
+--------------------------------------------------------------------------------+
| Title: Completed Hibernate Project                                             |
+--------------------------------------------------------------------------------+
| Content:                                                                       |
|   Today I built DailyDiary from scratch using Hibernate ORM and Java 17.       |
|   Mastered SessionFactory, Dirty checking, and HQL!                            |
+--------------------------------------------------------------------------------+
```

### Scenario 2: View All Diary Entries
```text
Enter your choice (1-10): 2

>>> [2] ALL DIARY ENTRIES (Latest First)
--------------------------------------------------
Found 4 entry/entries:

+--------------------------------------------------------------------------------+
| Entry ID: 4        | Date: 19-Oct-2026 (Monday)             | Mood: Excited         |
+--------------------------------------------------------------------------------+
| Title: Completed Hibernate Project                                             |
+--------------------------------------------------------------------------------+
| Content:                                                                       |
|   Today I built DailyDiary from scratch using Hibernate ORM and Java 17.       |
|   Mastered SessionFactory, Dirty checking, and HQL!                            |
+--------------------------------------------------------------------------------+

+--------------------------------------------------------------------------------+
| Entry ID: 3        | Date: 18-Oct-2026 (Sunday)             | Mood: Happy           |
+--------------------------------------------------------------------------------+
| Title: Completed Hibernate Module                                              |
+--------------------------------------------------------------------------------+
| Content:                                                                       |
|   Finally mastered Hibernate ORM SessionFactory, Entity lifecycle, and HQL     |
|   queries today! Feeling accomplished.                                         |
+--------------------------------------------------------------------------------+
```

### Scenario 3: Delete with Confirmation
```text
Enter your choice (1-10): 5

>>> [5] DELETE DIARY ENTRY
--------------------------------------------------
Enter entry ID to delete: 2

Entry to be deleted:
+--------------------------------------------------------------------------------+
| Entry ID: 2        | Date: 16-Oct-2026 (Friday)             | Mood: Neutral         |
+--------------------------------------------------------------------------------+
| Title: Rainy Evening Reflections                                               |
+--------------------------------------------------------------------------------+
| Content:                                                                       |
|   It poured heavily this evening. Sat by the balcony, sipping filter coffee... |
+--------------------------------------------------------------------------------+

[?] Are you sure you want to permanently delete entry #2? (y/N): y
[✓] Diary entry #2 has been successfully deleted.
```

### Scenario 4: Search Entries by Title Keyword
```text
Enter your choice (1-10): 6

>>> [6] SEARCH ENTRIES BY TITLE KEYWORD
--------------------------------------------------
Enter title keyword to search: hibernate

Found 2 matching entry/entries:

+--------------------------------------------------------------------------------+
| Entry ID: 4        | Date: 19-Oct-2026 (Monday)             | Mood: Excited         |
+--------------------------------------------------------------------------------+
| Title: Completed Hibernate Project                                             |
...
```

---

## 10. Testing Scenarios & Test Suite

The project includes automated unit tests in `src/test/java/com/daily_diary/DiaryEntryServiceTest.java`. Run them anytime via:
```bash
mvn test
```

| # | Test Scenario | Input Action | Expected Behavior |
|---|---|---|---|
| 1 | **Create Valid Entry** | Title: "My Trip", Content: "Travel notes", Mood: "Happy", Date: Today | Saved successfully with generated primary key ID. |
| 2 | **Reject Empty Title** | Title: `""` or `"   "` | Rejected with validation message: *"Title is mandatory and cannot be blank."* |
| 3 | **Reject Empty Content** | Content: `""` or `"   "` | Rejected with validation message: *"Diary content is mandatory and cannot be empty."* |
| 4 | **View All Entries** | Select option `2` | Lists all entries in descending chronological order. |
| 5 | **Find Existing ID** | Provide valid existing ID | Displays formatted card for that entry. |
| 6 | **Handle Nonexistent ID** | Provide ID `99999` | Displays: *"No diary entry found with ID #99999."* |
| 7 | **Update Existing Entry** | Select option `4`, provide new title & mood | Updates entry in MySQL; dirty checking synchronizes changes. |
| 8 | **Delete with Confirmation** | Select option `5`, confirm with `'y'` | Entry is deleted. Subsequent lookup confirms entry no longer exists. |
| 9 | **Delete Cancelled** | Select option `5`, decline with `'n'` | Deletion aborted; data remains untouched. |
| 10 | **Keyword Search** | Search for `"hibernate"` | Returns all entries with "hibernate" in title (case-insensitive). |
| 11 | **Invalid Date Format** | Enter `"20-10-2026"` instead of `YYYY-MM-DD` | Console prompts user to retry with valid `YYYY-MM-DD` format. |
| 12 | **Data Persistence** | Exit application (`10`), reopen application (`mvn exec:java`) | All previously saved diary entries persist intact in MySQL. |

---

## 11. Troubleshooting & Common Errors

| Error Message | Root Cause | Solution |
|---|---|---|
| `CommunicationsLinkException: Communications link failure` | MySQL Server is stopped or not running on port 3306. | Start MySQL service in Windows Services (`services.msc`) or run `net start mysql`. |
| `Access denied for user 'root'@'localhost' (using password: YES)` | Incorrect MySQL password configured. | Update the password in `src/main/resources/hibernate.cfg.xml` or set environment variable `DB_PASSWORD`. |
| `Unknown database 'daily_diary'` | The database has not been created yet in MySQL. | Open MySQL terminal and execute `CREATE DATABASE daily_diary;`. |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Maven dependency for MySQL connector was not downloaded. | Run `mvn clean install` to force Maven to download the dependency. |
| `Table 'daily_diary.diary_entries' doesn't exist` | Schema has not been created yet. | Check that `hibernate.hbm2ddl.auto` is set to `update` in `hibernate.cfg.xml` or execute `schema.sql`. |

---

## 12. Future Enhancements

Once you are comfortable with this foundation, here are great next steps to expand the project:
1. **Password Protection / User Authentication:** Add multi-user support with hashed passwords (`BCrypt`).
2. **Export to File:** Export diary entries to PDF or Markdown files using libraries like iText or OpenPDF.
3. **Tagging System:** Add a `@ManyToMany` relationship with a `Tag` entity (e.g. `#career`, `#fitness`, `#family`).
4. **Rich Search:** Full-text search across both titles and contents.
5. **Modern Web / REST API:** Transition the Service layer to a Spring Boot REST API with a React or Angular frontend.
