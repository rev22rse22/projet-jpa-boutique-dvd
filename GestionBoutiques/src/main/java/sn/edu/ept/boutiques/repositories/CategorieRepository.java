package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Categorie;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
}
