package service;

import exception.OperationMetierException;
import model.Livre;

public class ConservationService {
    public void verifier(Livre livre, double temperature, double humidite) {
        if (!livre.getConditionsConservation().estCompatible(temperature, humidite)) {
            throw new OperationMetierException(
                    "Conditions de conservation invalides pour le livre " + livre.getTitre()
            );
        }
    }
}
