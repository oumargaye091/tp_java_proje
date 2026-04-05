package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Catalogue {
    private final List<Livre> livres = new ArrayList<>();

    public List<Livre> getLivres() {
        return Collections.unmodifiableList(livres);
    }

    public void ajouterLivre(Livre livre) {
        livres.add(livre);
    }
}
