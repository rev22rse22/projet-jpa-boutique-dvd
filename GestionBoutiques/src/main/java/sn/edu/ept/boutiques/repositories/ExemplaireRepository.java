package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Exemplaire;

public interface ExemplaireRepository extends JpaRepository<Exemplaire, Long> {
}
