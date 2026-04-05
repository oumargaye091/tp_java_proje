package service;

import model.Catalogue;
import model.Livre;
import repository.LivreRepository;

import java.util.List;

public class CatalogueService {
    private final Catalogue catalogue;
    private final LivreRepository livreRepository;

    public CatalogueService(Catalogue catalogue, LivreRepository livreRepository) {
        this.catalogue = catalogue;
        this.livreRepository = livreRepository;
    }

    public void ajouterLivre(Livre livre) {
        catalogue.ajouterLivre(livre);
        livreRepository.save(livre);
    }

    public List<Livre> listerLivres() {
        return livreRepository.findAll();
    }
}
