package model;

import exception.ValidationException;

import java.time.LocalDate;

public class Emprunt {
    private long id;
    private Membre membre;
    private Exemplaire exemplaire;
    private LocalDate dateEmprunt;
    private LocalDate dateEcheance;
    private LocalDate dateRetour;
    private StatutEmprunt statut;
    private Amende amende;

    public Emprunt(long id, Membre membre, Exemplaire exemplaire, LocalDate dateEmprunt, LocalDate dateEcheance,
                   LocalDate dateRetour, StatutEmprunt statut, Amende amende) {
        setId(id);
        setMembre(membre);
        setExemplaire(exemplaire);
        setDateEmprunt(dateEmprunt);
        setDateEcheance(dateEcheance);
        setDateRetour(dateRetour);
        setStatut(statut);
        setAmende(amende);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id <= 0) {
            throw new ValidationException("L'identifiant de l'emprunt doit etre positif.");
        }
        this.id = id;
    }

    public Membre getMembre() {
        return membre;
    }

    public void setMembre(Membre membre) {
        if (membre == null) {
            throw new ValidationException("Le membre est obligatoire.");
        }
        this.membre = membre;
    }

    public Exemplaire getExemplaire() {
        return exemplaire;
    }

    public void setExemplaire(Exemplaire exemplaire) {
        if (exemplaire == null) {
            throw new ValidationException("L'exemplaire est obligatoire.");
        }
        this.exemplaire = exemplaire;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public void setDateEmprunt(LocalDate dateEmprunt) {
        if (dateEmprunt == null) {
            throw new ValidationException("La date d'emprunt est obligatoire.");
        }
        this.dateEmprunt = dateEmprunt;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(LocalDate dateEcheance) {
        if (dateEcheance == null) {
            throw new ValidationException("La date d'echeance est obligatoire.");
        }
        this.dateEcheance = dateEcheance;
    }

    public LocalDate getDateRetour() {
        return dateRetour;
    }

    public void setDateRetour(LocalDate dateRetour) {
        this.dateRetour = dateRetour;
    }

    public StatutEmprunt getStatut() {
        return statut;
    }

    public void setStatut(StatutEmprunt statut) {
        if (statut == null) {
            throw new ValidationException("Le statut de l'emprunt est obligatoire.");
        }
        this.statut = statut;
    }

    public Amende getAmende() {
        return amende;
    }

    public void setAmende(Amende amende) {
        this.amende = amende;
    }

    @Override
    public String toString() {
        return "Emprunt{" +
                "id=" + id +
                ", membre='" + membre.getNomComplet() + '\'' +
                ", exemplaire='" + exemplaire.getCodeBarres() + '\'' +
                ", dateEmprunt=" + dateEmprunt +
                ", dateEcheance=" + dateEcheance +
                ", dateRetour=" + dateRetour +
                ", statut=" + statut +
                ", amende=" + (amende == null ? "aucune" : amende.getMontant()) +
                '}';
    }
}
