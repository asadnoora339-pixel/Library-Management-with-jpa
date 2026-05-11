package DAO;

import Config.JPAUtil;
import Models.Borrow;
import java.util.List;
import javax.persistence.EntityManager;

public class BorrowDAO {

    public List<Borrow> findAll() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT b FROM Borrow b ORDER BY b.borrowId",
                    Borrow.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Borrow> findBorrowedBooks() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT b FROM Borrow b WHERE b.status = false ORDER BY b.borrowId",
                    Borrow.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Borrow> searchByIds(Integer bookId, Integer studentId) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT b FROM Borrow b WHERE b.book.bookId = :bookId AND b.student.studentId = :studentId",
                    Borrow.class
            )
            .setParameter("bookId", bookId)
            .setParameter("studentId", studentId)
            .getResultList();
        } finally {
            em.close();
        }
    }

    public boolean insertOne(Borrow borrow) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(borrow);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public boolean updateOne(Borrow borrow) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            em.merge(borrow);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public boolean deleteOne(Borrow borrow) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            Borrow managedBorrow = em.merge(borrow);
            em.remove(managedBorrow);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }
}