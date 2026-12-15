
package sn.isep.dao;

import sn.isep.modele.Client;
import sn.isep.util.Connexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDao {

  // Ajouter un client
  public boolean ajouterClient(Client client) {

    String sql = "INSERT INTO utilisateur "
        + "(nom, prenom, email, mot_de_passe, telephone, role) "
        + "VALUES (?, '', ?, ?, ?, 'CLIENT')";

    try (Connection cn = Connexion.obtenirConnexion();
      PreparedStatement ps = cn.prepareStatement(sql)) {

      if (cn == null) return false;

      ps.setString(1, client.getNom());
      ps.setString(2, client.getEmail());
      ps.setString(3, client.getMotDePasseHash());
      ps.setString(4, client.getTelephone());

      return ps.executeUpdate() > 0;

    } catch (SQLException e) {
      System.out.println("Erreur ajout client : " + e.getMessage());
      return false;
    }
  }

  // Rechercher un client par ID
  public Client rechercherClient(int id) {

    String sql = "SELECT * FROM utilisateur "
        + "WHERE id = ? AND role = 'CLIENT'";

    try (Connection cn = Connexion.obtenirConnexion()) {

      if (cn == null) return null;

      try (PreparedStatement ps = cn.prepareStatement(sql)) {
        ps.setInt(1, id);

        try (ResultSet rs = ps.executeQuery()) {

          if (rs.next()) {
            return new Client(
              rs.getInt("id"),
              rs.getString("nom"),
              rs.getString("email"),
              rs.getString("mot_de_passe"),
              rs.getString("telephone")
            );
          }
        }
      }

    } catch (SQLException e) {
      System.out.println("Erreur recherche : " + e.getMessage());
    }

    return null;
  }

  // Lister tous les clients
  public List<Client> listerClients() {

    List<Client> clients = new ArrayList<>();

    String sql = "SELECT * FROM utilisateur WHERE role = 'CLIENT'";

    try (Connection cn = Connexion.obtenirConnexion()) {

      if (cn == null) return clients;

      try (PreparedStatement ps = cn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
          Client client = new Client(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("email"),
            rs.getString("mot_de_passe"),
            rs.getString("telephone")
          );

          clients.add(client);
        }
      }

    } catch (SQLException e) {
      System.out.println("Erreur liste clients : " + e.getMessage());
    }

    return clients;
  }
}

