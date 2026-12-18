package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
