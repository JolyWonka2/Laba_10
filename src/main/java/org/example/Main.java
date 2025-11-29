package org.example;

import org.example.dao.NoteDao;
import org.example.model.Note;
import org.example.util.HibernateUtil;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        NoteDao dao = new NoteDao();
        Scanner scanner = new Scanner(System.in);


        while (true) {
            System.out.println("\n--- МЕНЮ ---");
            System.out.println("1. Додати нотатку");
            System.out.println("2. Переглянути всі нотатки");
            System.out.println("3. Видалити нотатку");
            System.out.println("4. Вихід");
            System.out.print("Оберіть дію: ");


            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> {
                        System.out.print("Заголовок: ");
                        String title = scanner.nextLine();
                        System.out.print("Текст: ");
                        String content = scanner.nextLine();
                        dao.save(new Note(title, content));
                        System.out.println(" Нотатку збережено.");
                    }
                    case 2 -> {
                        List<Note> notes = dao.getAll();
                        if (notes.isEmpty()) {
                            System.out.println(" Список нотаток порожній.");
                        } else {
                            System.out.println("\n--- СПИСОК НОТАТОК ---");
                            notes.forEach(System.out::println);
                        }
                    }
                    case 3 -> {
                        System.out.print("Введіть ID для видалення: ");
                        long id = Long.parseLong(scanner.nextLine());
                        List<Note> notes = dao.getAll();
                        notes.stream()
                                .filter(n -> n.getId().equals(id))
                                .findFirst()
                                .ifPresentOrElse(
                                        dao::delete,
                                        () -> System.out.println(" Нотатки з ID " + id + " не знайдено.")
                                );
                    }
                    case 4 -> {
                        System.out.println("Вихід із програми.");
                        HibernateUtil.shutdown();
                        System.exit(0);
                    }
                    default -> System.out.println("Невірний вибір. Спробуйте ще раз.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Невірний формат вводу. Будь ласка, введіть число.");
            } catch (Exception e) {
                System.out.println("Виникла помилка: " + e.getMessage());
            }
        }
    }
}