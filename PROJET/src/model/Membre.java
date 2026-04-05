package model;

import exception.ValidationException;

public class Membre {
    private long id;
    private String numeroAdherent;
    private String nomComplet;
    private String email;
    private boolean actif;

    public Membre(long id, String numeroAdherent, String nomComplet, String email, boolean actif) {
        setId(id);
        setNumeroAdherent(numeroAdherent);
        setNomComplet(nomComplet);
        setEmail(email);
        setActif(actif);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id <= 0) {
            throw new ValidationException("L'identifiant du membre doit etre positif.");
        }
        this.id = id;
    }

    public String getNumeroAdherent() {
        return numeroAdherent;
    }

    public void setNumeroAdherent(String numeroAdherent) {
        if (numeroAdherent == null || numeroAdherent.isBlank()) {
            throw new ValidationException("Le numero d'adherent est obligatoire.");
        }
        this.numeroAdherent = numeroAdherent;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        if (nomComplet == null || nomComplet.isBlank()) {
            throw new ValidationException("Le nom du membre est obligatoire.");
        }
        this.nomComplet = nomComplet;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new ValidationException("L'email du membre est invalide.");
        }
        this.email = email;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    @Override
    public String toString() {
        return "Membre{" +
                "id=" + id +
                ", numeroAdherent='" + numeroAdherent + '\'' +
                ", nomComplet='" + nomComplet + '\'' +
                ", email='" + email + '\'' +
                ", actif=" + actif +
                '}';
    }
}
