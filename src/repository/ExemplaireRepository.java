package repository;

import model.EtatExemplaire;
import model.Exemplaire;
import model.Livre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExemplaireRepository {
    private final LivreRepository livreRepository;

    public ExemplaireRepository(LivreRepository livreRepository) {
        this.livreRepository = livreRepository;
    }

    public void save(Exemplaire exemplaire) {
        String sql = "INSERT INTO exemplaire(id, code_barres, etat, disponible, livre_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, exemplaire.getId());
            statement.setString(2, exemplaire.getCodeBarres());
            statement.setString(3, exemplaire.getEtat().name());
            statement.setBoolean(4, exemplaire.isDisponible());
            statement.setLong(5, exemplaire.getLivre().getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Exemplaire exemplaire) {
        String sql = "UPDATE exemplaire SET etat = ?, disponible = ? WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, exemplaire.getEtat().name());
            statement.setBoolean(2, exemplaire.isDisponible());
            statement.setLong(3, exemplaire.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Exemplaire> findAll() {
        String sql = "SELECT id, code_barres, etat, disponible, livre_id FROM exemplaire";
        List<Exemplaire> exemplaires = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                exemplaires.add(map(resultSet));
            }
            return exemplaires;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Exemplaire> findById(long id) {
        String sql = "SELECT id, code_barres, etat, disponible, livre_id FROM exemplaire WHERE id = ?";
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

    private Exemplaire map(ResultSet resultSet) throws SQLException {
        Livre livre = livreRepository.findById(resultSet.getLong("livre_id")).orElseThrow();
        return new Exemplaire(
                resultSet.getLong("id"),
                resultSet.getString("code_barres"),
                livre,
                EtatExemplaire.valueOf(resultSet.getString("etat")),
                resultSet.getBoolean("disponible")
        );
    }
}
