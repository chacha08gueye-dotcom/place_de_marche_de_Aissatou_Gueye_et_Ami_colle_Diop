package sn.isep.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connexion {

  private static final String URL =
      "jdbc:mysql://localhost:3306/place_de_marche";

  private static final String USER = "root";

  private static final String PASSWORD = "";

  public static Connection obtenirConnexion() {

    try {
      Connection connexion = DriverManager.getConnection(
          URL, USER, PASSWORD);

      System.out.println("Connexion à MySQL réussie !");

      return connexion;

    } catch (SQLException e) {
      System.out.println("Erreur de connexion : " + e.getMessage());
      return null;
    }
  }
}
