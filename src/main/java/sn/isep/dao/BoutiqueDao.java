package sn.isep.dao;

import sn.isep.modele.Boutique;
import sn.isep.modele.StatutBoutique;
import sn.isep.util.Connexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BoutiqueDao {

  // Demander l'ouverture d'une boutique
  public boolean ajouterBoutique(Boutique boutique) {
    String sql = "INSERT INTO boutique "
        + "(vendeur_id, nom, description, adresse, statut) "
        + "VALUES (?, ?, ?, ?, ?)";

    try (Connection cn = Connexion.obtenirConnexion()) {
      if (cn == null) return false;

      try (PreparedStatement ps = cn.prepareStatement(sql)) {
        ps.setInt(1, boutique.getVendeur().getId());
        ps.setString(2, boutique.getNom());
        ps.setString(3, boutique.getDescription());
        ps.setString(4, boutique.getCoordonneesReversement());
        ps.setString(5, StatutBoutique.EN_ATTENTE.name());

        return ps.executeUpdate() > 0;
      }
    } catch (SQLException e) {
      System.out.println("Erreur ajout boutique : " + e.getMessage());
      return false;
    }
  }

  // Valider une boutique
  public boolean validerBoutique(int id) {
    return modifierStatut(id, StatutBoutique.VALIDE);
  }

  // Suspendre une boutique
  public boolean suspendreBoutique(int id) {
    return modifierStatut(id, StatutBoutique.SUSPENDU);
  }

  // Réactiver une boutique
  public boolean reactiverBoutique(int id) {
    return modifierStatut(id, StatutBoutique.VALIDE);
  }

  private boolean modifierStatut(int id, StatutBoutique statut) {
    String sql = "UPDATE boutique SET statut = ? WHERE id = ?";

    try (Connection cn = Connexion.obtenirConnexion()) {
      if (cn == null) return false;

      try (PreparedStatement ps = cn.prepareStatement(sql)) {
        ps.setString(1, statut.name());
        ps.setInt(2, id);

        return ps.executeUpdate() > 0;
      }
    } catch (SQLException e) {
      System.out.println("Erreur modification statut boutique : "
          + e.getMessage());
      return false;
    }
  }
}
