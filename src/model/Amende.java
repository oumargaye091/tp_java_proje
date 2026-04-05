package model;

import exception.ValidationException;

import java.math.BigDecimal;

public class Amende {
    private long id;
    private long empruntId;
    private BigDecimal montant;
    private boolean payee;
    private String motif;

    public Amende(long id, long empruntId, BigDecimal montant, boolean payee, String motif) {
        setId(id);
        setEmpruntId(empruntId);
        setMontant(montant);
        setPayee(payee);
        setMotif(motif);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id <= 0) {
            throw new ValidationException("L'identifiant de l'amende doit etre positif.");
        }
        this.id = id;
    }

    public long getEmpruntId() {
        return empruntId;
    }

    public void setEmpruntId(long empruntId) {
        if (empruntId <= 0) {
            throw new ValidationException("L'emprunt associe a l'amende est invalide.");
        }
        this.empruntId = empruntId;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        if (montant == null || montant.signum() < 0) {
            throw new ValidationException("Le montant de l'amende est invalide.");
        }
        this.montant = montant;
    }

    public boolean isPayee() {
        return payee;
    }

    public void setPayee(boolean payee) {
        this.payee = payee;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        if (motif == null || motif.isBlank()) {
            throw new ValidationException("Le motif de l'amende est obligatoire.");
        }
        this.motif = motif;
    }

    @Override
    public String toString() {
        return "Amende{" +
                "id=" + id +
                ", empruntId=" + empruntId +
                ", montant=" + montant +
                ", payee=" + payee +
                ", motif='" + motif + '\'' +
                '}';
    }
}
