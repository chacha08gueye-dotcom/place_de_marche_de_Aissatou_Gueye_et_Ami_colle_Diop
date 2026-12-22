package sn.isep.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import sn.isep.dao.CommandeDao;
import sn.isep.modele.AdresseLivraison;
import sn.isep.modele.Boutique;
import sn.isep.modele.Categorie;
import sn.isep.modele.Client;
import sn.isep.modele.EtatProduit;
import sn.isep.modele.LignePanier;
import sn.isep.modele.Offre;
import sn.isep.modele.Panier;
import sn.isep.modele.Produit;
import sn.isep.modele.ReleveVendeur;
import sn.isep.modele.SuiviCommande;
import sn.isep.modele.Vendeur;

class CommandeServiceTest {
    @Test
    void refuseUnClientNonEnregistre() {
        CommandeService service = new CommandeService(new CommandeDaoFake());
        Client client = new Client(0, "Visiteur", "", "", "");
        Panier panier = new Panier(client);
        AdresseLivraison adresse = adresse();

        assertThrows(IllegalArgumentException.class,
                () -> service.passerCommande(client, panier, adresse));
    }

    @Test
    void refuseUnPanierVide() {
        CommandeService service = new CommandeService(new CommandeDaoFake());
        Client client = new Client(1, "Awa", "awa@test.sn", "hash", "");
        Panier panier = new Panier(client);

        assertThrows(IllegalArgumentException.class,
                () -> service.passerCommande(client, panier, adresse()));
    }

    @Test
    void calculeLeTotalEtPasseLaCommande() throws SQLException {
        CommandeDaoFake dao = new CommandeDaoFake();
        CommandeService service = new CommandeService(dao);
        Client client = new Client(1, "Awa", "awa@test.sn", "hash", "");
        Panier panier = new Panier(client);
        panier.ajouterLigne(new LignePanier(offre(), 2));

        int id = service.passerCommande(client, panier, adresse());

        assertEquals(42, id);
        assertEquals(new BigDecimal("5000"), dao.total);
        assertEquals(1, dao.lignes.size());
    }

    @Test
    void propageUnSoldeInsuffisant() {
        CommandeService service = new CommandeService(
                new CommandeDaoSoldeInsuffisant());
        Client client = new Client(1, "Awa", "awa@test.sn", "hash", "");
        Panier panier = new Panier(client);
        panier.ajouterLigne(new LignePanier(offre(), 2));

        SoldeInsuffisantException erreur = assertThrows(
                SoldeInsuffisantException.class,
                () -> service.passerCommande(client, panier, adresse()));

        assertEquals("Votre solde est insuffisant pour cette commande.",
                erreur.getMessage());
    }

    private AdresseLivraison adresse() {
        return new AdresseLivraison(7, "Domicile", "Rue 1", "Dakar", "", false);
    }

    private Offre offre() {
        Vendeur vendeur = new Vendeur(2, "Boutique", "", "", "");
        Boutique boutique = new Boutique(2, vendeur, "Boutique", "", "Wave");
        Categorie categorie = new Categorie(1, "Mode", "");
        Produit produit = new Produit(1, "Sac", "", "", categorie);
        return new Offre(1, produit, boutique, new BigDecimal("2500"),
                10, EtatProduit.NEUF);
    }

    private static class CommandeDaoFake implements CommandeDao {
        private BigDecimal total;
        private List<LignePanier> lignes = new ArrayList<>();

        @Override
        public int ajouterCommande(int clientId, int adresseId,
                List<LignePanier> lignes) {
            this.total = lignes.stream()
                    .map(ligne -> ligne.getOffre().getPrix()
                            .multiply(BigDecimal.valueOf(
                                    ligne.getQuantite())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            this.lignes = lignes;
            return 42;
        }

        @Override
        public List<SuiviCommande> listerSuiviClient(int clientId) {
            return List.of();
        }

        @Override
        public List<SuiviCommande> listerSuiviVendeur(int vendeurId) {
            return List.of();
        }

        @Override
        public boolean expedierCommande(int commandeId, int vendeurId) {
            return false;
        }

        @Override
        public List<ReleveVendeur> listerReleveVendeur(int vendeurId) {
            return List.of();
        }
    }

    private static class CommandeDaoSoldeInsuffisant implements CommandeDao {
        @Override
        public int ajouterCommande(int clientId, int adresseId,
                List<LignePanier> lignes) {
            throw new SoldeInsuffisantException(
                    "Votre solde est insuffisant pour cette commande.");
        }

        @Override
        public List<SuiviCommande> listerSuiviClient(int clientId) {
            return List.of();
        }

        @Override
        public List<SuiviCommande> listerSuiviVendeur(int vendeurId) {
            return List.of();
        }

        @Override
        public boolean expedierCommande(int commandeId, int vendeurId) {
            return false;
        }

        @Override
        public List<ReleveVendeur> listerReleveVendeur(int vendeurId) {
            return List.of();
        }
    }
}
