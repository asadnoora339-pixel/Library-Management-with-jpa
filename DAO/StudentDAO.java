package DAO;

import Config.JPAUtil;
import Models.Student;
import java.util.List;
import javax.persistence.EntityManager;

public class StudentDAO {

    public List<Integer> getAllStudentsIds() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT s.studentId FROM Student s ORDER BY s.studentId",
                    Integer.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Student findById(int id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Student.class, id);
        } finally {
            em.close();
        }
    }
}