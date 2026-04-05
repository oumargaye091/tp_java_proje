package repository;

import model.Emprunt;
import model.Exemplaire;
import model.Membre;
import model.StatutEmprunt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpruntRepository {
    private final MembreRepository membreRepository;
    private final ExemplaireRepository exemplaireRepository;

    public EmpruntRepository(MembreRepository membreRepository, ExemplaireRepository exemplaireRepository) {
        this.membreRepository = membreRepository;
        this.exemplaireRepository = exemplaireRepository;
    }

    public void save(Emprunt emprunt) {
        String sql = "INSERT INTO emprunt(id, membre_id, exemplaire_id, date_emprunt, date_echeance, date_retour, statut) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, emprunt.getId());
            statement.setLong(2, emprunt.getMembre().getId());
            statement.setLong(3, emprunt.getExemplaire().getId());
            statement.setString(4, emprunt.getDateEmprunt().toString());
            statement.setString(5, emprunt.getDateEcheance().toString());
            statement.setString(6, emprunt.getDateRetour() == null ? null : emprunt.getDateRetour().toString());
            statement.setString(7, emprunt.getStatut().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Emprunt emprunt) {
        String sql = "UPDATE emprunt SET date_retour = ?, statut = ? WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, emprunt.getDateRetour() == null ? null : emprunt.getDateRetour().toString());
            statement.setString(2, emprunt.getStatut().name());
            statement.setLong(3, emprunt.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Emprunt> findAll() {
        String sql = "SELECT id, membre_id, exemplaire_id, date_emprunt, date_echeance, date_retour, statut FROM emprunt";
        List<Emprunt> emprunts = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                emprunts.add(map(resultSet));
            }
            return emprunts;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Emprunt> findById(long id) {
        String sql = "SELECT id, membre_id, exemplaire_id, date_emprunt, date_echeance, date_retour, statut FROM emprunt WHERE id = ?";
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

    public Optional<Emprunt> findActiveByExemplaireId(long exemplaireId) {
        String sql = "SELECT id, membre_id, exemplaire_id, date_emprunt, date_echeance, date_retour, statut FROM emprunt WHERE exemplaire_id = ? AND statut = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, exemplaireId);
            statement.setString(2, StatutEmprunt.ACTIF.name());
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

    private Emprunt map(ResultSet resultSet) throws SQLException {
        Membre membre = membreRepository.findById(resultSet.getLong("membre_id")).orElseThrow();
        Exemplaire exemplaire = exemplaireRepository.findById(resultSet.getLong("exemplaire_id")).orElseThrow();
        String dateRetour = resultSet.getString("date_retour");
        return new Emprunt(
                resultSet.getLong("id"),
                membre,
                exemplaire,
                LocalDate.parse(resultSet.getString("date_emprunt")),
                LocalDate.parse(resultSet.getString("date_echeance")),
                dateRetour == null ? null : LocalDate.parse(dateRetour),
                StatutEmprunt.valueOf(resultSet.getString("statut")),
                null
        );
    }
}
