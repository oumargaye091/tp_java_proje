package service;

import model.Membre;
import repository.MembreRepository;

import java.util.List;

public class MembreService {
    private final MembreRepository membreRepository;

    public MembreService(MembreRepository membreRepository) {
        this.membreRepository = membreRepository;
    }

    public void inscrire(Membre membre) {
        membreRepository.save(membre);
    }

    public List<Membre> listerMembres() {
        return membreRepository.findAll();
    }
}
