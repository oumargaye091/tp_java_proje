package model;

import exception.ValidationException;

public class Livre {
    private long id;
    private String isbn;
    private String titre;
    private String auteur;
    private int anneePublication;
    private String genre;
    private ConditionsConservation conditionsConservation;

    public Livre(long id, String isbn, String titre, String auteur, int anneePublication, String genre,
                 ConditionsConservation conditionsConservation) {
        setId(id);
        setIsbn(isbn);
        setTitre(titre);
        setAuteur(auteur);
        setAnneePublication(anneePublication);
        setGenre(genre);
        setConditionsConservation(conditionsConservation);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id <= 0) {
            throw new ValidationException("L'identifiant du livre doit etre positif.");
        }
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new ValidationException("L'ISBN est obligatoire.");
        }
        this.isbn = isbn;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new ValidationException("Le titre est obligatoire.");
        }
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        if (auteur == null || auteur.isBlank()) {
            throw new ValidationException("L'auteur est obligatoire.");
        }
        this.auteur = auteur;
    }

    public int getAnneePublication() {
        return anneePublication;
    }

    public void setAnneePublication(int anneePublication) {
        if (anneePublication < 1000) {
            throw new ValidationException("L'annee de publication est invalide.");
        }
        this.anneePublication = anneePublication;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.isBlank()) {
            throw new ValidationException("Le genre est obligatoire.");
        }
        this.genre = genre;
    }

    public ConditionsConservation getConditionsConservation() {
        return conditionsConservation;
    }

    public void setConditionsConservation(ConditionsConservation conditionsConservation) {
        if (conditionsConservation == null) {
            throw new ValidationException("Les conditions de conservation sont obligatoires.");
        }
        this.conditionsConservation = conditionsConservation;
    }

    @Override
    public String toString() {
        return "Livre{" +
                "id=" + id +
                ", isbn='" + isbn + '\'' +
                ", titre='" + titre + '\'' +
                ", auteur='" + auteur + '\'' +
                ", anneePublication=" + anneePublication +
                ", genre='" + genre + '\'' +
                '}';
    }
}
