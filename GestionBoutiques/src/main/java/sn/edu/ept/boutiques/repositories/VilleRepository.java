package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Ville;

public interface VilleRepository extends JpaRepository<Ville, Long> {
}
