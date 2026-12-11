package sn.isep.modele;

import java.util.ArrayList;
import java.util.List;

public class Panier {

 private int id;
 private Client client;
 private List<LignePanier> lignes;

 public Panier(Client client) {
 this.client = client;
 this.lignes = new ArrayList<>();
 }

 public int getId() {
 return id;
 }

public Client getClient() {
 return client;
 }

 public List<LignePanier> getLignes() {
 return lignes;
 }

 public void ajouterLigne(LignePanier ligne) {
 lignes.add(ligne);
 }

 public void retirerLigne(LignePanier ligne) {
 lignes.remove(ligne);
 }

 public double calculerTotal() {
 double total = 0;
 for (LignePanier ligne : lignes) {
 total += ligne.calculerSousTotal();
 }

 return total;
 }

 public void vider() {
 lignes.clear();
 }
}
