package sn.isep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import sn.isep.modele.Client;
import sn.isep.modele.RoleUtilisateur;
import sn.isep.modele.Utilisateur;
import sn.isep.service.CompteService;
import sn.isep.service.EmailDejaUtiliseException;

public class ConnexionFrame extends JFrame {
    private static final Color VERT = new Color(31, 94, 68);
    private static final Color TEXTE = new Color(39, 49, 43);
    private static final Color ERREUR = new Color(177, 42, 42);
    private static final Color FOND = new Color(248, 249, 246);

    private final CompteService compteService;
    private final JTabbedPane onglets = new JTabbedPane();
    private final JTextField emailConnexion = new JTextField(22);
    private final JPasswordField motDePasseConnexion = new JPasswordField(22);
    private final JTextField nomInscription = new JTextField(22);
    private final JTextField emailInscription = new JTextField(22);
    private final JTextField telephoneInscription = new JTextField(22);
    private final JPasswordField motDePasseInscription = new JPasswordField(22);
    private final JLabel erreurConnexion = new JLabel(" ");
    private final JLabel erreurInscription = new JLabel(" ");

    public ConnexionFrame(CompteService compteService) {
        super("Teranga Market — Accès");
        this.compteService = Objects.requireNonNull(compteService);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 500));
        setSize(600, 540);
        setLocationRelativeTo(null);

        JPanel racine = new JPanel(new BorderLayout(0, 18));
        racine.setBackground(FOND);
        racine.setBorder(new EmptyBorder(28, 38, 24, 38));
        racine.add(creerEntete(), BorderLayout.NORTH);

        onglets.addTab("Se connecter", creerFormulaireConnexion());
        onglets.addTab("Créer un compte", creerFormulaireInscription());
        racine.add(onglets, BorderLayout.CENTER);

        JButton visiteur = new JButton("Continuer comme visiteur");
        visiteur.addActionListener(event -> ouvrirCatalogueVisiteur());
        racine.add(visiteur, BorderLayout.SOUTH);
        setContentPane(racine);
    }

    private JPanel creerEntete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);

        JLabel titre = new JLabel("Teranga Market");
        titre.setForeground(VERT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 28));
        JLabel sousTitre = new JLabel(
                "Connectez-vous ou créez votre compte client");
        sousTitre.setForeground(TEXTE);
        sousTitre.setBorder(new EmptyBorder(6, 0, 0, 0));

        entete.add(titre, BorderLayout.NORTH);
        entete.add(sousTitre, BorderLayout.CENTER);
        return entete;
    }

    private JPanel creerFormulaireConnexion() {
        JPanel panneau = creerPanneauFormulaire();
        ajouterChamp(panneau, 0, "E-mail", emailConnexion);
        ajouterChamp(panneau, 1, "Mot de passe", motDePasseConnexion);
        configurerMessage(erreurConnexion);
        ajouterComposant(panneau, 2, erreurConnexion);

        JButton bouton = new JButton("Se connecter");
        bouton.addActionListener(event -> connecter(bouton));
        ajouterComposant(panneau, 3, bouton);
        return panneau;
    }

    private JPanel creerFormulaireInscription() {
        JPanel panneau = creerPanneauFormulaire();
        ajouterChamp(panneau, 0, "Nom complet", nomInscription);
        ajouterChamp(panneau, 1, "E-mail", emailInscription);
        ajouterChamp(panneau, 2, "Téléphone", telephoneInscription);
        ajouterChamp(panneau, 3, "Mot de passe", motDePasseInscription);
        JLabel aide = new JLabel("8 caractères minimum");
        aide.setForeground(Color.GRAY);
        ajouterComposant(panneau, 4, aide);
        configurerMessage(erreurInscription);
        ajouterComposant(panneau, 5, erreurInscription);

        JButton bouton = new JButton("Créer mon compte");
        bouton.addActionListener(event -> inscrire(bouton));
        ajouterComposant(panneau, 6, bouton);
        return panneau;
    }

    private JPanel creerPanneauFormulaire() {
        JPanel panneau = new JPanel(new GridBagLayout());
        panneau.setBackground(Color.WHITE);
        panneau.setBorder(new EmptyBorder(22, 24, 22, 24));
        return panneau;
    }

    private void ajouterChamp(JPanel panneau, int ligne, String libelle,
            JTextField champ) {
        GridBagConstraints etiquette = contraintes(ligne, 0);
        etiquette.anchor = GridBagConstraints.LINE_START;
        etiquette.insets = new Insets(8, 0, 8, 12);
        panneau.add(new JLabel(libelle), etiquette);

        GridBagConstraints valeur = contraintes(ligne, 1);
        valeur.fill = GridBagConstraints.HORIZONTAL;
        valeur.weightx = 1;
        valeur.insets = new Insets(8, 0, 8, 0);
        champ.setPreferredSize(new Dimension(220, 34));
        panneau.add(champ, valeur);
    }

    private void ajouterComposant(JPanel panneau, int ligne,
            java.awt.Component composant) {
        GridBagConstraints contraintes = contraintes(ligne, 0);
        contraintes.gridwidth = 2;
        contraintes.fill = GridBagConstraints.HORIZONTAL;
        contraintes.insets = new Insets(6, 0, 6, 0);
        panneau.add(composant, contraintes);
    }

    private GridBagConstraints contraintes(int ligne, int colonne) {
        GridBagConstraints contraintes = new GridBagConstraints();
        contraintes.gridx = colonne;
        contraintes.gridy = ligne;
        contraintes.anchor = GridBagConstraints.WEST;
        return contraintes;
    }

    private void configurerMessage(JLabel message) {
        message.setForeground(ERREUR);
        message.setHorizontalAlignment(SwingConstants.LEFT);
    }

    private void connecter(JButton bouton) {
        erreurConnexion.setText(" ");
        char[] motDePasse = motDePasseConnexion.getPassword();
        if (emailConnexion.getText().isBlank() || motDePasse.length == 0) {
            java.util.Arrays.fill(motDePasse, '\0');
            erreurConnexion.setText("Saisissez votre e-mail et votre mot de passe.");
            return;
        }
        String email = emailConnexion.getText();

        bouton.setEnabled(false);
        erreurConnexion.setForeground(Color.GRAY);
        erreurConnexion.setText("Connexion en cours…");
        new SwingWorker<Optional<Utilisateur>, Void>() {
            @Override
            protected Optional<Utilisateur> doInBackground() throws Exception {
                return compteService.connecter(email, motDePasse);
            }

            @Override
            protected void done() {
                bouton.setEnabled(true);
                try {
                    Optional<Utilisateur> utilisateur = get();
                    if (utilisateur.isPresent()) {
                        motDePasseConnexion.setText("");
                        ouvrirEspace(utilisateur.orElseThrow());
                    } else {
                        erreurConnexion.setForeground(ERREUR);
                        erreurConnexion.setText(
                                "E-mail ou mot de passe incorrect.");
                        motDePasseConnexion.setText("");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreurTechnique(e);
                    erreurConnexion.setForeground(ERREUR);
                    erreurConnexion.setText(
                            "La connexion a été interrompue.");
                } catch (ExecutionException e) {
                    afficherErreurTechnique(e.getCause());
                    erreurConnexion.setForeground(ERREUR);
                    erreurConnexion.setText(
                            "Connexion impossible. Vérifiez la base de données.");
                }
            }
        }.execute();
    }

    private void inscrire(JButton bouton) {
        erreurInscription.setForeground(ERREUR);
        erreurInscription.setText(" ");
        char[] motDePasse = motDePasseInscription.getPassword();
        if (nomInscription.getText().isBlank()
                || emailInscription.getText().isBlank()
                || motDePasse.length < 8) {
            java.util.Arrays.fill(motDePasse, '\0');
            erreurInscription.setText(
                    "Complétez les champs et choisissez un mot de passe de 8 caractères minimum.");
            return;
        }
        String nom = nomInscription.getText();
        String email = emailInscription.getText();
        String telephone = telephoneInscription.getText();

        bouton.setEnabled(false);
        erreurInscription.setForeground(Color.GRAY);
        erreurInscription.setText("Création du compte en cours…");
        new SwingWorker<Client, Void>() {
            @Override
            protected Client doInBackground() throws Exception {
                return compteService.inscrireClient(
                        nom, email, motDePasse, telephone);
            }

            @Override
            protected void done() {
                bouton.setEnabled(true);
                try {
                    Client client = get();
                    onglets.setSelectedIndex(0);
                    emailConnexion.setText(client.getEmail());
                    motDePasseConnexion.setText("");
                    erreurInscription.setForeground(VERT);
                    erreurInscription.setText(
                            "Compte créé. Connectez-vous pour continuer.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreurTechnique(e);
                    erreurInscription.setForeground(ERREUR);
                    erreurInscription.setText(
                            "La création du compte a été interrompue.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    afficherErreurTechnique(cause);
                    erreurInscription.setForeground(ERREUR);
                    if (cause instanceof EmailDejaUtiliseException) {
                        erreurInscription.setText(cause.getMessage());
                    } else if (cause instanceof IllegalArgumentException) {
                        erreurInscription.setText(cause.getMessage());
                    } else {
                        erreurInscription.setText(
                                "Inscription impossible. Vérifiez la base de données.");
                    }
                }
            }
        }.execute();
    }

    private void ouvrirEspace(Utilisateur utilisateur) {
        dispose();
        if (utilisateur instanceof Client) {
            new MarketplaceFrame((Client) utilisateur, compteService)
                    .setVisible(true);
        } else {
            new EspaceRoleFrame(utilisateur, compteService).setVisible(true);
        }
    }

    private void ouvrirCatalogueVisiteur() {
        dispose();
        new MarketplaceFrame().setVisible(true);
    }

    private void afficherErreurTechnique(Throwable erreur) {
        System.err.println("Erreur d'authentification : "
                + erreur.getMessage());
    }
}
