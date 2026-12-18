package sn.edu.ept.boutiques.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Langue extends BaseEntity {
    // ex : fr, en, wo
    @Column(nullable = false, unique = true, length = 5)
    private String code;

    @Column(nullable = false, length = 40)
    private String nom;
}
