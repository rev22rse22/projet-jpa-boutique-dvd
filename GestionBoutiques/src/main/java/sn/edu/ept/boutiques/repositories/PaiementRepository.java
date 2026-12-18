package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Paiement;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
}
