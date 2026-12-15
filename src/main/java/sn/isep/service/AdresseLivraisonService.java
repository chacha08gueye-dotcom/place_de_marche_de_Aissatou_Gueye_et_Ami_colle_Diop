package sn.isep.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import sn.isep.dao.AdresseLivraisonDao;
import sn.isep.dao.AdresseLivraisonDaoJdbc;
import sn.isep.modele.AdresseLivraison;
import sn.isep.modele.Client;

public class AdresseLivraisonService {
    private final AdresseLivraisonDao adresseDao;

    public AdresseLivraisonService() {
        this(new AdresseLivraisonDaoJdbc());
    }

    public AdresseLivraisonService(AdresseLivraisonDao adresseDao) {
        this.adresseDao = Objects.requireNonNull(adresseDao);
    }

    public List<AdresseLivraison> listerPour(Client client)
            throws SQLException {
        verifierClient(client);
        List<AdresseLivraison> adresses =
                adresseDao.listerPourClient(client.getId());
        client.remplacerAdressesLivraison(adresses);
        return adresses;
    }

    public AdresseLivraison ajouterPour(Client client,
            AdresseLivraison adresse) throws SQLException {
        verifierClient(client);
        if (adresse == null || adresse.getId() != 0) {
            throw new IllegalArgumentException(
                    "Une nouvelle adresse sans identifiant est obligatoire.");
        }

        listerPour(client);
        AdresseLivraison ajoutee =
                adresseDao.ajouterPourClient(client.getId(), adresse);
        client.ajouterAdresseLivraison(ajoutee);
        return ajoutee;
    }

    public boolean definirParDefaut(Client client, int adresseId)
            throws SQLException {
        verifierClient(client);
        listerPour(client);
        AdresseLivraison adresse = trouver(client, adresseId);
        if (adresse == null
                || !adresseDao.definirParDefaut(client.getId(), adresseId)) {
            return false;
        }
        client.definirAdresseParDefaut(adresse);
        return true;
    }

    public boolean supprimerPour(Client client, int adresseId)
            throws SQLException {
        verifierClient(client);
        listerPour(client);
        AdresseLivraison adresse = trouver(client, adresseId);
        if (adresse == null
                || !adresseDao.supprimerPourClient(client.getId(), adresseId)) {
            return false;
        }
        client.retirerAdresseLivraison(adresse);
        return true;
    }

    private AdresseLivraison trouver(Client client, int adresseId) {
        return client.getAdressesLivraison().stream()
                .filter(adresse -> adresse.getId() == adresseId)
                .findFirst()
                .orElse(null);
    }

    private void verifierClient(Client client) {
        if (client == null || client.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Un client enregistré est obligatoire.");
        }
    }
}
