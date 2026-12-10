package sn.isep.modele;

import java.math.BigDecimal;

public class Offre {

 private int id;
 private Produit produit;
 private Boutique boutique;
 private BigDecimal prix;
 private int stockPhysique;
 private int stockReserve;
 private EtatProduit etat;
 private boolean active;

 // Constructeur
 public Offre(int id, Produit produit, Boutique boutique,
BigDecimal prix, int stockPhysique,
EtatProduit etat) {

 this.id = id;
 this.produit = produit;
 this.boutique = boutique;
 this.prix = prix;
 this.stockPhysique = stockPhysique;
 this.stockReserve = 0;
 this.etat = etat;
 this.active = false;
 }

 // Calcul du stock disponible
 public int getStockDisponible() {
 return stockPhysique - stockReserve;
 }

 // Réserver du stock
 public void reserverStock(int quantite) {

 if (quantite <= 0 || quantite > getStockDisponible()) {
 throw new IllegalArgumentException(
 "Stock insuffisant ou quantité invalide"
 );
 }

 stockReserve += quantite;
 }
 // Libérer du stock réservé
 public void libererStock(int quantite) {
 if (quantite <= 0 || quantite > stockReserve) {
 throw new IllegalArgumentException(
 "Quantité réservée invalide"
 );
 }

 stockReserve -= quantite;
 }

 // Getters
 public int getId() {
 return id;
 }

 public Produit getProduit() {
 return produit;
 }

 public Boutique getBoutique() {
 return boutique;
 }

 public BigDecimal getPrix() {
 return prix;
 }

 public int getStockPhysique() {
 return stockPhysique;
 }

 public int getStockReserve() {
 return stockReserve;
 }

 public EtatProduit getEtat() {
 return etat;
 }

 public boolean isActive() {
 return active;
 }

 // Setters
 public void setPrix(BigDecimal prix) {
 this.prix = prix;
 }

 public void setStockPhysique(int stockPhysique) {
 if (stockPhysique < stockReserve) {
 throw new IllegalArgumentException(
 "Stock physique inférieur au stock réservé"
);
}
 this.stockPhysique = stockPhysique;
 }

 public void setActive(boolean active) {
 this.active = active;
 }
}