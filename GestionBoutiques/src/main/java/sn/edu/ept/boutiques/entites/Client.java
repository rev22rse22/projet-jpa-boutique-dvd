package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Le client appartient au reseau : il peut louer dans n'importe quelle boutique.
// boutiqueInscription indique seulement ou il s'est inscrit (facultatif).
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Client extends BaseEntity {
    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(unique = true, length = 100)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Embedded
    private Adresse adresse;

    private boolean actif = true;

    @ManyToOne
    @JoinColumn(name = "boutique_inscription_id")
    private Boutique boutiqueInscription;
}
