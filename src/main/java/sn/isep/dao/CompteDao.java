package sn.isep.dao;

import java.sql.SQLException;
import java.util.Optional;
import sn.isep.modele.Client;
import sn.isep.modele.Utilisateur;

public interface CompteDao {
    Client creerClient(String nom, String email, String motDePasseHash,
            String telephone) throws SQLException;

    Optional<Utilisateur> trouverParEmail(String email) throws SQLException;
}
