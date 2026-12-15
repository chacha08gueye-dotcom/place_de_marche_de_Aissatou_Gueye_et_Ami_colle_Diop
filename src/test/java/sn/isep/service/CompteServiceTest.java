package sn.isep.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import sn.isep.dao.CompteDao;
import sn.isep.modele.Client;
import sn.isep.modele.RoleUtilisateur;
import sn.isep.modele.Utilisateur;
import sn.isep.util.PasswordHasher;

class CompteServiceTest {
    @Test
    void inscritEtConnecteUnClientAvecUnMotDePasseHache() throws SQLException {
        CompteService service = new CompteService(
                new CompteDaoMemoire(), new PasswordHasher());
        char[] motDePasse = "mot-de-passe-test".toCharArray();

        Client client = service.inscrireClient(
                "  Aissatou  ", " AISSATOU@example.com ", motDePasse, "770000000");
        Optional<Utilisateur> utilisateur =
                service.connecter("aissatou@example.com",
                        "mot-de-passe-test".toCharArray());

        assertEquals("Aissatou", client.getNom());
        assertTrue(client.getMotDePasseHash().startsWith("pbkdf2-sha256$"));
        assertTrue(utilisateur.isPresent());
        assertEquals(RoleUtilisateur.CLIENT,
                utilisateur.orElseThrow().getRole());
        service.exigerRole(RoleUtilisateur.CLIENT);
        assertThrows(SecurityException.class,
                () -> service.exigerRole(RoleUtilisateur.ADMIN));

        service.deconnecter();
        assertTrue(service.getUtilisateurConnecte().isEmpty());
        assertArrayEquals(new char[motDePasse.length], motDePasse);
    }

    @Test
    void refuseUnEmailDejaUtilise() throws SQLException {
        CompteService service = new CompteService(
                new CompteDaoMemoire(), new PasswordHasher());
        service.inscrireClient("Client", "client@example.com",
                "mot-de-passe-test".toCharArray(), "770000000");

        assertThrows(EmailDejaUtiliseException.class,
                () -> service.inscrireClient("Autre", "CLIENT@example.com",
                        "mot-de-passe-test".toCharArray(), "771111111"));
    }

    @Test
    void refuseUnMotDePasseTropCourt() {
        CompteService service = new CompteService(
                new CompteDaoMemoire(), new PasswordHasher());

        assertThrows(IllegalArgumentException.class,
                () -> service.inscrireClient("Client", "client@example.com",
                        "court".toCharArray(), "770000000"));
    }

    private static class CompteDaoMemoire implements CompteDao {
        private final Map<String, Client> clients = new HashMap<>();
        private int prochainId = 1;

        @Override
        public Client creerClient(String nom, String email,
                String motDePasseHash, String telephone) throws SQLException {
            if (clients.containsKey(email)) {
                throw new SQLIntegrityConstraintViolationException(
                        "Adresse e-mail déjà utilisée", "23000", 1062);
            }
            Client client = new Client(prochainId++, nom, email,
                    motDePasseHash, telephone);
            clients.put(email, client);
            return client;
        }

        @Override
        public Optional<Utilisateur> trouverParEmail(String email) {
            return Optional.ofNullable(clients.get(email));
        }
    }
}
