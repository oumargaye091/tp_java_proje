package repository;

import model.Membre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MembreRepository {
    public void save(Membre membre) {
        String sql = "INSERT INTO membre(id, numero_adherent, nom_complet, email, actif) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, membre.getId());
            statement.setString(2, membre.getNumeroAdherent());
            statement.setString(3, membre.getNomComplet());
            statement.setString(4, membre.getEmail());
            statement.setBoolean(5, membre.isActif());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Membre> findAll() {
        String sql = "SELECT id, numero_adherent, nom_complet, email, actif FROM membre";
        List<Membre> membres = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                membres.add(map(resultSet));
            }
            return membres;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Membre> findById(long id) {
        String sql = "SELECT id, numero_adherent, nom_complet, email, actif FROM membre WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(map(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Membre map(ResultSet resultSet) throws SQLException {
        return new Membre(
                resultSet.getLong("id"),
                resultSet.getString("numero_adherent"),
                resultSet.getString("nom_complet"),
                resultSet.getString("email"),
                resultSet.getBoolean("actif")
        );
    }
}
