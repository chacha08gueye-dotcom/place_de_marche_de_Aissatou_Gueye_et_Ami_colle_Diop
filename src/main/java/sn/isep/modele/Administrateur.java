package sn.isep.modele;

public class Administrateur extends Utilisateur {

 // Constructeur
 public Administrateur(int id, String nom, String email,
 String motDePasseHash, String telephone) {
 super(id, nom, email, motDePasseHash, telephone, RoleUtilisateur.ADMIN);
 }

 // Afficher les informations
 public void afficherInformations() {

 System.out.println("===== ADMINISTRATEUR =====");
 System.out.println("ID : " + getId());
 System.out.println("Nom : " + getNom());
 System.out.println("Email : " + getEmail());
 System.out.println("Téléphone : " + getTelephone());
 }

 // Valider une boutique
 public void validerBoutique() {
 System.out.println("Validation de la boutique.");
 }

 // Gérer les catégories
 public void gererCategories() {
 System.out.println("Gestion des catégories.");
 }

 // Gérer les commissions
 public void gererCommissions() {
 System.out.println("Gestion des commissions.");
 }
}
