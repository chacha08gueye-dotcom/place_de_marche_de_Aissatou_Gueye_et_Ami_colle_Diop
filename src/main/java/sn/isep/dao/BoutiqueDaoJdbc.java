package sn.isep.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import sn.isep.modele.Boutique;
import sn.isep.modele.StatutBoutique;
import sn.isep.modele.Vendeur;
import sn.isep.util.Connexion;

public class BoutiqueDaoJdbc implements BoutiqueDao {
    @Override
    public Boutique ajouterBoutique(Boutique boutique) throws SQLException {
        String sql = "INSERT INTO boutique "
                + "(vendeur_id, nom, description, coordonnees_reversement, statut) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, boutique.getVendeur().getId());
            ps.setString(2, boutique.getNom());
            ps.setString(3, boutique.getDescription());
            ps.setString(4, boutique.getCoordonneesReversement());
            ps.setString(5, StatutBoutique.EN_ATTENTE.name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException(
                            "La base n'a pas retourné l'identifiant de la boutique.");
                }
                Boutique ajoutee = new Boutique(keys.getInt(1),
                        boutique.getVendeur(), boutique.getNom(),
                        boutique.getDescription(),
                        boutique.getCoordonneesReversement());
                ajoutee.setStatut(StatutBoutique.EN_ATTENTE);
                return ajoutee;
            }
        }
    }

    @Override
    public List<Boutique> listerPourVendeur(int vendeurId)
            throws SQLException {
        String sql = requeteListe() + " WHERE b.vendeur_id = ? ORDER BY b.id";
        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, vendeurId);
            return lireBoutiques(ps);
        }
    }

    @Override
    public List<Boutique> listerToutes() throws SQLException {
        String sql = requeteListe() + " ORDER BY b.id";
        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            return lireBoutiques(ps);
        }
    }

    @Override
    public boolean validerBoutique(int id) throws SQLException {
        return modifierStatut(id, StatutBoutique.EN_ATTENTE,
                StatutBoutique.VALIDE);
    }

    @Override
    public boolean suspendreBoutique(int id) throws SQLException {
        return modifierStatut(id, StatutBoutique.VALIDE,
                StatutBoutique.SUSPENDU);
    }

    @Override
    public boolean reactiverBoutique(int id) throws SQLException {
        return modifierStatut(id, StatutBoutique.SUSPENDU,
                StatutBoutique.VALIDE);
    }

    private boolean modifierStatut(int id, StatutBoutique statutActuel,
            StatutBoutique nouveauStatut) throws SQLException {
        String sql = "UPDATE boutique SET statut = ? "
                + "WHERE id = ? AND statut = ?";
        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nouveauStatut.name());
            ps.setInt(2, id);
            ps.setString(3, statutActuel.name());
            return ps.executeUpdate() == 1;
        }
    }

    private String requeteListe() {
        return "SELECT b.id, b.vendeur_id, b.nom, b.description, "
                + "b.coordonnees_reversement, b.statut, "
                + "u.nom AS vendeur_nom, u.email AS vendeur_email, "
                + "u.telephone AS vendeur_telephone "
                + "FROM boutique b JOIN utilisateur u ON u.id = b.vendeur_id";
    }

    private List<Boutique> lireBoutiques(PreparedStatement ps)
            throws SQLException {
        List<Boutique> boutiques = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vendeur vendeur = new Vendeur(
                        rs.getInt("vendeur_id"),
                        rs.getString("vendeur_nom"),
                        rs.getString("vendeur_email"),
                        null,
                        rs.getString("vendeur_telephone"));
                Boutique boutique = new Boutique(
                        rs.getInt("id"),
                        vendeur,
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getString("coordonnees_reversement"));
                boutique.setStatut(
                        StatutBoutique.valueOf(rs.getString("statut")));
                boutiques.add(boutique);
            }
        }
        return boutiques;
    }
}
