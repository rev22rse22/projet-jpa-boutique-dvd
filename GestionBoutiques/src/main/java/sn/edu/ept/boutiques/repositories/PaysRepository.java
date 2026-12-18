package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Pays;

public interface PaysRepository extends JpaRepository<Pays, Long> {
}
