package sn.isep.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ClientTest {
    @Test
    void premiereAdresseEstParDefautEtLeChoixResteUnique() {
        Client client = creerClient();
        AdresseLivraison domicile = creerAdresse(1, "Domicile", false);
        AdresseLivraison travail = creerAdresse(2, "Travail", false);

        client.ajouterAdresseLivraison(domicile);
        client.ajouterAdresseLivraison(travail);
        client.definirAdresseParDefaut(travail);

        assertFalse(domicile.isParDefaut());
        assertTrue(travail.isParDefaut());
        assertEquals(travail, client.getAdresseParDefaut().orElseThrow());
    }

    @Test
    void retirerAdresseParDefautSelectionneUneAdresseRestante() {
        Client client = creerClient();
        AdresseLivraison domicile = creerAdresse(1, "Domicile", false);
        AdresseLivraison travail = creerAdresse(2, "Travail", false);
        client.ajouterAdresseLivraison(domicile);
        client.ajouterAdresseLivraison(travail);

        client.retirerAdresseLivraison(domicile);

        assertTrue(travail.isParDefaut());
        assertEquals(travail, client.getAdresseParDefaut().orElseThrow());
    }

    @Test
    void adresseParDefautDoitAppartenirAuClient() {
        Client client = creerClient();
        AdresseLivraison adresseExterne = creerAdresse(1, "Domicile", false);

        assertThrows(IllegalArgumentException.class,
                () -> client.definirAdresseParDefaut(adresseExterne));
    }

    private Client creerClient() {
        return new Client(1, "Client test", "client@example.com",
                "hash", "770000000");
    }

    private AdresseLivraison creerAdresse(int id, String libelle,
            boolean parDefaut) {
        return new AdresseLivraison(id, libelle, "Rue 1", "Dakar",
                "770000000", parDefaut);
    }
}
