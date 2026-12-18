package sn.isep.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import sn.isep.modele.LignePanier;
import sn.isep.service.SoldeInsuffisantException;
import sn.isep.service.StockInsuffisantException;
import sn.isep.util.Connexion;

public class CommandeDaoJdbc implements CommandeDao {
    @Override
    public int ajouterCommande(int clientId, int adresseId,
            List<LignePanier> lignes) throws SQLException {
        String commandeSql = "INSERT INTO commande "
                + "(client_id, adresse_id, total) VALUES (?, ?, ?)";
        String ligneSql = "INSERT INTO ligne_commande "
                + "(commande_id, offre_id, nom_produit, nom_boutique, "
                + "prix_unitaire, quantite, sous_total) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = Connexion.obtenirConnexion()) {
            cn.setAutoCommit(false);
            try {
                Map<Integer, BigDecimal> prixParOffre = new HashMap<>();
                BigDecimal solde = verrouillerSolde(cn, clientId);
                BigDecimal total = verifierStock(
                        cn, lignes, prixParOffre);
                if (solde.compareTo(total) < 0) {
                    throw new SoldeInsuffisantException(
                            "Votre solde est insuffisant pour cette commande.");
                }

                int commandeId;
                try (PreparedStatement ps = cn.prepareStatement(
                        commandeSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, clientId);
                    ps.setInt(2, adresseId);
                    ps.setBigDecimal(3, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "La base n'a pas retourné l'identifiant de la commande.");
                        }
                        commandeId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = cn.prepareStatement(ligneSql)) {
                    for (LignePanier ligne : lignes) {
                        ps.setInt(1, commandeId);
                        ps.setInt(2, ligne.getOffre().getId());
                        ps.setString(3,
                                ligne.getOffre().getProduit().getNom());
                        ps.setString(4,
                                ligne.getOffre().getBoutique().getNom());
                        BigDecimal prix =
                                prixParOffre.get(ligne.getOffre().getId());
                        ps.setBigDecimal(5, prix);
                        ps.setInt(6, ligne.getQuantite());
                        ps.setBigDecimal(7, prix.multiply(
                                BigDecimal.valueOf(ligne.getQuantite())));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE utilisateur SET solde = solde - ? "
                                + "WHERE id = ?")) {
                    ps.setBigDecimal(1, total);
                    ps.setInt(2, clientId);
                    ps.executeUpdate();
                }
                cn.commit();
                return commandeId;
            } catch (SQLException | RuntimeException e) {
                annuler(cn, e);
                throw e;
            }
        }
    }

    private BigDecimal verrouillerSolde(Connection cn, int clientId)
                throws SQLException {
            String sql = "SELECT solde FROM utilisateur "
                    + "WHERE id = ? AND role = 'CLIENT' FOR UPDATE";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, clientId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Le client demandé n'existe pas.");
                    }
                    return rs.getBigDecimal("solde");
                }
            }
        }

    private BigDecimal verifierStock(Connection cn,
                List<LignePanier> lignes,
                Map<Integer, BigDecimal> prixParOffre) throws SQLException {
            String selectSql = "SELECT prix, stock FROM offre "
                    + "WHERE id = ? FOR UPDATE";
            String updateSql = "UPDATE offre SET stock = stock - ? "
                    + "WHERE id = ?";
            BigDecimal total = BigDecimal.ZERO;

            for (LignePanier ligne : lignes) {
                int offreId = ligne.getOffre().getId();
                int quantite = ligne.getQuantite();
                try (PreparedStatement select = cn.prepareStatement(selectSql)) {
                    select.setInt(1, offreId);
                    try (ResultSet rs = select.executeQuery()) {
                        if (!rs.next()) {
                            throw new StockInsuffisantException(
                                    "Cette offre n'existe plus.");
                        }
                        int stock = rs.getInt("stock");
                        if (stock < quantite) {
                            throw new StockInsuffisantException(
                                    "Le stock disponible est insuffisant.");
                        }
                        BigDecimal prix = rs.getBigDecimal("prix");
                        prixParOffre.put(offreId, prix);
                        total = total.add(prix.multiply(
                                BigDecimal.valueOf(quantite)));
                    }
                }
                try (PreparedStatement update = cn.prepareStatement(updateSql)) {
                    update.setInt(1, quantite);
                    update.setInt(2, offreId);
                    update.executeUpdate();
                }
            }
            return total;
        }

    private void annuler(Connection cn, Exception cause) {
        try {
            cn.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }
}
