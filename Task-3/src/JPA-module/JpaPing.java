package main;

import dao.jpa.JpaUtil;
import jakarta.persistence.EntityManager;

public class JpaPing {
    public static void main(String[] args) {
        EntityManager em = JpaUtil.createEntityManager();
        em.close();
        System.out.println("JPA OK");
    }
}
