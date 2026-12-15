package sn.isep;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import sn.isep.modele.Boutique;
import sn.isep.modele.StatutBoutique;
import sn.isep.modele.Vendeur;

class AppTest {
    @Test
    void boutiqueEstEnAttenteApresSaCreation() {
        Vendeur vendeur = new Vendeur(1, "Vendeur test", "test@example.com",
                "hash", "770000000");
        Boutique boutique = new Boutique(1, vendeur, "Boutique test",
                "Description", "Adresse");

        assertEquals(StatutBoutique.EN_ATTENTE, boutique.getStatut());
    }
}
