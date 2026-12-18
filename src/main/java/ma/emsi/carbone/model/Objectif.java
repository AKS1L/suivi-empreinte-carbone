package ma.emsi.carbone.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "objectif")
@Getter
@Setter
@NoArgsConstructor
public class Objectif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_objectif")
    private Integer idObjectif;

    @Column(name = "titre", nullable = false, length = 150)
    private String titre;

    @Column(name = "valeur_cible", nullable = false, precision = 14, scale = 4)
    private BigDecimal valeurCible;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "statut",
            nullable = false,
            columnDefinition = "ENUM('EN_COURS','ATTEINT','NON_ATTEINT','ANNULE')"
    )
    private StatutObjectif statut = StatutObjectif.EN_COURS;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;
}