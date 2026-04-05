package service;

import exception.OperationMetierException;
import model.Amende;
import model.Emprunt;
import model.Exemplaire;
import model.Membre;
import model.StatutEmprunt;
import repository.AmendeRepository;
import repository.EmpruntRepository;
import repository.ExemplaireRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class PretService {
    private static final BigDecimal TARIF_JOUR_RETARD = new BigDecimal("500");
    private static final int DUREE_PRET_JOURS = 14;

    private final EmpruntRepository empruntRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final AmendeRepository amendeRepository;

    public PretService(EmpruntRepository empruntRepository, ExemplaireRepository exemplaireRepository,
                       AmendeRepository amendeRepository) {
        this.empruntRepository = empruntRepository;
        this.exemplaireRepository = exemplaireRepository;
        this.amendeRepository = amendeRepository;
    }

    public Emprunt emprunter(Membre membre, Exemplaire exemplaire, LocalDate dateEmprunt) {
        if (!membre.isActif()) {
            throw new OperationMetierException("Le membre est inactif.");
        }
        if (!exemplaire.isDisponible()) {
            throw new OperationMetierException("Impossible d'emprunter un exemplaire non disponible.");
        }
        if (empruntRepository.findActiveByExemplaireId(exemplaire.getId()).isPresent()) {
            throw new OperationMetierException("Un emprunt actif existe deja pour cet exemplaire.");
        }

        exemplaire.setDisponible(false);
        exemplaireRepository.update(exemplaire);

        Emprunt emprunt = new Emprunt(
                IdGenerator.nextId(),
                membre,
                exemplaire,
                dateEmprunt,
                dateEmprunt.plusDays(DUREE_PRET_JOURS),
                null,
                StatutEmprunt.ACTIF,
                null
        );
        empruntRepository.save(emprunt);
        return emprunt;
    }

    public Emprunt retourner(Emprunt emprunt, LocalDate dateRetour) {
        if (emprunt.getStatut() != StatutEmprunt.ACTIF) {
            throw new OperationMetierException("Cet emprunt n'est plus actif.");
        }

        emprunt.setDateRetour(dateRetour);
        exemplaireDisponible(emprunt.getExemplaire());

        long joursRetard = Math.max(0, ChronoUnit.DAYS.between(emprunt.getDateEcheance(), dateRetour));
        if (joursRetard > 0) {
            BigDecimal montant = TARIF_JOUR_RETARD.multiply(BigDecimal.valueOf(joursRetard));
            Amende amende = new Amende(
                    IdGenerator.nextId(),
                    emprunt.getId(),
                    montant,
                    false,
                    "Retard de " + joursRetard + " jours"
            );
            amendeRepository.save(amende);
            emprunt.setAmende(amende);
            emprunt.setStatut(StatutEmprunt.EN_RETARD);
        } else {
            emprunt.setStatut(StatutEmprunt.RETOURNE);
        }
        empruntRepository.update(emprunt);
        return emprunt;
    }

    public List<Emprunt> listerEmprunts() {
        List<Emprunt> emprunts = empruntRepository.findAll();
        for (Emprunt emprunt : emprunts) {
            amendeRepository.findByEmpruntId(emprunt.getId()).ifPresent(emprunt::setAmende);
        }
        return emprunts;
    }

    public Amende chargerAmende(long empruntId) {
        return amendeRepository.findByEmpruntId(empruntId).orElse(null);
    }

    private void exemplaireDisponible(Exemplaire exemplaire) {
        exemplaire.setDisponible(true);
        exemplaireRepository.update(exemplaire);
    }
}
