
package ma.emsi.carbone.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CalculateurEmissionTest {

    private final CalculateurEmission calculateur =
            new CalculateurEmission();

    @Test
    void shouldCalculateEmissionsCorrectly() throws ValidationException {

        BigDecimal quantite = new BigDecimal("50");
        BigDecimal facteur = new BigDecimal("0.192");

        BigDecimal resultat = calculateur.calculer(quantite, facteur);

        assertEquals(new BigDecimal("9.6000"), resultat);
    }

    @Test
    void shouldRejectZeroQuantity() {

        assertThrows(ValidationException.class, () ->
                calculateur.calculer(
                        BigDecimal.ZERO,
                        new BigDecimal("0.192")
                )
        );
    }

    @Test
    void shouldRejectNegativeQuantity() {

        assertThrows(ValidationException.class, () ->
                calculateur.calculer(
                        new BigDecimal("-10"),
                        new BigDecimal("0.192")
                )
        );
    }

    @Test
    void shouldRejectNegativeEmissionFactor() {

        assertThrows(ValidationException.class, () ->
                calculateur.calculer(
                        new BigDecimal("50"),
                        new BigDecimal("-0.192")
                )
        );
    }

    @Test
    void shouldRejectNullValues() {

        assertThrows(ValidationException.class, () ->
                calculateur.calculer(null, new BigDecimal("0.192"))
        );

        assertThrows(ValidationException.class, () ->
                calculateur.calculer(new BigDecimal("50"), null)
        );
    }
}
