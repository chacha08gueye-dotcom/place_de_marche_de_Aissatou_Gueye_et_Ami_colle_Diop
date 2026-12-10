package sn.isep.modele;

import java.util.HashMap;
import java.util.Map;

public class Produit {

 private int id;
 private String nom;
 private String description;
 private String marque;
 private Categorie categorie;

 // Attributs variables : couleur, taille, matière...
 private Map<String, String> attributs;

 // Constructeur
 public Produit(int id, String nom, String description,
 String marque, Categorie categorie) {

 this.id = id;
 this.nom = nom;
 this.description = description;
 this.marque = marque;
 this.categorie = categorie;
 this.attributs = new HashMap<>();
 }

 // Ajouter un attribut
 public void ajouterAttribut(String nom, String valeur) {
 attributs.put(nom, valeur);
 }

 // Getters
 public int getId() {
 return id;
 }

 public String getNom() {
 return nom;
 }

 public String getDescription() {
 return description;
 }

 public String getMarque() {
 return marque;
 }

 public Categorie getCategorie() {
 return categorie;
 }

 public Map<String, String> getAttributs() {
 return attributs;
 }

 // Setters
 public void setNom(String nom) {
 this.nom = nom;
 }

 public void setDescription(String description) {
 this.description = description;
 }

 public void setMarque(String marque) {
 this.marque = marque;
 }

 public void setCategorie(Categorie categorie) {
 this.categorie = categorie;
 }
}
