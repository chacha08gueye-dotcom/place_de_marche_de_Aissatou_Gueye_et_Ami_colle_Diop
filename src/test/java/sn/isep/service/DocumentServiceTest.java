package sn.isep.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import sn.isep.modele.AdresseLivraison;
import sn.isep.modele.Boutique;
import sn.isep.modele.Categorie;
import sn.isep.modele.Client;
import sn.isep.modele.EtatProduit;
import sn.isep.modele.LignePanier;
import sn.isep.modele.Offre;
import sn.isep.modele.Produit;
import sn.isep.modele.ReleveVendeur;
import sn.isep.modele.Vendeur;

class DocumentServiceTest {
    @Test
    void creeUneFactureAvecClientAdresseEtLignes() {
        DocumentService service = new DocumentService();
        Client client = new Client(7, "Awa", "awa@test.sn", "hash", "");
        AdresseLivraison adresse = new AdresseLivraison(
                4, "Domicile", "Rue 1", "Dakar", "", true);
        LignePanier ligne = new LignePanier(offre(), 2);

        List<String> facture = service.creerFacture(
                12, client, adresse, List.of(ligne),
                new BigDecimal("5000"));

        assertTrue(facture.contains("Commande n° 12"));
        assertTrue(facture.contains("Client : Awa"));
        assertTrue(facture.stream().anyMatch(
                texte -> texte.contains("Sac")));
        assertTrue(facture.stream().anyMatch(
                texte -> texte.contains("TOTAL PAYE")));
    }

    @Test
    void refuseUneFactureSansCommandeValide() {
        DocumentService service = new DocumentService();
        Client client = new Client(7, "Awa", "awa@test.sn", "hash", "");
        AdresseLivraison adresse = new AdresseLivraison(
                4, "Domicile", "Rue 1", "Dakar", "", true);

        assertThrows(IllegalArgumentException.class,
                () -> service.creerFacture(
                        0, client, adresse, List.of(), BigDecimal.ZERO));
    }

    @Test
    void creeUnReleveAvecTotaux() {
        DocumentService service = new DocumentService();
        ReleveVendeur ligne = new ReleveVendeur(
                12, LocalDateTime.now(), new BigDecimal("10000"),
                new BigDecimal("500"), new BigDecimal("9500"));

        List<String> releve = service.creerReleve(
                "Atelier", List.of(ligne));

        assertTrue(releve.contains("Vendeur : Atelier"));
        assertTrue(releve.stream().anyMatch(
                texte -> texte.contains("Commande n° 12")));
        assertTrue(releve.stream().anyMatch(
                texte -> texte.contains("TOTAL NET")));
    }

    private Offre offre() {
        Vendeur vendeur = new Vendeur(2, "Boutique", "", "", "");
        Boutique boutique = new Boutique(2, vendeur, "Boutique", "", "Wave");
        Categorie categorie = new Categorie(1, "Mode", "");
        Produit produit = new Produit(1, "Sac", "", "", categorie);
        return new Offre(1, produit, boutique, new BigDecimal("2500"),
                10, EtatProduit.NEUF);
    }
}
