package sn.edu.ept;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;

// I-5) Programme qui affiche la liste des acteurs (table stock.actor)
public class ListActeur {

    public static void main(String[] args) {
      EntityManagerFactory emf = Persistence.createEntityManagerFactory("testJpaPU");
      EntityManager em = emf.createEntityManager();
      List<Actor> acteurs = em.createQuery("select a from Actor a", Actor.class).getResultList();

      for (Actor a : acteurs) {
          System.out.println(a.getFirstName() + " " + a.getLastName());
      }

      em.close();
      emf.close();

    }
}
