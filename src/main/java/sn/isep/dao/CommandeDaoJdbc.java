package sn.isep.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import sn.isep.modele.LignePanier;
import sn.isep.modele.ReleveVendeur;
import sn.isep.modele.SuiviCommande;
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
                insererPaiement(cn, commandeId, total);
                insererCommissions(cn, commandeId);
                insererExpeditions(cn, commandeId);
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE commande SET statut = 'PAYEE' "
                                + "WHERE id = ?")) {
                    ps.setInt(1, commandeId);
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

    @Override
    public List<SuiviCommande> listerSuiviClient(int clientId)
            throws SQLException {
        String sql = "SELECT c.id, c.total, c.statut, "
                + "COALESCE(p.statut, 'NON_PAYE') AS statut_paiement, "
                + "CASE WHEN COUNT(e.id) = 0 THEN 'EN_PREPARATION' "
                + "WHEN SUM(e.statut = 'EXPEDIEE') = COUNT(e.id) "
                + "THEN 'EXPEDIEE' ELSE 'EN_PREPARATION' END "
                + "AS statut_expedition, "
                + "COALESCE(MIN(e.numero_suivi), '') AS numero_suivi, "
                + "c.date_creation FROM commande c "
                + "LEFT JOIN paiement p ON p.commande_id = c.id "
                + "LEFT JOIN expedition e ON e.commande_id = c.id "
                + "WHERE c.client_id = ? "
                + "GROUP BY c.id, c.total, c.statut, p.statut, "
                + "c.date_creation ORDER BY c.date_creation DESC";
        return executerSuivi(sql, clientId);
    }

    @Override
    public List<SuiviCommande> listerSuiviVendeur(int vendeurId)
            throws SQLException {
        String sql = "SELECT DISTINCT c.id, c.total, c.statut, "
                + "COALESCE(p.statut, 'NON_PAYE') AS statut_paiement, "
                + "e.statut AS statut_expedition, e.numero_suivi, "
                + "c.date_creation FROM commande c "
                + "JOIN ligne_commande lc ON lc.commande_id = c.id "
                + "JOIN offre o ON o.id = lc.offre_id "
                + "JOIN boutique b ON b.id = o.boutique_id "
                + "LEFT JOIN paiement p ON p.commande_id = c.id "
                + "JOIN expedition e ON e.commande_id = c.id "
                + "AND e.vendeur_id = b.vendeur_id "
                + "WHERE b.vendeur_id = ? "
                + "ORDER BY c.date_creation DESC";
        return executerSuivi(sql, vendeurId);
    }

    @Override
    public boolean expedierCommande(int commandeId, int vendeurId)
            throws SQLException {
        try (Connection cn = Connexion.obtenirConnexion()) {
            cn.setAutoCommit(false);
            try {
                int miseAJour;
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE expedition SET statut = 'EXPEDIEE', "
                                + "date_expedition = CURRENT_TIMESTAMP "
                                + "WHERE commande_id = ? AND vendeur_id = ? "
                                + "AND statut = 'EN_PREPARATION'")) {
                    ps.setInt(1, commandeId);
                    ps.setInt(2, vendeurId);
                    miseAJour = ps.executeUpdate();
                }
                if (miseAJour == 0) {
                    cn.rollback();
                    return false;
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE commande c SET c.statut = 'EXPEDIEE' "
                                + "WHERE c.id = ? AND NOT EXISTS ("
                                + "SELECT 1 FROM expedition e "
                                + "WHERE e.commande_id = ? "
                                + "AND e.statut <> 'EXPEDIEE')")) {
                    ps.setInt(1, commandeId);
                    ps.setInt(2, commandeId);
                    ps.executeUpdate();
                }
                cn.commit();
                return true;
            } catch (SQLException | RuntimeException erreur) {
                annuler(cn, erreur);
                throw erreur;
            }
        }
    }

    @Override
    public List<ReleveVendeur> listerReleveVendeur(int vendeurId)
            throws SQLException {
        String sql = "SELECT c.id AS commande_id, c.date_creation, "
                + "co.montant_commission + co.montant_net AS ventes, "
                + "co.montant_commission, co.montant_net "
                + "FROM commission co "
                + "JOIN commande c ON c.id = co.commande_id "
                + "WHERE co.vendeur_id = ? "
                + "ORDER BY c.date_creation DESC";
        List<ReleveVendeur> releve = new ArrayList<>();
        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, vendeurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp date = rs.getTimestamp("date_creation");
                    releve.add(new ReleveVendeur(
                            rs.getInt("commande_id"),
                            date == null
                                    ? LocalDateTime.now()
                                    : date.toLocalDateTime(),
                            rs.getBigDecimal("ventes"),
                            rs.getBigDecimal("montant_commission"),
                            rs.getBigDecimal("montant_net")));
                }
            }
        }
        return releve;
    }

    private void insererPaiement(Connection cn, int commandeId,
            BigDecimal montant) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO paiement "
                        + "(commande_id, mode, montant, statut) "
                        + "VALUES (?, 'TEST', ?, 'PAYE')")) {
            ps.setInt(1, commandeId);
            ps.setBigDecimal(2, montant);
            ps.executeUpdate();
        }
    }

    private void insererCommissions(Connection cn, int commandeId)
            throws SQLException {
        String sql = "INSERT INTO commission "
                + "(commande_id, vendeur_id, taux, "
                + "montant_commission, montant_net) "
                + "SELECT ?, b.vendeur_id, 5.00, "
                + "SUM(lc.sous_total) * 0.05, "
                + "SUM(lc.sous_total) * 0.95 "
                + "FROM ligne_commande lc "
                + "JOIN offre o ON o.id = lc.offre_id "
                + "JOIN boutique b ON b.id = o.boutique_id "
                + "WHERE lc.commande_id = ? "
                + "GROUP BY b.vendeur_id";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, commandeId);
            ps.setInt(2, commandeId);
            ps.executeUpdate();
        }
    }

    private void insererExpeditions(Connection cn, int commandeId)
            throws SQLException {
        String sql = "INSERT INTO expedition "
                + "(commande_id, vendeur_id, statut, numero_suivi) "
                + "SELECT ?, b.vendeur_id, 'EN_PREPARATION', "
                + "CONCAT('TRK-', ?, '-', b.vendeur_id) "
                + "FROM ligne_commande lc "
                + "JOIN offre o ON o.id = lc.offre_id "
                + "JOIN boutique b ON b.id = o.boutique_id "
                + "WHERE lc.commande_id = ? "
                + "GROUP BY b.vendeur_id";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, commandeId);
            ps.setInt(2, commandeId);
            ps.setInt(3, commandeId);
            ps.executeUpdate();
        }
    }

    private List<SuiviCommande> executerSuivi(String sql, int identifiant)
            throws SQLException {
        List<SuiviCommande> suivis = new ArrayList<>();
        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, identifiant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    suivis.add(lireSuivi(rs));
                }
            }
        }
        return suivis;
    }

    private SuiviCommande lireSuivi(ResultSet rs) throws SQLException {
        Timestamp date = rs.getTimestamp("date_creation");
        LocalDateTime dateCreation = date == null
                ? LocalDateTime.now() : date.toLocalDateTime();
        return new SuiviCommande(
                rs.getInt("id"),
                rs.getBigDecimal("total"),
                rs.getString("statut"),
                rs.getString("statut_paiement"),
                rs.getString("statut_expedition"),
                rs.getString("numero_suivi"),
                dateCreation);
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
