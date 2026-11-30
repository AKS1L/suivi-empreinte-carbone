package ma.emsi.carbone.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "facteur_emission")
@Getter
@Setter
@NoArgsConstructor
public class FacteurEmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_facteur")
    private Integer idFacteur;

    @Column(name = "nom_facteur", nullable = false, length = 100, unique = true)
    private String nomFacteur;

    @Column(name = "unite", nullable = false, length = 20)
    private String unite;

    @Column(name = "valeur", nullable = false, precision = 12, scale = 6)
    private BigDecimal valeur;

    @Column(name = "source", length = 150)
    private String source;

    @Column(name = "date_mise_a_jour", nullable = false)
    private LocalDate dateMiseAJour;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categorie", nullable = false)
    private Categorie categorie;

    @PrePersist
    protected void onCreate() {
        if (dateMiseAJour == null) {
            dateMiseAJour = LocalDate.now();
        }
    }
}