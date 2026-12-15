package sn.isep;

import java.sql.Connection;
import sn.isep.util.Connexion;

public class TestConnexion {

  public static void main(String[] args) {

    try (Connection connexion = Connexion.obtenirConnexion()) {

      if (connexion != null) {
        System.out.println("La base de données est bien connectée !");
      } else {
        System.out.println("Échec de connexion !");
      }

    } catch (Exception e) {
      System.out.println("Erreur : " + e.getMessage());
    }
  }
}

