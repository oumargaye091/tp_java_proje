package model;

import exception.ValidationException;

import java.math.BigDecimal;

public class Caisse {
    private long id;
    private BigDecimal solde;
    private BigDecimal totalEncaissements;

    public Caisse(long id, BigDecimal solde, BigDecimal totalEncaissements) {
        setId(id);
        setSolde(solde);
        setTotalEncaissements(totalEncaissements);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id <= 0) {
            throw new ValidationException("L'identifiant de la caisse doit etre positif.");
        }
        this.id = id;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public void setSolde(BigDecimal solde) {
        if (solde == null) {
            throw new ValidationException("Le solde de la caisse est obligatoire.");
        }
        this.solde = solde;
    }

    public BigDecimal getTotalEncaissements() {
        return totalEncaissements;
    }

    public void setTotalEncaissements(BigDecimal totalEncaissements) {
        if (totalEncaissements == null) {
            throw new ValidationException("Le total des encaissements est obligatoire.");
        }
        this.totalEncaissements = totalEncaissements;
    }

    @Override
    public String toString() {
        return "Caisse{" +
                "id=" + id +
                ", solde=" + solde +
                ", totalEncaissements=" + totalEncaissements +
                '}';
    }
}
