package sn.isep.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import sn.isep.dao.BoutiqueDao;
import sn.isep.dao.CompteDao;
import sn.isep.modele.Administrateur;
import sn.isep.modele.Boutique;
import sn.isep.modele.Client;
import sn.isep.modele.RoleUtilisateur;
import sn.isep.modele.StatutBoutique;
import sn.isep.modele.Utilisateur;
import sn.isep.modele.Vendeur;
import sn.isep.util.PasswordHasher;

class BoutiqueServiceTest {
    @Test
    void vendeurPeutCreerUneDemandeEnAttente() throws SQLException {
        Vendeur vendeur = new Vendeur(7, "Vendeur", "vendeur@example.com",
                null, "770000000");
        FauxBoutiqueDao boutiqueDao = new FauxBoutiqueDao();
        BoutiqueService service = new BoutiqueService(
                session(vendeur), boutiqueDao);

        Boutique demande = service.demanderOuverture(
                "  Atelier  ", "Créations artisanales", "Compte de paiement");

        assertEquals(7, demande.getVendeur().getId());
        assertEquals("Atelier", demande.getNom());
        assertEquals(StatutBoutique.EN_ATTENTE, demande.getStatut());
    }

    @Test
    void clientNePeutPasDemanderUneBoutique() {
        Client client = new Client(8, "Client", "client@example.com",
                null, "771111111");
        BoutiqueService service = new BoutiqueService(
                session(client), new FauxBoutiqueDao());

        assertThrows(SecurityException.class,
                () -> service.demanderOuverture(
                        "Boutique", "", "Compte de paiement"));
    }

    @Test
    void seulUnAdministrateurPeutValiderUneBoutique() throws SQLException {
        FauxBoutiqueDao dao = new FauxBoutiqueDao();
        BoutiqueService service = new BoutiqueService(
                session(new Administrateur(1, "Admin", "admin@example.com",
                        null, "772222222")),
                dao);

        assertTrue(service.valider(3));

        assertEquals(3, dao.dernierId);
    }

    private CompteService session(Utilisateur utilisateur) {
        return new CompteService(new CompteDao() {
            @Override
            public Client creerClient(String nom, String email,
                    String motDePasseHash, String telephone) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Optional<Utilisateur> trouverParEmail(String email) {
                return Optional.empty();
            }
        }, new PasswordHasher()) {
            @Override
            public Optional<Utilisateur> getUtilisateurConnecte() {
                return Optional.of(utilisateur);
            }

            @Override
            public void exigerRole(RoleUtilisateur role) {
                if (utilisateur.getRole() != role) {
                    throw new SecurityException("Rôle insuffisant");
                }
            }
        };
    }

    private static class FauxBoutiqueDao implements BoutiqueDao {
        private int dernierId;
        private final List<Boutique> boutiques = new ArrayList<>();

        @Override
        public Boutique ajouterBoutique(Boutique boutique) {
            Boutique ajoutee = new Boutique(1, boutique.getVendeur(),
                    boutique.getNom(), boutique.getDescription(),
                    boutique.getCoordonneesReversement());
            ajoutee.setStatut(StatutBoutique.EN_ATTENTE);
            boutiques.add(ajoutee);
            return ajoutee;
        }

        @Override
        public List<Boutique> listerPourVendeur(int vendeurId) {
            return boutiques;
        }

        @Override
        public List<Boutique> listerToutes() {
            return boutiques;
        }

        @Override
        public boolean validerBoutique(int id) {
            dernierId = id;
            return true;
        }

        @Override
        public boolean suspendreBoutique(int id) {
            dernierId = id;
            return true;
        }

        @Override
        public boolean reactiverBoutique(int id) {
            dernierId = id;
            return true;
        }
    }
}
