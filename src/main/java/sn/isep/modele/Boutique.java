package sn.isep.modele;

public class Boutique {

 // Attributs
 private int id;
 private Vendeur vendeur;
 private String nom;
 private String description;
 private String coordonneesReversement;
 private StatutBoutique statut;

 // Constructeur
 public Boutique(int id, Vendeur vendeur, String nom,
 String description, String coordonneesReversement) {

 this.id = id;
 this.vendeur = vendeur;
 this.nom = nom;
 this.description = description;
 this.coordonneesReversement = coordonneesReversement;
 this.statut = StatutBoutique.EN_ATTENTE;
 }
 // Getters
 public int getId() {
 return id;
 }

 public Vendeur getVendeur() {
 return vendeur;
 }
 public String getNom() {
 return nom;
 }

 public String getDescription() {
 return description;
 }

 public String getCoordonneesReversement() {
 return coordonneesReversement;
 }

 public StatutBoutique getStatut() {
 return statut;
 }

 // Setters
 public void setNom(String nom) {
 this.nom = nom;
 }

 public void setDescription(String description) {
 this.description = description;
 }

 public void setCoordonneesReversement(String coordonneesReversement) {
 this.coordonneesReversement = coordonneesReversement;
 }

 public void setStatut(StatutBoutique statut) {
 this.statut = statut;
 }
}