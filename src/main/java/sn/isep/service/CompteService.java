package sn.isep.service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import sn.isep.dao.CompteDao;
import sn.isep.dao.CompteDaoJdbc;
import sn.isep.modele.Client;
import sn.isep.modele.RoleUtilisateur;
import sn.isep.modele.Utilisateur;
import sn.isep.util.PasswordHasher;

public class CompteService {
    private static final Pattern FORMAT_EMAIL =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final int LONGUEUR_MINIMALE_MOT_DE_PASSE = 8;

    private final CompteDao compteDao;
    private final PasswordHasher passwordHasher;
    private Utilisateur utilisateurConnecte;

    public CompteService() {
        this(new CompteDaoJdbc(), new PasswordHasher());
    }

    public CompteService(CompteDao compteDao, PasswordHasher passwordHasher) {
        this.compteDao = Objects.requireNonNull(compteDao);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
    }

    public Client inscrireClient(String nom, String email, char[] motDePasse,
            String telephone) throws SQLException {
        try {
            String nomValide = validerNom(nom);
            String emailNormalise = normaliserEmail(email);
            validerMotDePasse(motDePasse);
            String hash = passwordHasher.hacher(motDePasse);

            try {
                return compteDao.creerClient(nomValide, emailNormalise,
                        hash, telephone);
            } catch (SQLIntegrityConstraintViolationException e) {
                if (e.getErrorCode() == 1062) {
                    throw new EmailDejaUtiliseException(
                            "Cette adresse e-mail est déjà utilisée.", e);
                }
                throw e;
            }
        } finally {
            effacer(motDePasse);
        }
    }

    public Optional<Utilisateur> connecter(String email, char[] motDePasse)
            throws SQLException {
        try {
            utilisateurConnecte = null;
            if (motDePasse == null || motDePasse.length == 0) {
                return Optional.empty();
            }

            String emailNormalise;
            try {
                emailNormalise = normaliserEmail(email);
            } catch (IllegalArgumentException e) {
                return Optional.empty();
            }

            Optional<Utilisateur> resultat =
                    compteDao.trouverParEmail(emailNormalise);
            if (resultat.isEmpty()
                    || !passwordHasher.verifier(motDePasse,
                            resultat.get().getMotDePasseHash())) {
                return Optional.empty();
            }

            utilisateurConnecte = resultat.get();
            return resultat;
        } finally {
            effacer(motDePasse);
        }
    }

    public Optional<Utilisateur> getUtilisateurConnecte() {
        return Optional.ofNullable(utilisateurConnecte);
    }

    public void deconnecter() {
        utilisateurConnecte = null;
    }

    public void exigerRole(RoleUtilisateur role) {
        if (utilisateurConnecte == null
                || utilisateurConnecte.getRole() != role) {
            throw new SecurityException(
                    "Vous n'avez pas les droits nécessaires pour cette action.");
        }
    }

    private String validerNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        return nom.trim();
    }

    private String normaliserEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("L'adresse e-mail est obligatoire.");
        }
        String emailNormalise = email.trim().toLowerCase(Locale.ROOT);
        if (!FORMAT_EMAIL.matcher(emailNormalise).matches()) {
            throw new IllegalArgumentException(
                    "L'adresse e-mail n'est pas valide.");
        }
        return emailNormalise;
    }

    private void validerMotDePasse(char[] motDePasse) {
        if (motDePasse == null
                || motDePasse.length < LONGUEUR_MINIMALE_MOT_DE_PASSE) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères.");
        }
    }

    private void effacer(char[] motDePasse) {
        if (motDePasse != null) {
            Arrays.fill(motDePasse, '\0');
        }
    }
}
