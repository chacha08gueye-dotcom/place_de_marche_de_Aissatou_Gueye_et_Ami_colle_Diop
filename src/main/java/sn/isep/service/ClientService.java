package sn.isep.service;

import sn.isep.modele.Panier;
import sn.isep.modele.LignePanier;

public class ClientService {

      private Panier panier;

      public ClientService(Panier panier) {
            this.panier = panier;
      }

      // Consulter le panier
      public Panier consulterPanier() {
            return panier;
      }

      // Ajouter une ligne au panier
      public void ajouterAuPanier(LignePanier ligne) {
            if (ligne == null) {
                  throw new IllegalArgumentException(
                        "La ligne ne peut pas être vide"
                  );
            }

            panier.ajouterLigne(ligne);
      }

      // Retirer une ligne du panier
      public void retirerDuPanier(LignePanier ligne) {
            panier.retirerLigne(ligne);
      }

      // Calculer le montant total
      public double calculerTotal() {
            return panier.calculerTotal();
      }

      // Vider le panier
      public void viderPanier() {
            panier.vider();
      }
}