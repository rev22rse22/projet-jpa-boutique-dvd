package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {
}
