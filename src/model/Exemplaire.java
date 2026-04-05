package model;

import exception.ValidationException;

public class Exemplaire {
    private long id;
    private String codeBarres;
    private Livre livre;
    private EtatExemplaire etat;
    private boolean disponible;

    public Exemplaire(long id, String codeBarres, Livre livre, EtatExemplaire etat, boolean disponible) {
        setId(id);
        setCodeBarres(codeBarres);
        setLivre(livre);
        setEtat(etat);
        setDisponible(disponible);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id <= 0) {
            throw new ValidationException("L'identifiant de l'exemplaire doit etre positif.");
        }
        this.id = id;
    }

    public String getCodeBarres() {
        return codeBarres;
    }

    public void setCodeBarres(String codeBarres) {
        if (codeBarres == null || codeBarres.isBlank()) {
            throw new ValidationException("Le code-barres est obligatoire.");
        }
        this.codeBarres = codeBarres;
    }

    public Livre getLivre() {
        return livre;
    }

    public void setLivre(Livre livre) {
        if (livre == null) {
            throw new ValidationException("Le livre associe est obligatoire.");
        }
        this.livre = livre;
    }

    public EtatExemplaire getEtat() {
        return etat;
    }

    public void setEtat(EtatExemplaire etat) {
        if (etat == null) {
            throw new ValidationException("L'etat de l'exemplaire est obligatoire.");
        }
        this.etat = etat;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public String toString() {
        return "Exemplaire{" +
                "id=" + id +
                ", codeBarres='" + codeBarres + '\'' +
                ", livre='" + livre.getTitre() + '\'' +
                ", etat=" + etat +
                ", disponible=" + disponible +
                '}';
    }
}
