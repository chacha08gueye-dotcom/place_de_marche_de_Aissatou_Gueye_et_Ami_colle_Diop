package sn.isep.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Objects;
import sn.isep.dao.CommandeDao;
import sn.isep.dao.CommandeDaoJdbc;
import sn.isep.modele.AdresseLivraison;
import sn.isep.modele.Client;
import sn.isep.modele.LignePanier;
import sn.isep.modele.Panier;

public class CommandeService {
    private final CommandeDao commandeDao;

    public CommandeService() {
        this(new CommandeDaoJdbc());
    }

    public CommandeService(CommandeDao commandeDao) {
        this.commandeDao = Objects.requireNonNull(commandeDao);
    }

    public int passerCommande(Client client, Panier panier,
            AdresseLivraison adresse) throws SQLException {
        if (client == null || client.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Un client enregistré est obligatoire.");
        }
        if (adresse == null || adresse.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Une adresse de livraison enregistrée est obligatoire.");
        }
        if (panier == null || panier.getLignes().isEmpty()) {
            throw new IllegalArgumentException(
                    "Le panier doit contenir au moins un produit.");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (LignePanier ligne : panier.getLignes()) {
            if (ligne == null || ligne.getOffre() == null
                    || ligne.getQuantite() <= 0) {
                throw new IllegalArgumentException(
                        "Une ligne du panier est invalide.");
            }
            total = total.add(ligne.getOffre().getPrix()
                    .multiply(BigDecimal.valueOf(ligne.getQuantite())));
        }
        return commandeDao.ajouterCommande(client.getId(), adresse.getId(),
                panier.getLignes());
    }
}
