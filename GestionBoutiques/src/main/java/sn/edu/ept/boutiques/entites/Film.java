package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.boutiques.enums.Bonus;
import sn.edu.ept.boutiques.enums.Classification;

import java.util.HashSet;
import java.util.Set;

// Le film ne contient plus de prix : le prix depend de la boutique (voir TarifFilm).
// Plus de table film_text ni de trigger : la recherche se fait directement sur le film.
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Film extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Integer anneeSortie;

    // duree du film en minutes
    private Integer duree;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Classification classification;

    @ManyToOne(optional = false)
    @JoinColumn(name = "langue_id", nullable = false)
    private Langue langue;

    @ManyToOne
    @JoinColumn(name = "langue_originale_id")
    private Langue langueOriginale;

    // table d'association film_acteur generee automatiquement
    @ManyToMany
    @JoinTable(name = "film_acteur",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "acteur_id"))
    private Set<Acteur> acteurs = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "film_categorie",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "categorie_id"))
    private Set<Categorie> categories = new HashSet<>();

    // remplace la colonne SET de MySQL par une vraie table film_bonus
    @ElementCollection
    @CollectionTable(name = "film_bonus", joinColumns = @JoinColumn(name = "film_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "bonus", length = 20)
    private Set<Bonus> bonus = new HashSet<>();
}
