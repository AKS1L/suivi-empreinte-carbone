package ma.emsi.carbone.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "activite")
@Getter
@Setter
@NoArgsConstructor
public class Activite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_activite")
    private Integer idActivite;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Column(name = "quantite", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantite;

    @Column(name = "unite", nullable = false, length = 20)
    private String unite;

    @Column(name = "date_activite", nullable = false)
    private LocalDate dateActivite;

    @Column(name = "emissions_co2e", nullable = false, precision = 14, scale = 4)
    private BigDecimal emissionsCo2e;

    @Column(name = "facteur_utilise", nullable = false, precision = 12, scale = 6)
    private BigDecimal facteurUtilise;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categorie", nullable = false)
    private Categorie categorie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_facteur", nullable = false)
    private FacteurEmission facteurEmission;
}