package sn.isep.modele;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Client extends Utilisateur {
 private final List<AdresseLivraison> adressesLivraison = new ArrayList<>();
 private BigDecimal solde;

 // Constructeur
 public Client(int id, String nom, String email,
 String motDePasseHash, String telephone) {
 this(id, nom, email, motDePasseHash, telephone,
         new BigDecimal("100000"));
 }

 public Client(int id, String nom, String email,
 String motDePasseHash, String telephone, BigDecimal solde) {
 super(id, nom, email, motDePasseHash, telephone, RoleUtilisateur.CLIENT);
 this.solde = solde == null || solde.signum() < 0
         ? BigDecimal.ZERO : solde;
 }

 public BigDecimal getSolde() {
  return solde;
 }

 public void setSolde(BigDecimal solde) {
  if (solde == null || solde.signum() < 0) {
   throw new IllegalArgumentException("Le solde ne peut pas être négatif");
  }
  this.solde = solde;
 }

 public List<AdresseLivraison> getAdressesLivraison() {
 return Collections.unmodifiableList(adressesLivraison);
 }

 public void remplacerAdressesLivraison(List<AdresseLivraison> adresses) {
 if (adresses == null) {
  throw new IllegalArgumentException("La liste d'adresses est obligatoire");
 }

 int nombreAdressesParDefaut = 0;
 for (AdresseLivraison adresse : adresses) {
  if (adresse == null) {
   throw new IllegalArgumentException("Une adresse ne peut pas être vide");
  }
  if (adresse.isParDefaut()) {
   nombreAdressesParDefaut++;
  }
 }
 if (nombreAdressesParDefaut > 1) {
  throw new IllegalArgumentException(
      "Un client ne peut avoir qu'une adresse par défaut");
 }

 adressesLivraison.clear();
 adressesLivraison.addAll(adresses);

 if (getAdresseParDefaut().isEmpty() && !adressesLivraison.isEmpty()) {
  adressesLivraison.get(0).setParDefaut(true);
 }
 }

 public Optional<AdresseLivraison> getAdresseParDefaut() {
 return adressesLivraison.stream()
     .filter(AdresseLivraison::isParDefaut)
     .findFirst();
 }

 public void ajouterAdresseLivraison(AdresseLivraison adresse) {
 if (adresse == null) {
  throw new IllegalArgumentException("L'adresse de livraison est obligatoire");
 }
 if (adressesLivraison.contains(adresse)) {
  throw new IllegalArgumentException("Cette adresse est déjà ajoutée");
 }

 if (adressesLivraison.isEmpty() || adresse.isParDefaut()) {
  definirAdresseParDefautInterne(adresse);
 } else {
  adresse.setParDefaut(false);
 }
 adressesLivraison.add(adresse);
 }

 public void definirAdresseParDefaut(AdresseLivraison adresse) {
 if (adresse == null || !adressesLivraison.contains(adresse)) {
  throw new IllegalArgumentException(
      "L'adresse doit appartenir à ce client");
 }
 definirAdresseParDefautInterne(adresse);
 }

 public void retirerAdresseLivraison(AdresseLivraison adresse) {
 if (!adressesLivraison.remove(adresse)) {
  throw new IllegalArgumentException(
      "L'adresse n'appartient pas à ce client");
 }
 if (adresse.isParDefaut() && !adressesLivraison.isEmpty()) {
  definirAdresseParDefautInterne(adressesLivraison.get(0));
 }
 }

 private void definirAdresseParDefautInterne(AdresseLivraison adresseDefaut) {
 for (AdresseLivraison adresse : adressesLivraison) {
  adresse.setParDefaut(adresse == adresseDefaut);
 }
 adresseDefaut.setParDefaut(true);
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

