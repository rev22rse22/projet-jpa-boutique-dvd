package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// La boutique est stockee directement : plus besoin de passer par l'inventaire
// pour savoir ou la location a eu lieu
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Location extends BaseEntity {
    @ManyToOne(optional = false)
    @JoinColumn(name = "exemplaire_id", nullable = false)
    private Exemplaire exemplaire;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(optional = false)
    @JoinColumn(name = "boutique_id", nullable = false)
    private Boutique boutique;

    @ManyToOne(optional = false)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @Column(nullable = false)
    private LocalDateTime dateLocation;

    private LocalDateTime dateRetourPrevue;

    // null tant que le DVD n'est pas rendu
    private LocalDateTime dateRetour;

    // prix au moment de la location (le tarif peut changer ensuite)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;
}
