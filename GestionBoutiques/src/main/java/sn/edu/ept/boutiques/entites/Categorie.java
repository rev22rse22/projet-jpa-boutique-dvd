package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Categorie extends BaseEntity {
    @Column(nullable = false, unique = true, length = 40)
    private String nom;
}
