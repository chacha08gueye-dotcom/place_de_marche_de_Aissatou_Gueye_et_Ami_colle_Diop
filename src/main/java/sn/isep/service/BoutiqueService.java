package sn.isep.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import sn.isep.dao.BoutiqueDao;
import sn.isep.dao.BoutiqueDaoJdbc;
import sn.isep.modele.Boutique;
import sn.isep.modele.RoleUtilisateur;
import sn.isep.modele.Utilisateur;
import sn.isep.modele.Vendeur;

public class BoutiqueService {
    private final BoutiqueDao boutiqueDao;
    private final CompteService compteService;

    public BoutiqueService(CompteService compteService) {
        this(compteService, new BoutiqueDaoJdbc());
    }

    public BoutiqueService(CompteService compteService,
            BoutiqueDao boutiqueDao) {
        this.compteService = Objects.requireNonNull(compteService);
        this.boutiqueDao = Objects.requireNonNull(boutiqueDao);
    }

    public Boutique demanderOuverture(String nom, String description,
            String coordonneesReversement) throws SQLException {
        compteService.exigerRole(RoleUtilisateur.VENDEUR);
        Vendeur vendeur = (Vendeur) utilisateurConnecte();
        Boutique demande = new Boutique(0, vendeur,
                validerTexte(nom, "Le nom de la boutique est obligatoire."),
                description == null ? "" : description.trim(),
                validerTexte(coordonneesReversement,
                        "Les coordonnées de reversement sont obligatoires."));
        return boutiqueDao.ajouterBoutique(demande);
    }

    public List<Boutique> listerMesBoutiques() throws SQLException {
        compteService.exigerRole(RoleUtilisateur.VENDEUR);
        return boutiqueDao.listerPourVendeur(utilisateurConnecte().getId());
    }

    public List<Boutique> listerToutes() throws SQLException {
        compteService.exigerRole(RoleUtilisateur.ADMIN);
        return boutiqueDao.listerToutes();
    }

    public boolean valider(int boutiqueId) throws SQLException {
        compteService.exigerRole(RoleUtilisateur.ADMIN);
        return boutiqueDao.validerBoutique(validerId(boutiqueId));
    }

    public boolean suspendre(int boutiqueId) throws SQLException {
        compteService.exigerRole(RoleUtilisateur.ADMIN);
        return boutiqueDao.suspendreBoutique(validerId(boutiqueId));
    }

    public boolean reactiver(int boutiqueId) throws SQLException {
        compteService.exigerRole(RoleUtilisateur.ADMIN);
        return boutiqueDao.reactiverBoutique(validerId(boutiqueId));
    }

    private Utilisateur utilisateurConnecte() {
        return compteService.getUtilisateurConnecte()
                .orElseThrow(() -> new SecurityException(
                        "Une session utilisateur est requise."));
    }

    private String validerTexte(String valeur, String message) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return valeur.trim();
    }

    private int validerId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant de la boutique doit être positif.");
        }
        return id;
    }
}
