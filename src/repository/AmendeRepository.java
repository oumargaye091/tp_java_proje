package repository;

import model.Amende;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AmendeRepository {
    public void save(Amende amende) {
        String sql = "INSERT INTO amende(id, emprunt_id, montant, payee, motif) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, amende.getId());
            statement.setLong(2, amende.getEmpruntId());
            statement.setBigDecimal(3, amende.getMontant());
            statement.setBoolean(4, amende.isPayee());
            statement.setString(5, amende.getMotif());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Amende amende) {
        String sql = "UPDATE amende SET payee = ? WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, amende.isPayee());
            statement.setLong(2, amende.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Amende> findAll() {
        String sql = "SELECT id, emprunt_id, montant, payee, motif FROM amende";
        List<Amende> amendes = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                amendes.add(map(resultSet));
            }
            return amendes;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Amende> findByEmpruntId(long empruntId) {
        String sql = "SELECT id, emprunt_id, montant, payee, motif FROM amende WHERE emprunt_id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, empruntId);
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

    private Amende map(ResultSet resultSet) throws SQLException {
        return new Amende(
                resultSet.getLong("id"),
                resultSet.getLong("emprunt_id"),
                resultSet.getBigDecimal("montant"),
                resultSet.getBoolean("payee"),
                resultSet.getString("motif")
        );
    }
}
