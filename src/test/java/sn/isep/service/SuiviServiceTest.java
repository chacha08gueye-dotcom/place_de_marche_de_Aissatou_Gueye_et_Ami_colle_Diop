package sn.isep.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import sn.isep.dao.CommandeDao;
import sn.isep.modele.LignePanier;
import sn.isep.modele.ReleveVendeur;
import sn.isep.modele.SuiviCommande;

class SuiviServiceTest {
    @Test
    void refuseUnIdentifiantInvalide() {
        SuiviService service = new SuiviService(new CommandeDaoFake());

        assertThrows(IllegalArgumentException.class,
                () -> service.listerPourClient(0));
        assertThrows(IllegalArgumentException.class,
                () -> service.listerPourVendeur(-1));
    }

    @Test
    void delegueLeSuiviEtLExpédition() throws SQLException {
        CommandeDaoFake dao = new CommandeDaoFake();
        SuiviService service = new SuiviService(dao);

        List<SuiviCommande> suivis = service.listerPourClient(7);

        assertEquals(1, suivis.size());
        assertEquals(7, dao.clientId);
        assertTrue(service.expedier(12, 9));
        assertEquals(12, dao.commandeId);
        assertEquals(9, dao.vendeurId);
    }

    private static class CommandeDaoFake implements CommandeDao {
        private int clientId;
        private int commandeId;
        private int vendeurId;

        @Override
        public int ajouterCommande(int clientId, int adresseId,
                List<LignePanier> lignes) {
            return 0;
        }

        @Override
        public List<SuiviCommande> listerSuiviClient(int clientId) {
            this.clientId = clientId;
            return List.of(new SuiviCommande(
                    12, new BigDecimal("5000"), "PAYEE", "PAYE",
                    "EN_PREPARATION", "TRK-12-9",
                    LocalDateTime.now()));
        }

        @Override
        public List<SuiviCommande> listerSuiviVendeur(int vendeurId) {
            return List.of();
        }

        @Override
        public boolean expedierCommande(int commandeId, int vendeurId) {
            this.commandeId = commandeId;
            this.vendeurId = vendeurId;
            return true;
        }

        @Override
        public List<ReleveVendeur> listerReleveVendeur(int vendeurId) {
            return List.of();
        }
    }
}
