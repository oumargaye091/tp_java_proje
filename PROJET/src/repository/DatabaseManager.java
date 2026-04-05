package repository;

import exception.PersistenceException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static boolean initialized;

    private DatabaseManager() {
    }

    public static Connection getConnection() {
        initialize();
        try {
            Connection connection = DriverManager.getConnection(DatabaseConfig.URL);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            return connection;
        } catch (SQLException e) {
            throw new PersistenceException("Impossible d'ouvrir la connexion JDBC.", e);
        }
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        try {
            Class.forName("org.sqlite.JDBC");
            try (Connection connection = DriverManager.getConnection(DatabaseConfig.URL);
                 Statement statement = connection.createStatement()) {
                statement.executeUpdate("PRAGMA foreign_keys = ON");
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS livre (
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
                        )
                        """);
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS exemplaire (
                            id INTEGER PRIMARY KEY,
                            code_barres TEXT NOT NULL,
                            etat TEXT NOT NULL,
                            disponible BOOLEAN NOT NULL,
                            livre_id INTEGER NOT NULL,
                            FOREIGN KEY (livre_id) REFERENCES livre(id)
                        )
                        """);
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS membre (
                            id INTEGER PRIMARY KEY,
                            numero_adherent TEXT NOT NULL,
                            nom_complet TEXT NOT NULL,
                            email TEXT NOT NULL,
                            actif BOOLEAN NOT NULL
                        )
                        """);
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS emprunt (
                            id INTEGER PRIMARY KEY,
                            membre_id INTEGER NOT NULL,
                            exemplaire_id INTEGER NOT NULL,
                            date_emprunt TEXT NOT NULL,
                            date_echeance TEXT NOT NULL,
                            date_retour TEXT,
                            statut TEXT NOT NULL,
                            FOREIGN KEY (membre_id) REFERENCES membre(id),
                            FOREIGN KEY (exemplaire_id) REFERENCES exemplaire(id)
                        )
                        """);
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS amende (
                            id INTEGER PRIMARY KEY,
                            emprunt_id INTEGER NOT NULL,
                            montant DECIMAL NOT NULL,
                            payee BOOLEAN NOT NULL,
                            motif TEXT NOT NULL,
                            FOREIGN KEY (emprunt_id) REFERENCES emprunt(id)
                        )
                        """);
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS caisse (
                            id INTEGER PRIMARY KEY,
                            solde DECIMAL NOT NULL,
                            total_encaissements DECIMAL NOT NULL
                        )
                        """);
            }
            initialized = true;
        } catch (ClassNotFoundException | SQLException e) {
            throw new PersistenceException("Impossible d'initialiser la base de donnees.", e);
        }
    }

    public static long findGlobalMaxId() {
        initialize();
        String sql = """
                SELECT MAX(max_id) AS global_max
                FROM (
                    SELECT COALESCE(MAX(id), 0) AS max_id FROM livre
                    UNION ALL
                    SELECT COALESCE(MAX(id), 0) AS max_id FROM exemplaire
                    UNION ALL
                    SELECT COALESCE(MAX(id), 0) AS max_id FROM membre
                    UNION ALL
                    SELECT COALESCE(MAX(id), 0) AS max_id FROM emprunt
                    UNION ALL
                    SELECT COALESCE(MAX(id), 0) AS max_id FROM amende
                    UNION ALL
                    SELECT COALESCE(MAX(id), 0) AS max_id FROM caisse
                )
                """;
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (resultSet.next()) {
                return resultSet.getLong("global_max");
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenceException("Impossible de lire l'identifiant maximum en base.", e);
        }
    }
}
