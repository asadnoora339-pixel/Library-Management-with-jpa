package DAO;

import Config.JPAUtil;
import Models.Book;
import java.util.List;
import javax.persistence.EntityManager;

public class BookDAO {

    public List<Integer> getAllBooksIds() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT b.bookId FROM Book b ORDER BY b.bookId",
                    Integer.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Book findById(int id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Book.class, id);
        } finally {
            em.close();
        }
    }
}