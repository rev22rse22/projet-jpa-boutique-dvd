package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Ville extends BaseEntity {
    @Column(nullable = false, length = 60)
    private String nom;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pays_id", nullable = false)
    private Pays pays;
}
