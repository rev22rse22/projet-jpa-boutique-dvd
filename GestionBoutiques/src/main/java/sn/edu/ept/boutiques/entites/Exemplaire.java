package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.boutiques.enums.EtatExemplaire;

// Un DVD physique (ancienne table inventory) present dans une boutique
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Exemplaire extends BaseEntity {
    @ManyToOne(optional = false)
    @JoinColumn(name = "film_id", nullable = false)
    private Film film;

    @ManyToOne(optional = false)
    @JoinColumn(name = "boutique_id", nullable = false)
    private Boutique boutique;

    @Column(nullable = false, unique = true, length = 30)
    private String codeBarre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatExemplaire etat = EtatExemplaire.DISPONIBLE;
}
