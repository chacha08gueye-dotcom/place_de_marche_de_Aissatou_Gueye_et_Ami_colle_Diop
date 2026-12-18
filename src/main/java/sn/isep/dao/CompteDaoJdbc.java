package sn.isep.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import sn.isep.modele.Administrateur;
import sn.isep.modele.Client;
import sn.isep.modele.RoleUtilisateur;
import sn.isep.modele.Utilisateur;
import sn.isep.modele.Vendeur;
import sn.isep.util.Connexion;

public class CompteDaoJdbc implements CompteDao {
    @Override
    public Client creerClient(String nom, String email, String motDePasseHash,
            String telephone) throws SQLException {
        String sql = "INSERT INTO utilisateur "
                + "(nom, email, mot_de_passe, telephone, role, solde) "
                + "VALUES (?, ?, ?, ?, 'CLIENT', 100000)";

        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom);
            ps.setString(2, email);
            ps.setString(3, motDePasseHash);
            ps.setString(4, telephone);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException(
                            "La base n'a pas retourné l'identifiant du client.");
                }
                return new Client(keys.getInt(1), nom, email,
                        motDePasseHash, telephone,
                        new java.math.BigDecimal("100000"));
            }
        }
    }

    @Override
    public Optional<Utilisateur> trouverParEmail(String email)
            throws SQLException {
        String sql = "SELECT id, nom, email, mot_de_passe, telephone, role, solde "
                + "FROM utilisateur WHERE email = ?";

        try (Connection cn = Connexion.obtenirConnexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(lireUtilisateur(rs));
            }
        }
    }

    private Utilisateur lireUtilisateur(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nom = rs.getString("nom");
        String email = rs.getString("email");
        String hash = rs.getString("mot_de_passe");
        String telephone = rs.getString("telephone");
        RoleUtilisateur role = RoleUtilisateur.valueOf(rs.getString("role"));

        switch (role) {
            case CLIENT:
                return new Client(id, nom, email, hash, telephone,
                        rs.getBigDecimal("solde"));
            case VENDEUR:
                return new Vendeur(id, nom, email, hash, telephone);
            case ADMIN:
                return new Administrateur(id, nom, email, hash, telephone);
            default:
                throw new SQLException("Rôle utilisateur non pris en charge.");
        }
    }
}
