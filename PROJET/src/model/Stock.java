package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Stock {
    private final List<Exemplaire> exemplaires = new ArrayList<>();

    public List<Exemplaire> getExemplaires() {
        return Collections.unmodifiableList(exemplaires);
    }

    public void ajouterExemplaire(Exemplaire exemplaire) {
        exemplaires.add(exemplaire);
    }
}
