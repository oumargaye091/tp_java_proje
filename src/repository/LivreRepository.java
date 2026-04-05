package repository;

import model.ConditionsConservation;
import model.Livre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LivreRepository {
    public void save(Livre livre) {
        String sql = "INSERT INTO livre(id, isbn, titre, auteur, annee_publication, genre, temp_min, temp_max, humidite_min, humidite_max) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, livre.getId());
            statement.setString(2, livre.getIsbn());
            statement.setString(3, livre.getTitre());
            statement.setString(4, livre.getAuteur());
            statement.setInt(5, livre.getAnneePublication());
            statement.setString(6, livre.getGenre());
            statement.setDouble(7, livre.getConditionsConservation().getTemperatureMin());
            statement.setDouble(8, livre.getConditionsConservation().getTemperatureMax());
            statement.setDouble(9, livre.getConditionsConservation().getHumiditeMin());
            statement.setDouble(10, livre.getConditionsConservation().getHumiditeMax());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Livre> findAll() {
        String sql = "SELECT id, isbn, titre, auteur, annee_publication, genre, temp_min, temp_max, humidite_min, humidite_max FROM livre";
        List<Livre> livres = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                livres.add(map(resultSet));
            }
            return livres;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Livre> findById(long id) {
        String sql = "SELECT id, isbn, titre, auteur, annee_publication, genre, temp_min, temp_max, humidite_min, humidite_max FROM livre WHERE id = ?";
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

    private Livre map(ResultSet resultSet) throws SQLException {
        ConditionsConservation conditions = new ConditionsConservation(
                ((Number) resultSet.getObject("temp_min")).doubleValue(),
                ((Number) resultSet.getObject("temp_max")).doubleValue(),
                ((Number) resultSet.getObject("humidite_min")).doubleValue(),
                ((Number) resultSet.getObject("humidite_max")).doubleValue()
        );
        return new Livre(
                resultSet.getLong("id"),
                resultSet.getString("isbn"),
                resultSet.getString("titre"),
                resultSet.getString("auteur"),
                resultSet.getInt("annee_publication"),
                resultSet.getString("genre"),
                conditions
        );
    }
}
