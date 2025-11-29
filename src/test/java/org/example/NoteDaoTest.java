package org.example;

import org.example.dao.NoteDao;
import org.example.model.Note;
import org.example.util.HibernateUtil;
import org.junit.jupiter.api.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class NoteDaoTest {

    private NoteDao noteDao;

    private Note noteWork;
    private Note notePersonal;
    private Note noteLearning;

    @BeforeEach
    public void setup() {

        noteDao = new NoteDao();

        try {

            List<Note> allNotes = noteDao.getAll();
            allNotes.forEach(noteDao::delete);
        } catch (Exception ignored) {

        }


        noteWork = noteDao.save(new Note("Планування проекту", "Написати код для Завдання 2 - РОБОТА", "Робота"));
        notePersonal = noteDao.save(new Note("Список покупок", "купити Хліб і молоко", "Особисте"));
        noteLearning = noteDao.save(new Note("Hibernate Query", "Пошук по ключовим словам", "Навчання"));
    }


    @Test
    @Order(1)
    void categoryShouldBeSavedAndRetrieved() {
        Note retrieved = noteDao.getAll().stream()
                .filter(n -> n.getId().equals(noteWork.getId()))
                .findFirst().orElse(null);

        assertNotNull(retrieved);
        assertEquals("Робота", retrieved.getCategory());
    }

    @Test
    @Order(2)
    void shouldFilterByCategoryUsingStream() {
        List<Note> allNotes = noteDao.getAll();
        long personalCount = allNotes.stream()
                .filter(n -> "Особисте".equals(n.getCategory()))
                .count();

        assertEquals(1, personalCount);
    }

    @Test
    @Order(3)
    void shouldSaveWithoutCategory() {
        Note noteWithoutCategory = new Note("Без категорії", "Це важлива нотатка");
        Note savedNote = noteDao.save(noteWithoutCategory);

        assertNotNull(savedNote.getId(), "Збережена нотатка має мати ID.");

        Note retrieved = noteDao.getAll().stream()
                .filter(n -> n.getId().equals(savedNote.getId()))
                .findFirst().orElse(null);

        assertNotNull(retrieved, "Нотатка має бути знайдена в базі даних.");
        assertNull(retrieved.getCategory(), "Категорія має бути NULL.");
    }


    @Test
    @Order(4)
    void shouldFindNoteByKeywordInContent() {
        List<Note> results = noteDao.searchByKeyword("молоко");
        assertEquals(1, results.size());
    }

    @Test
    @Order(5)
    void shouldFindNoteByKeywordInTitle() {
        List<Note> results = noteDao.searchByKeyword("Проекту");
        assertEquals(1, results.size());
    }

    @Test
    @Order(6)
    void shouldBeCaseInsensitive() {

        List<Note> results = noteDao.searchByKeyword("робота");
        assertEquals(1, results.size(), "Пошук повинен бути нечутливим до регістру.");
    }

    @Test
    @Order(7)
    void shouldReturnEmptyListForNonexistentKeyword() {
        List<Note> results = noteDao.searchByKeyword("неіснуючеслово");
        assertTrue(results.isEmpty());
    }

    @Test
    @Order(8)
    void shouldFindByPartialMatch() {
        List<Note> results = noteDao.searchByKeyword("Query");
        assertEquals(1, results.size());
    }


    @Test
    @Order(9)
    void updatedAtShouldBeUpdatedAfterContentChange() {
        LocalDateTime originalCreationTime = noteWork.getCreatedAt();

        noteDao.updateContent(noteWork.getId(), "Новий вміст після редагування");

        Note updatedNote = noteDao.getAll().stream()
                .filter(n -> n.getId().equals(noteWork.getId()))
                .findFirst().orElse(null);

        assertNotNull(updatedNote);
        assertNotNull(updatedNote.getUpdatedAt());
        assertTrue(updatedNote.getUpdatedAt().isAfter(originalCreationTime));
    }

    @Test
    @Order(10)
    void updatedAtShouldBeNullOnCreation() {
        Note retrieved = noteDao.getAll().stream()
                .filter(n -> n.getId().equals(noteLearning.getId()))
                .findFirst().orElse(null);

        assertNotNull(retrieved);
        assertNull(retrieved.getUpdatedAt());
    }

    @Test
    @Order(11)
    void updatedAtShouldBeCurrentTime() {
        noteDao.updateContent(notePersonal.getId(), "Перевірка актуальності часу");

        Note updatedNote = noteDao.getAll().stream()
                .filter(n -> n.getId().equals(notePersonal.getId()))
                .findFirst().orElse(null);

        assertTrue(updatedNote.getUpdatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }



    @Test
    @Order(12)
    void shouldFilterNotesBySpecificCategory() {
        List<Note> results = noteDao.filterByCategory("Особисте");

        assertEquals(1, results.size());
        assertEquals("Список покупок", results.get(0).getTitle());
    }

    @Test
    @Order(13)
    void shouldReturnEmptyListForNonexistentCategory() {
        List<Note> results = noteDao.filterByCategory("Спорт");

        assertTrue(results.isEmpty());
    }

    @Test
    @Order(14)
    void shouldReturnAllNotesIfCategoryIsNull() {

        Note noteWithoutCategory = new Note("Тимчасова нотатка", "Вміст", null);
        noteDao.save(noteWithoutCategory);



        List<Note> results = noteDao.filterByCategory(null);

        assertEquals(4, results.size(), "Має бути повернуто всі 4 нотатки, якщо категорія NULL.");
    }


    @Test
    @Order(15)
    void shouldGroupNotesByExistingCategories() {
        noteDao.save(new Note("Звіт за тиждень", "Фіналізувати звіт", "Робота"));

        Map<String, List<Note>> groups = noteDao.groupByCategory();

        assertTrue(groups.containsKey("Робота"));
        assertEquals(2, groups.get("Робота").size(), "Група 'Робота' повинна містити 2 нотатки.");

        assertEquals(3, groups.size(), "Має бути 3 групи (Робота, Особисте, Навчання).");
    }

    @Test
    @Order(16)
    void shouldHandleNotesWithoutCategory() {
        noteDao.save(new Note("Важливо 2", "Зробити дзвінок", ""));
        noteDao.save(new Note("Важливо 3", "Знову дзвінок", null));

        Map<String, List<Note>> groups = noteDao.groupByCategory();

        String uncategorizedKey = "Без категорії";
        assertTrue(groups.containsKey(uncategorizedKey));

        List<Note> uncategorizedList = groups.get(uncategorizedKey);

        assertEquals(2, uncategorizedList.size(), "Група 'Без категорії' повинна містити 2 нотатки.");

        assertEquals(4, groups.size());
    }

    @Test
    @Order(17)
    void shouldReturnEmptyMapIfDatabaseIsEmpty() {
        List<Note> allNotes = noteDao.getAll();
        allNotes.forEach(noteDao::delete);

        Map<String, List<Note>> groups = noteDao.groupByCategory();

        assertTrue(groups.isEmpty(), "Мапа повинна бути порожньою, якщо база даних порожня.");
    }


    @Test
    @Order(18)
    void shouldReturnAllNotesSortedByCreationDateDescending() {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Note noteLater = noteDao.save(new Note("Пізня нотатка", "Вміст", "Пізно"));

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Note noteLatest = noteDao.save(new Note("Найновіша нотатка", "Вміст", "Остання"));

        List<Note> results = noteDao.sortByCreationDate();

        assertEquals(5, results.size(), "Має повернутися 5 нотаток.");

        assertEquals(noteLatest.getTitle(), results.get(0).getTitle());

        assertTrue(results.get(0).getCreatedAt().isAfter(results.get(1).getCreatedAt()));
    }

    @Test
    @Order(19)
    void sortOrderShouldBeDescending() {
        List<Note> results = noteDao.sortByCreationDate();

        assertEquals(3, results.size());

        assertTrue(results.get(0).getCreatedAt().compareTo(results.get(results.size() - 1).getCreatedAt()) >= 0,
                "Перша нотатка має бути створена пізніше або в той же час, що й остання.");
    }

    @Test
    @Order(20)
    void shouldReturnEmptyListIfDatabaseIsEmptySorted() {
        List<Note> allNotes = noteDao.getAll();
        allNotes.forEach(noteDao::delete);

        List<Note> results = noteDao.sortByCreationDate();

        assertTrue(results.isEmpty(), "Список має бути порожнім.");
    }



    @Test
    @Order(21)
    void updateContentShouldNotChangeDataOnInvalidId() {
        String originalContent = noteWork.getContent();

        noteDao.updateContent(9999L, "Новий вміст");

        Note retrieved = noteDao.getAll().stream()
                .filter(n -> n.getId().equals(noteWork.getId()))
                .findFirst().orElse(null);

        assertEquals(originalContent, retrieved.getContent(), "Вміст не повинен змінюватися, якщо ID не знайдено.");
    }


    @Test
    @Order(23)
    void getPagedShouldReturnCorrectPageSize() {
        noteDao.save(new Note("A1", "Content", "Cat"));
        noteDao.save(new Note("A2", "Content", "Cat"));
        noteDao.save(new Note("A3", "Content", "Cat"));

        List<Note> page1 = noteDao.getPaged(1, 2);

        assertEquals(2, page1.size(), "Розмір сторінки має дорівнювати заданому розміру.");
    }



    @Test
    @Order(25)
    void getPagedShouldReturnPartialOrEmptyPageIfOutOfBounds() {


        List<Note> partialPage = noteDao.getPaged(1, 2);
        assertEquals(1, partialPage.size(), "Має повернути лише 1 елемент (частина сторінки).");

        List<Note> emptyPage = noteDao.getPaged(10, 1);
        assertTrue(emptyPage.isEmpty(), "Має повернути порожній список, якщо сторінка виходить за межі.");
    }



    @Test
    @Order(26)
    void archiveOlderThanShouldArchiveOldNotes() {
        Note tempOldNote = new Note("Old", "Old content");
        tempOldNote.setCreatedAt(LocalDateTime.now().minusDays(2).minusHours(1));
        final Note oldNote = noteDao.save(tempOldNote);

        final Note newNote = noteDao.save(new Note("New", "New content"));

        int updatedCount = noteDao.archiveOlderThan(1);

        assertEquals(1, updatedCount, "Має бути заархівовано лише 1 нотатку (oldNote).");

        Note retrievedOld = noteDao.getAll().stream()
                .filter(n -> n.getId().equals(oldNote.getId()))
                .findFirst().orElseThrow();

        assertTrue(retrievedOld.isArchived(), "Стара нотатка має бути архівною.");

        Note retrievedNew = noteDao.getAll().stream()
                .filter(n -> n.getId().equals(newNote.getId()))
                .findFirst().orElseThrow();

        assertFalse(retrievedNew.isArchived(), "Нова нотатка не повинна бути архівною.");
    }
}