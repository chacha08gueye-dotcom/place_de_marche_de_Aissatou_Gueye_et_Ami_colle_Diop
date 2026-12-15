package sn.isep.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import sn.isep.modele.AdresseLivraison;
import sn.isep.util.Connexion;

public class AdresseLivraisonDaoJdbc implements AdresseLivraisonDao {
    @Override
    public List<AdresseLivraison> listerPourClient(int clientId)
            throws SQLException {
        String sql = "SELECT id, libelle, adresse, ville, telephone, par_defaut "
                + "FROM adresse_livraison WHERE client_id = ? ORDER BY id";
        List<AdresseLivraison> adresses = new ArrayList<>();

        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    adresses.add(lireAdresse(rs));
                }
            }
        }
        return adresses;
    }

    @Override
    public AdresseLivraison ajouterPourClient(int clientId,
            AdresseLivraison adresse) throws SQLException {
        String insertSql = "INSERT INTO adresse_livraison "
                + "(client_id, libelle, adresse, ville, telephone, par_defaut) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String clearDefaultSql =
                "UPDATE adresse_livraison SET par_defaut = FALSE "
                        + "WHERE client_id = ?";

        try (Connection cn = Connexion.obtenirConnexion()) {
            cn.setAutoCommit(false);
            try {
                verrouillerClient(cn, clientId);
                boolean parDefaut =
                        adresse.isParDefaut() || !aUneAdresseParDefaut(cn, clientId);

                if (parDefaut) {
                    try (PreparedStatement ps =
                            cn.prepareStatement(clearDefaultSql)) {
                        ps.setInt(1, clientId);
                        ps.executeUpdate();
                    }
                }

                int id;
                try (PreparedStatement ps = cn.prepareStatement(insertSql,
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, clientId);
                    ps.setString(2, adresse.getLibelle());
                    ps.setString(3, adresse.getAdresse());
                    ps.setString(4, adresse.getVille());
                    ps.setString(5, adresse.getTelephone());
                    ps.setBoolean(6, parDefaut);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "La base n'a pas retourné l'identifiant de l'adresse.");
                        }
                        id = keys.getInt(1);
                    }
                }

                cn.commit();
                return new AdresseLivraison(id, adresse.getLibelle(),
                        adresse.getAdresse(), adresse.getVille(),
                        adresse.getTelephone(), parDefaut);
            } catch (SQLException | RuntimeException e) {
                annuler(cn, e);
                throw e;
            }
        }
    }

    @Override
    public boolean definirParDefaut(int clientId, int adresseId)
            throws SQLException {
        String existeSql = "SELECT id FROM adresse_livraison "
                + "WHERE id = ? AND client_id = ? FOR UPDATE";
        String clearSql = "UPDATE adresse_livraison SET par_defaut = FALSE "
                + "WHERE client_id = ?";
        String setSql = "UPDATE adresse_livraison SET par_defaut = TRUE "
                + "WHERE id = ? AND client_id = ?";

        try (Connection cn = Connexion.obtenirConnexion()) {
            cn.setAutoCommit(false);
            try {
                verrouillerClient(cn, clientId);
                try (PreparedStatement ps = cn.prepareStatement(existeSql)) {
                    ps.setInt(1, adresseId);
                    ps.setInt(2, clientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            cn.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps = cn.prepareStatement(clearSql)) {
                    ps.setInt(1, clientId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(setSql)) {
                    ps.setInt(1, adresseId);
                    ps.setInt(2, clientId);
                    ps.executeUpdate();
                }
                cn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                annuler(cn, e);
                throw e;
            }
        }
    }

    @Override
    public boolean supprimerPourClient(int clientId, int adresseId)
            throws SQLException {
        String selectSql = "SELECT par_defaut FROM adresse_livraison "
                + "WHERE id = ? AND client_id = ? FOR UPDATE";
        String deleteSql = "DELETE FROM adresse_livraison "
                + "WHERE id = ? AND client_id = ?";
        String prochaineSql = "SELECT id FROM adresse_livraison "
                + "WHERE client_id = ? ORDER BY id LIMIT 1";
        String defaultSql = "UPDATE adresse_livraison SET par_defaut = TRUE "
                + "WHERE id = ? AND client_id = ?";

        try (Connection cn = Connexion.obtenirConnexion()) {
            cn.setAutoCommit(false);
            try {
                verrouillerClient(cn, clientId);
                boolean etaitParDefaut;
                try (PreparedStatement ps = cn.prepareStatement(selectSql)) {
                    ps.setInt(1, adresseId);
                    ps.setInt(2, clientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            cn.rollback();
                            return false;
                        }
                        etaitParDefaut = rs.getBoolean("par_defaut");
                    }
                }

                try (PreparedStatement ps = cn.prepareStatement(deleteSql)) {
                    ps.setInt(1, adresseId);
                    ps.setInt(2, clientId);
                    ps.executeUpdate();
                }

                if (etaitParDefaut) {
                    try (PreparedStatement ps =
                            cn.prepareStatement(prochaineSql)) {
                        ps.setInt(1, clientId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                try (PreparedStatement update =
                                        cn.prepareStatement(defaultSql)) {
                                    update.setInt(1, rs.getInt("id"));
                                    update.setInt(2, clientId);
                                    update.executeUpdate();
                                }
                            }
                        }
                    }
                }

                cn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                annuler(cn, e);
                throw e;
            }
        }
    }

    private void verrouillerClient(Connection cn, int clientId)
            throws SQLException {
        String sql = "SELECT id FROM utilisateur "
                + "WHERE id = ? AND role = 'CLIENT' FOR UPDATE";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "Le client demandé n'existe pas.");
                }
            }
        }
    }

    private boolean aUneAdresseParDefaut(Connection cn, int clientId)
            throws SQLException {
        String sql = "SELECT 1 FROM adresse_livraison "
                + "WHERE client_id = ? AND par_defaut = TRUE LIMIT 1";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private AdresseLivraison lireAdresse(ResultSet rs) throws SQLException {
        return new AdresseLivraison(
                rs.getInt("id"),
                rs.getString("libelle"),
                rs.getString("adresse"),
                rs.getString("ville"),
                rs.getString("telephone"),
                rs.getBoolean("par_defaut"));
    }

    private void annuler(Connection cn, Exception cause) {
        try {
            cn.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }
}
