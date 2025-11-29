package org.example.dao;

import org.example.model.Note;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class NoteDao {

    public Note save(Note note) {
        Transaction transaction = null;
        Note mergedNote = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            mergedNote = session.merge(note);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
        return mergedNote;
    }

    public List<Note> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Note", Note.class).list();
        }
    }

    public void delete(Note note) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.remove(session.contains(note) ? note : session.merge(note));
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Завдання 2: Пошук за ключовим словом
    public List<Note> searchByKeyword(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Note n WHERE lower(n.title) LIKE :keyword OR lower(n.content) LIKE :keyword";

            Query<Note> query = session.createQuery(hql, Note.class);
            query.setParameter("keyword", "%" + keyword.toLowerCase() + "%");

            return query.list();
        }
    }

    // Завдання 3/8: Оновлення вмісту
    public void updateContent(Long id, String newContent) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Note note = session.get(Note.class, id);
            if (note != null) {
                note.setContent(newContent);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Завдання 4: Фільтрація за категорією
    public List<Note> filterByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return getAll();
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Note n WHERE n.category = :category";

            Query<Note> query = session.createQuery(hql, Note.class);
            query.setParameter("category", category);

            return query.list();
        }
    }

    // Завдання 5: Групування за категорією
    public Map<String, List<Note>> groupByCategory() {
        List<Note> allNotes = getAll();

        return allNotes.stream()
                .collect(Collectors.groupingBy(note -> {
                    if (note.getCategory() == null || note.getCategory().trim().isEmpty()) {
                        return "Без категорії";
                    }
                    return note.getCategory();
                }));
    }

    // Завдання 6: Сортування за датою створення
    public List<Note> sortByCreationDate() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Note n ORDER BY n.createdAt DESC";
            return session.createQuery(hql, Note.class).list();
        }
    }

    // Завдання 9: Пагінація
    public List<Note> getPaged(int pageNumber, int pageSize) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Note n ORDER BY n.createdAt DESC";

            Query<Note> query = session.createQuery(hql, Note.class);

            int offset = pageNumber * pageSize;
            query.setFirstResult(offset);
            query.setMaxResults(pageSize);

            return query.list();
        }
    }

    // Завдання 10: Архівування
    public int archiveOlderThan(int days) {
        Transaction transaction = null;
        int updatedRows = 0;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            LocalDateTime thresholdDate = LocalDateTime.now().minusDays(days);

            String hql = "UPDATE Note n SET n.archived = true WHERE n.createdAt < :threshold";

            Query query = session.createQuery(hql);
            query.setParameter("threshold", thresholdDate);

            updatedRows = query.executeUpdate();

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
        return updatedRows;
    }
}