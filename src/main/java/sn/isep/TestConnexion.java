package sn.isep;

import java.sql.Connection;
import java.sql.SQLException;
import sn.isep.util.Connexion;

public class TestConnexion {

  public static void main(String[] args) {

    try (Connection connexion = Connexion.obtenirConnexion()) {
      System.out.println("La base de données est bien connectée !");
    } catch (SQLException e) {
      System.out.println("Erreur : " + e.getMessage());
    }
  }
}

