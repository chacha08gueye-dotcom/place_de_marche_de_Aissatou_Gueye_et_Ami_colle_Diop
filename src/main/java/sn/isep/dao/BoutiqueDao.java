package sn.isep.dao;

import java.sql.SQLException;
import java.util.List;
import sn.isep.modele.Boutique;

public interface BoutiqueDao {
    Boutique ajouterBoutique(Boutique boutique) throws SQLException;

    List<Boutique> listerPourVendeur(int vendeurId) throws SQLException;

    List<Boutique> listerToutes() throws SQLException;

    boolean validerBoutique(int id) throws SQLException;

    boolean suspendreBoutique(int id) throws SQLException;

    boolean reactiverBoutique(int id) throws SQLException;
}
