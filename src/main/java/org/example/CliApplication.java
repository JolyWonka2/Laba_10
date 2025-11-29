package org.example;

import org.example.dao.NoteDao;
import org.example.model.Note;
import org.example.util.HibernateUtil;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CliApplication {

    private static final NoteDao noteDao = new NoteDao();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Ініціалізація Hibernate
        HibernateUtil.getSessionFactory();
        System.out.println("--- Менеджер нотаток (v2.0) ---");
        displayMenu();
    }

    private static void displayMenu() {
        while (true) {
            System.out.println("\nОберіть дію:");
            System.out.println("1. Створити нотатку");
            System.out.println("2. Переглянути всі нотатки (сортуванням)");
            System.out.println("3. Пошук за ключовим словом (Завдання 2)");
            System.out.println("4. Фільтр за категорією (Завдання 4)");
            System.out.println("5. Групування за категорією (Завдання 5)");
            System.out.println("6. Оновити нотатку (текст, категорія) (Завдання 8)");
            System.out.println("7. Архівувати старі нотатки (Завдання 10)");
            System.out.println("8. Видалити нотатку");
            System.out.println("0. Вихід");
            System.out.print("Введіть номер: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1": createNote(); break;
                    case "2": viewAllNotes(); break;
                    case "3": searchNotes(); break;
                    case "4": filterNotes(); break;
                    case "5": groupNotes(); break;
                    case "6": updateNote(); break;
                    case "7": archiveNotes(); break; // Новий метод
                    case "8": deleteNote(); break;
                    case "0":
                        System.out.println("Дякуємо за використання! Вихід.");
                        return;
                    default:
                        System.out.println(" Невірний вибір. Спробуйте ще раз.");
                }
            } catch (Exception e) {
                System.out.println(" Виникла помилка: " + e.getMessage());
                // e.printStackTrace(); // Можна розкоментувати для детального налагодження
            }
        }
    }

    // --- 1. Створення нотатки ---
    private static void createNote() {
        System.out.print("Введіть заголовок: ");
        String title = scanner.nextLine();
        System.out.print("Введіть вміст: ");
        String content = scanner.nextLine();
        System.out.print("Введіть категорію (необов'язково): ");
        String category = scanner.nextLine();

        Note newNote = new Note(title, content, category.isEmpty() ? null : category);
        noteDao.save(newNote);
        System.out.println(" Нотатку створено: ID " + newNote.getId());
    }

    // --- 2. Перегляд усіх нотаток (Сортування) ---
    private static void viewAllNotes() {
        List<Note> notes = noteDao.sortByCreationDate();

        if (notes.isEmpty()) {
            System.out.println("ℹ Нотатки відсутні.");
            return;
        }

        System.out.println("\n--- Всі нотатки (Найновіші першими) ---");
        notes.forEach(note -> {
            String updated = note.getUpdatedAt() != null ?
                    " | Оновлено: " + note.getUpdatedAt().toLocalTime().toString().substring(0, 8) : "";
            String archived = note.isArchived() ? " [АРХІВ]" : "";
            System.out.printf("[%d] %s (Категорія: %s)%s | Створено: %s%s\n",
                    note.getId(), note.getTitle(),
                    note.getCategory() != null ? note.getCategory() : "Без категорії",
                    archived,
                    note.getCreatedAt().toLocalTime().toString().substring(0, 8),
                    updated);
        });

        // Демонстрація пагінації (Завдання 9)
        System.out.println("\n--- Демонстрація пагінації (Сторінка 0, Розмір 3) ---");
        List<Note> page = noteDao.getPaged(0, 3);
        page.forEach(n -> System.out.printf("  [Page] [%d] %s\n", n.getId(), n.getTitle()));
    }

    // --- 3. Пошук за ключовим словом ---
    private static void searchNotes() {
        System.out.print("Введіть ключове слово для пошуку: ");
        String keyword = scanner.nextLine();

        List<Note> results = noteDao.searchByKeyword(keyword);

        if (results.isEmpty()) {
            System.out.println("ℹ Нічого не знайдено за ключовим словом '" + keyword + "'.");
            return;
        }

        System.out.println("\n--- Результати пошуку ('" + keyword + "') ---");
        results.forEach(note -> System.out.printf("[%d] %s\n", note.getId(), note.getTitle()));
    }

    // --- 4. Фільтр за категорією ---
    private static void filterNotes() {
        System.out.print("Введіть категорію для фільтрації: ");
        String category = scanner.nextLine();

        List<Note> results = noteDao.filterByCategory(category);

        if (results.isEmpty()) {
            System.out.println("ℹ Нотаток у категорії '" + category + "' не знайдено.");
            return;
        }

        System.out.println("\n--- Нотатки в категорії '" + category + "' ---");
        results.forEach(note -> System.out.printf("[%d] %s\n", note.getId(), note.getTitle()));
    }

    // --- 5. Групування за категорією ---
    private static void groupNotes() {
        Map<String, List<Note>> groups = noteDao.groupByCategory();

        if (groups.isEmpty()) {
            System.out.println("ℹ Нотатки відсутні.");
            return;
        }

        System.out.println("\n--- Нотатки, згруповані за категорією ---");
        groups.forEach((category, notes) -> {
            System.out.println("\n Категорія: " + category + " (" + notes.size() + ")");
            notes.forEach(note -> System.out.printf("  - [%d] %s\n", note.getId(), note.getTitle()));
        });
    }

    // --- 6. Оновлення нотатки (Завдання 8) ---
    private static void updateNote() {
        System.out.print("Введіть ID нотатки для оновлення: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());

            // Щоб уникнути помилок, використовуємо один з методів DAO для оновлення вмісту (Завдання 8)
            System.out.print("Новий вміст: ");
            String newContent = scanner.nextLine();

            noteDao.updateContent(id, newContent);
            System.out.println(" Нотатку ID " + id + " оновлено.");

        } catch (NumberFormatException e) {
            System.out.println(" Невірний формат ID.");
        }
    }

    // --- 7. Архівування нотаток (Завдання 10) ---
    private static void archiveNotes() {
        System.out.print("Архівувати нотатки, старіші за N днів (Введіть N): ");
        try {
            int days = Integer.parseInt(scanner.nextLine());

            int updated = noteDao.archiveOlderThan(days);

            System.out.printf(" Успішно заархівовано %d нотаток (старше %d днів).\n", updated, days);
        } catch (NumberFormatException e) {
            System.out.println(" Невірний формат числа.");
        }
    }

    // --- 8. Видалення нотатки ---
    private static void deleteNote() {
        System.out.print("Введіть ID нотатки для видалення: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());

            Note noteToDelete = noteDao.getAll().stream()
                    .filter(n -> n.getId().equals(id))
                    .findFirst().orElse(null);

            if (noteToDelete == null) {
                System.out.println(" Нотатка з ID " + id + " не знайдена.");
                return;
            }

            noteDao.delete(noteToDelete);
            System.out.println(" Нотатку ID " + id + " видалено.");

        } catch (NumberFormatException e) {
            System.out.println(" Невірний формат ID.");
        }
    }
}