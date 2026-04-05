package service;

import exception.OperationMetierException;
import model.Amende;
import model.Caisse;
import repository.AmendeRepository;
import repository.CaisseRepository;

public class CaisseService {
    private final CaisseRepository caisseRepository;
    private final AmendeRepository amendeRepository;

    public CaisseService(CaisseRepository caisseRepository, AmendeRepository amendeRepository) {
        this.caisseRepository = caisseRepository;
        this.amendeRepository = amendeRepository;
    }

    public Caisse chargerCaisse() {
        return caisseRepository.getOrCreateDefault();
    }

    public void payerAmende(Amende amende) {
        if (amende == null) {
            throw new OperationMetierException("Aucune amende a payer.");
        }
        if (amende.isPayee()) {
            throw new OperationMetierException("Cette amende est deja reglee.");
        }
        Caisse caisse = chargerCaisse();
        caisse.setSolde(caisse.getSolde().add(amende.getMontant()));
        caisse.setTotalEncaissements(caisse.getTotalEncaissements().add(amende.getMontant()));
        amende.setPayee(true);
        caisseRepository.update(caisse);
        amendeRepository.update(amende);
    }
}
