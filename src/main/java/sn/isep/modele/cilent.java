package sn.isep.modele;

public class Client extends Utilisateur {

 // Constructeur
 public Client(int id, String nom, String email,
 String motDePasseHash, String telephone) {

 super(id, nom, email, motDePasseHash, telephone);
 }

 // Méthode pour afficher les informations du client
 public void afficherInformations() {
 System.out.println("===== INFORMATIONS DU CLIENT =====");
 System.out.println("ID : " + getId());
 System.out.println("Nom : " + getNom());
 System.out.println("Email : " + getEmail());
 System.out.println("Téléphone : " + getTelephone());
 }
}

