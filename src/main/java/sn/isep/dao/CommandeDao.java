package sn.isep.dao;

import java.sql.SQLException;
import java.util.List;
import sn.isep.modele.LignePanier;
import sn.isep.modele.ReleveVendeur;
import sn.isep.modele.SuiviCommande;

public interface CommandeDao {
    int ajouterCommande(int clientId, int adresseId,
            List<LignePanier> lignes) throws SQLException;

    List<SuiviCommande> listerSuiviClient(int clientId) throws SQLException;

    List<SuiviCommande> listerSuiviVendeur(int vendeurId)
            throws SQLException;

    boolean expedierCommande(int commandeId, int vendeurId)
            throws SQLException;

    List<ReleveVendeur> listerReleveVendeur(int vendeurId)
            throws SQLException;
}
