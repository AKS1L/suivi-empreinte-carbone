
package ma.emsi.carbone.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculateurEmission {

    public BigDecimal calculer(
            BigDecimal quantite,
            BigDecimal facteur
    ) throws ValidationException {

        if (quantite == null || facteur == null) {
            throw new ValidationException(
                    "Quantity and emission factor are required."
            );
        }

        if (quantite.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(
                    "Quantity must be greater than zero."
            );
        }

        if (facteur.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException(
                    "Emission factor cannot be negative."
            );
        }

        return quantite.multiply(facteur)
                .setScale(4, RoundingMode.HALF_UP);
    }
}
