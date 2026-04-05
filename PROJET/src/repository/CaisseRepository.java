package repository;

import model.Caisse;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class CaisseRepository {
    public void save(Caisse caisse) {
        String sql = "INSERT INTO caisse(id, solde, total_encaissements) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, caisse.getId());
            statement.setBigDecimal(2, caisse.getSolde());
            statement.setBigDecimal(3, caisse.getTotalEncaissements());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Caisse caisse) {
        String sql = "UPDATE caisse SET solde = ?, total_encaissements = ? WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, caisse.getSolde());
            statement.setBigDecimal(2, caisse.getTotalEncaissements());
            statement.setLong(3, caisse.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Caisse> findById(long id) {
        String sql = "SELECT id, solde, total_encaissements FROM caisse WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(new Caisse(
                            resultSet.getLong("id"),
                            resultSet.getBigDecimal("solde"),
                            resultSet.getBigDecimal("total_encaissements")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Caisse getOrCreateDefault() {
        return findById(1L).orElseGet(() -> {
            Caisse caisse = new Caisse(1L, BigDecimal.ZERO, BigDecimal.ZERO);
            save(caisse);
            return caisse;
        });
    }
}
