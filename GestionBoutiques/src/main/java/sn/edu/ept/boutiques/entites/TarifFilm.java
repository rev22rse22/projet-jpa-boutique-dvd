package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// Prix d'un film dans une boutique : chaque boutique fixe ses propres tarifs.
// Un seul tarif par couple (boutique, film).
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"boutique_id", "film_id"}))
public class TarifFilm extends BaseEntity {
    @ManyToOne(optional = false)
    @JoinColumn(name = "boutique_id", nullable = false)
    private Boutique boutique;

    @ManyToOne(optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixLocation;

    // nombre de jours de location
    @Column(nullable = false)
    private Integer dureeLocation;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal coutRemplacement;
}
