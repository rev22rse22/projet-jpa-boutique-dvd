package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Adresse integree (comme Contact dans le cours) : ses colonnes sont copiees
// dans la table qui l'utilise (boutique, employe, client)
@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class Adresse {
    @Column(length = 100)
    private String rue;

    @Column(length = 100)
    private String complement;

    @Column(length = 60)
    private String quartier;

    @Column(length = 10)
    private String codePostal;

    @ManyToOne
    @JoinColumn(name = "ville_id")
    private Ville ville;
}
