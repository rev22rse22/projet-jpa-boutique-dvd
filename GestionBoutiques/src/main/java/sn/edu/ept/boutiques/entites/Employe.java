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
public class Employe extends BaseEntity {
    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Column(nullable = false, unique = true, length = 30)
    private String login;

    // hash BCrypt (60 caracteres) au lieu du SHA-1 de l'ancien modele
    @Column(nullable = false, length = 60)
    private String motDePasse;

    @Embedded
    private Adresse adresse;

    private boolean actif = true;

    @OneToMany(mappedBy = "employe")
    private List<Affectation> affectations = new ArrayList<>();
}
