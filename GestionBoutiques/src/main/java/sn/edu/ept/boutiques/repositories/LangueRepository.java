package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Langue;

public interface LangueRepository extends JpaRepository<Langue, Long> {
}
