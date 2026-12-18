package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Employe;

public interface EmployeRepository extends JpaRepository<Employe, Long> {
}
