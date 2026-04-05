package service;

import model.Exemplaire;
import model.Stock;
import repository.ExemplaireRepository;

import java.util.List;

public class StockService {
    private final Stock stock;
    private final ExemplaireRepository exemplaireRepository;

    public StockService(Stock stock, ExemplaireRepository exemplaireRepository) {
        this.stock = stock;
        this.exemplaireRepository = exemplaireRepository;
    }

    public void ajouterExemplaire(Exemplaire exemplaire) {
        stock.ajouterExemplaire(exemplaire);
        exemplaireRepository.save(exemplaire);
    }

    public void mettreAJour(Exemplaire exemplaire) {
        exemplaireRepository.update(exemplaire);
    }

    public List<Exemplaire> listerExemplaires() {
        return exemplaireRepository.findAll();
    }
}
