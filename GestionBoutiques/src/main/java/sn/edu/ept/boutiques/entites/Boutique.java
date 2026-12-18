package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Boutique extends BaseEntity {
    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 20)
    private String telephone;

    @Embedded
    private Adresse adresse;

    // chaque boutique peut avoir sa propre devise (XOF, EUR...)
    @Column(nullable = false, length = 3)
    private String devise = "XOF";

    private boolean active = true;

    // les employes passent par Affectation (un employe peut etre dans plusieurs boutiques)
    @OneToMany(mappedBy = "boutique")
    private List<Affectation> affectations = new ArrayList<>();
}
