package sn.isep.dao;

import java.sql.SQLException;
import java.util.List;
import sn.isep.modele.LignePanier;

public interface CommandeDao {
    int ajouterCommande(int clientId, int adresseId,
            List<LignePanier> lignes) throws SQLException;
}
