package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Boutique;

public interface BoutiqueRepository extends JpaRepository<Boutique, Long> {
}
