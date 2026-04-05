package model;

import exception.ValidationException;

public class Vehicule {
    private long id;
    private String immatriculation;
    private String modele;
    private int capaciteCaisses;
    private boolean disponible;

    public Vehicule(long id, String immatriculation, String modele, int capaciteCaisses, boolean disponible) {
        setId(id);
        setImmatriculation(immatriculation);
        setModele(modele);
        setCapaciteCaisses(capaciteCaisses);
        setDisponible(disponible);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id <= 0) {
            throw new ValidationException("L'identifiant du vehicule doit etre positif.");
        }
        this.id = id;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public void setImmatriculation(String immatriculation) {
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new ValidationException("L'immatriculation est obligatoire.");
        }
        this.immatriculation = immatriculation;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        if (modele == null || modele.isBlank()) {
            throw new ValidationException("Le modele est obligatoire.");
        }
        this.modele = modele;
    }

    public int getCapaciteCaisses() {
        return capaciteCaisses;
    }

    public void setCapaciteCaisses(int capaciteCaisses) {
        if (capaciteCaisses <= 0) {
            throw new ValidationException("La capacite du vehicule doit etre positive.");
        }
        this.capaciteCaisses = capaciteCaisses;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public String toString() {
        return "Vehicule{" +
                "id=" + id +
                ", immatriculation='" + immatriculation + '\'' +
                ", modele='" + modele + '\'' +
                ", capaciteCaisses=" + capaciteCaisses +
                ", disponible=" + disponible +
                '}';
    }
}
