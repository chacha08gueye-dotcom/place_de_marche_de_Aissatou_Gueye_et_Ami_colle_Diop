package sn.isep.modele;

public class Vendeur extends Utilisateur {

    public Vendeur(int id, String nom, String email,
                   String motDePasseHash, String telephone) {
        super(id, nom, email, motDePasseHash, telephone, RoleUtilisateur.VENDEUR);
    }

    public void afficherInformations() {
        System.out.println("===== INFORMATIONS DU VENDEUR =====");
        System.out.println("ID : " + getId());
        System.out.println("Nom : " + getNom());
        System.out.println("Email : " + getEmail());
        System.out.println("Téléphone : " + getTelephone());
    }

    public void gererStock() {
        System.out.println("Le vendeur gère son stock.");
    }

    public void gererOffres() {
        System.out.println("Le vendeur gère ses offres.");
    }
}
