package sn.edu.ept.boutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.boutiques.entites.Film;

public interface FilmRepository extends JpaRepository<Film, Long> {
}
