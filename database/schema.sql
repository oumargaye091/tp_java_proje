CREATE TABLE livre (
    id INTEGER PRIMARY KEY,
    isbn TEXT NOT NULL,
    titre TEXT NOT NULL,
    auteur TEXT NOT NULL,
    annee_publication INTEGER NOT NULL,
    genre TEXT NOT NULL,
    temp_min REAL NOT NULL,
    temp_max REAL NOT NULL,
    humidite_min REAL NOT NULL,
    humidite_max REAL NOT NULL
);

CREATE TABLE exemplaire (
    id INTEGER PRIMARY KEY,
    code_barres TEXT NOT NULL,
    etat TEXT NOT NULL,
    disponible BOOLEAN NOT NULL,
    livre_id INTEGER NOT NULL
);

CREATE TABLE membre (
    id INTEGER PRIMARY KEY,
    numero_adherent TEXT NOT NULL,
    nom_complet TEXT NOT NULL,
    email TEXT NOT NULL,
    actif BOOLEAN NOT NULL
);

CREATE TABLE emprunt (
    id INTEGER PRIMARY KEY,
    membre_id INTEGER NOT NULL,
    exemplaire_id INTEGER NOT NULL,
    date_emprunt TEXT NOT NULL,
    date_echeance TEXT NOT NULL,
    date_retour TEXT,
    statut TEXT NOT NULL
);

CREATE TABLE amende (
    id INTEGER PRIMARY KEY,
    emprunt_id INTEGER NOT NULL,
    montant DECIMAL NOT NULL,
    payee BOOLEAN NOT NULL,
    motif TEXT NOT NULL
);

CREATE TABLE caisse (
    id INTEGER PRIMARY KEY,
    solde DECIMAL NOT NULL,
    total_encaissements DECIMAL NOT NULL
);
