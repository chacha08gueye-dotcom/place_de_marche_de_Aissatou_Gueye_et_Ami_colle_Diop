package sn.isep.modele;

import java.util.ArrayList;
import java.util.List;

public class Categorie {

 private int id;
 private String nom;
 private String description;
 private Categorie categorieParente;

 private List<Categorie> sousCategories;

 // Constructeur
 public Categorie(int id, String nom, String description) {
 this.id = id;
 this.nom = nom;
 this.description = description;
 this.sousCategories = new ArrayList<>();
 }

 // Ajouter une sous-catégorie
 public void ajouterSousCategorie(Categorie categorie) {
 categorie.setCategorieParente(this);
 sousCategories.add(categorie);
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

 public Categorie getCategorieParente() {
 return categorieParente;
 }

 public List<Categorie> getSousCategories() {
 return sousCategories;
 }

 // Setters
 public void setNom(String nom) {
 this.nom = nom;
 }

 public void setDescription(String description) {
 this.description = description;
 }

 public void setCategorieParente(Categorie categorieParente) {
 this.categorieParente = categorieParente;
 }
}