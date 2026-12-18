package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Pays extends BaseEntity {
    @Column(nullable = false, unique = true, length = 60)
    private String nom;

    // code ISO a 2 lettres, ex : SN
    @Column(nullable = false, unique = true, length = 2)
    private String codeIso;
}
