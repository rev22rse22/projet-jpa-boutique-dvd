package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.boutiques.enums.Role;

import java.time.LocalDate;

// Lien entre un employe et une boutique, avec son role et une periode.
// Un employe peut donc travailler dans plusieurs boutiques, changer de boutique
// en gardant l'historique, et une boutique peut avoir plusieurs gerants.
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Affectation extends BaseEntity {
    @ManyToOne(optional = false)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @ManyToOne(optional = false)
    @JoinColumn(name = "boutique_id", nullable = false)
    private Boutique boutique;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private LocalDate dateDebut;

    // null = affectation toujours en cours
    private LocalDate dateFin;
}
