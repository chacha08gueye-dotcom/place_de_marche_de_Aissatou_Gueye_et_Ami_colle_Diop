package sn.isep.dao;

import java.sql.SQLException;
import java.util.List;
import sn.isep.modele.AdresseLivraison;

public interface AdresseLivraisonDao {
    List<AdresseLivraison> listerPourClient(int clientId) throws SQLException;

    AdresseLivraison ajouterPourClient(int clientId, AdresseLivraison adresse)
            throws SQLException;

    boolean definirParDefaut(int clientId, int adresseId) throws SQLException;

    boolean supprimerPourClient(int clientId, int adresseId) throws SQLException;
}
