package sn.isep.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import sn.isep.dao.CommandeDao;
import sn.isep.dao.CommandeDaoJdbc;
import sn.isep.modele.SuiviCommande;
import sn.isep.modele.ReleveVendeur;

public class SuiviService {
    private final CommandeDao commandeDao;

    public SuiviService() {
        this(new CommandeDaoJdbc());
    }

    public SuiviService(CommandeDao commandeDao) {
        this.commandeDao = Objects.requireNonNull(commandeDao);
    }

    public List<SuiviCommande> listerPourClient(int clientId)
            throws SQLException {
        verifierIdentifiant(clientId, "client");
        return commandeDao.listerSuiviClient(clientId);
    }

    public List<SuiviCommande> listerPourVendeur(int vendeurId)
            throws SQLException {
        verifierIdentifiant(vendeurId, "vendeur");
        return commandeDao.listerSuiviVendeur(vendeurId);
    }

    public boolean expedier(int commandeId, int vendeurId)
            throws SQLException {
        verifierIdentifiant(commandeId, "commande");
        verifierIdentifiant(vendeurId, "vendeur");
        return commandeDao.expedierCommande(commandeId, vendeurId);
    }

    public List<ReleveVendeur> listerReleveVendeur(int vendeurId)
            throws SQLException {
        verifierIdentifiant(vendeurId, "vendeur");
        return commandeDao.listerReleveVendeur(vendeurId);
    }

    private void verifierIdentifiant(int identifiant, String type) {
        if (identifiant <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant " + type + " doit être positif.");
        }
    }
}
