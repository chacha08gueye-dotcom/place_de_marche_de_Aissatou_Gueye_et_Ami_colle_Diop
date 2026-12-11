package sn.isep.modele;

public class LignePanier {

 private Offre offre;
 private int quantite;

 public LignePanier(Offre offre, int quantite) {
 if (offre == null) {
 throw new IllegalArgumentException("L'offre est obligatoire");
 }

 if (quantite <= 0) {
 throw new IllegalArgumentException(
 "La quantité doit être positive"
 );
 }
 this.offre = offre;
 this.quantite = quantite;
 }

 public Offre getOffre() {
 return offre;
 }

 public int getQuantite() {
 return quantite;
 }

 public void setQuantite(int quantite) {
 if (quantite <= 0) {
 throw new IllegalArgumentException(
 "La quantité doit être positive"
 );
 }
 this.quantite = quantite;
 }

 public double calculerSousTotal() {
 return offre.getPrix().multiply(java.math.BigDecimal.valueOf(quantite)).doubleValue();
 }
}

