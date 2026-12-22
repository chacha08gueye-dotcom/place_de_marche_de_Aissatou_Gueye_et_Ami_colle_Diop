package sn.isep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.table.DefaultTableModel;
import sn.isep.dao.BoutiqueDaoJdbc;
import sn.isep.modele.Boutique;
import sn.isep.modele.RoleUtilisateur;
import sn.isep.modele.ReleveVendeur;
import sn.isep.modele.SuiviCommande;
import sn.isep.modele.Utilisateur;
import sn.isep.service.BoutiqueService;
import sn.isep.service.CompteService;
import sn.isep.service.DocumentService;
import sn.isep.service.SuiviService;

public class EspaceRoleFrame extends JFrame {
    private static final Color VERT = new Color(31, 94, 68);
    private static final Color VERT_CLAIR = new Color(229, 241, 233);
    private static final Color FOND = new Color(246, 248, 245);
    private static final Color SURFACE = Color.WHITE;
    private static final Color TEXTE = new Color(37, 49, 42);
    private static final Color MUTED = new Color(107, 122, 113);
    private static final Color BORDE = new Color(224, 231, 225);

    private final CompteService compteService;
    private final BoutiqueService boutiqueService;
    private final SuiviService suiviService;
    private final DocumentService documentService;
    private final RoleUtilisateur role;
    private final int utilisateurId;
    private final String utilisateurNom;
    private final DefaultTableModel modeleTable = new DefaultTableModel(
            new Object[]{"ID", "Boutique", "Vendeur", "Statut", "Description"},
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tableau = new JTable(modeleTable);
    private final JLabel message = new JLabel(" ");
    private final List<JButton> boutonsActions = new ArrayList<>();

    public EspaceRoleFrame(Utilisateur utilisateur,
            CompteService compteService) {
        super(titrePour(utilisateur.getRole()));
        this.compteService = compteService;
        this.boutiqueService = new BoutiqueService(
                compteService, new BoutiqueDaoJdbc());
        this.suiviService = new SuiviService();
        this.documentService = new DocumentService();
        this.role = utilisateur.getRole();
        this.utilisateurId = utilisateur.getId();
        this.utilisateurNom = utilisateur.getNom();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 500));
        setSize(980, 620);
        setLocationRelativeTo(null);

        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(FOND);
        racine.add(creerNavigation(utilisateur), BorderLayout.WEST);

        JPanel contenu = new JPanel(new BorderLayout(0, 22));
        contenu.setOpaque(false);
        contenu.setBorder(new EmptyBorder(28, 34, 24, 34));
        contenu.add(creerEntete(utilisateur), BorderLayout.NORTH);
        contenu.add(creerZoneGestion(), BorderLayout.CENTER);
        contenu.add(creerPied(), BorderLayout.SOUTH);
        racine.add(contenu, BorderLayout.CENTER);
        setContentPane(racine);

        if (role != RoleUtilisateur.CLIENT) {
            chargerBoutiques();
        }
    }

    private JPanel creerNavigation(Utilisateur utilisateur) {
            JPanel navigation = new JPanel();
            navigation.setBackground(SURFACE);
            navigation.setPreferredSize(new Dimension(235, 0));
            navigation.setBorder(BorderFactory.createMatteBorder(
                    0, 0, 0, 1, BORDE));
            navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
            navigation.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, BORDE),
                    new EmptyBorder(28, 22, 24, 22)));

            JLabel logo = new JLabel("teranga");
            logo.setForeground(VERT);
            logo.setFont(new Font("SansSerif", Font.BOLD, 27));
            logo.setAlignmentX(LEFT_ALIGNMENT);
            navigation.add(logo);

            JLabel baseline = new JLabel("PLACE DE MARCHÉ");
            baseline.setForeground(MUTED);
            baseline.setFont(new Font("SansSerif", Font.BOLD, 9));
            baseline.setAlignmentX(LEFT_ALIGNMENT);
            navigation.add(baseline);
            navigation.add(Box.createVerticalStrut(42));

            JLabel section = new JLabel("MON ESPACE");
            section.setForeground(MUTED);
            section.setFont(new Font("SansSerif", Font.BOLD, 10));
            section.setAlignmentX(LEFT_ALIGNMENT);
            navigation.add(section);
            navigation.add(Box.createVerticalStrut(12));

            JLabel accueil = new JLabel("  Vue d'ensemble");
            accueil.setOpaque(true);
            accueil.setBackground(VERT_CLAIR);
            accueil.setForeground(VERT);
            accueil.setFont(new Font("SansSerif", Font.BOLD, 13));
            accueil.setBorder(new EmptyBorder(11, 12, 11, 12));
            accueil.setAlignmentX(LEFT_ALIGNMENT);
            accueil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            navigation.add(accueil);
            navigation.add(Box.createVerticalGlue());

            JPanel profil = new JPanel();
            profil.setOpaque(false);
            profil.setLayout(new BoxLayout(profil, BoxLayout.Y_AXIS));
            profil.setAlignmentX(LEFT_ALIGNMENT);
            JLabel avatar = new JLabel(initiales(utilisateur.getNom()));
            avatar.setOpaque(true);
            avatar.setBackground(VERT);
            avatar.setForeground(Color.WHITE);
            avatar.setFont(new Font("SansSerif", Font.BOLD, 16));
            avatar.setHorizontalAlignment(JLabel.CENTER);
            avatar.setPreferredSize(new Dimension(46, 46));
            avatar.setMaximumSize(new Dimension(46, 46));
            avatar.setBorder(new EmptyBorder(12, 0, 12, 0));
            profil.add(avatar);
            profil.add(Box.createVerticalStrut(9));
            JLabel nom = new JLabel(utilisateur.getNom());
            nom.setForeground(TEXTE);
            nom.setFont(new Font("SansSerif", Font.BOLD, 13));
            profil.add(nom);
            JLabel roleLabel = new JLabel(roleLibelle(role));
            roleLabel.setForeground(MUTED);
            roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
            profil.add(roleLabel);
            navigation.add(profil);
            return navigation;
    }

    private JPanel creerEntete(Utilisateur utilisateur) {
        JPanel entete = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D dessin = (Graphics2D) graphics.create();
                dessin.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                dessin.setPaint(new GradientPaint(0, 0, VERT,
                        getWidth(), getHeight(),
                        new Color(47, 126, 91)));
                dessin.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                dessin.dispose();
            }
        };
        entete.setOpaque(false);
        entete.setBorder(new EmptyBorder(28, 32, 28, 32));
        entete.setPreferredSize(new Dimension(0, 150));

        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        JLabel badge = new JLabel(roleLibelle(role).toUpperCase());
        badge.setForeground(new Color(219, 239, 226));
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        JLabel titre = new JLabel("Bienvenue, " + utilisateur.getNom());
        titre.setForeground(Color.WHITE);
        titre.setFont(new Font("SansSerif", Font.BOLD, 27));
        JLabel sousTitre = new JLabel(sousTitrePour(role));
        sousTitre.setForeground(new Color(228, 241, 233));
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        textes.add(badge);
        textes.add(Box.createVerticalStrut(8));
        textes.add(titre);
        textes.add(Box.createVerticalStrut(7));
        textes.add(sousTitre);
        entete.add(textes, BorderLayout.CENTER);

        JLabel monogramme = new JLabel(initiales(utilisateur.getNom()));
        monogramme.setOpaque(true);
        monogramme.setBackground(new Color(255, 255, 255, 35));
        monogramme.setForeground(Color.WHITE);
        monogramme.setFont(new Font("SansSerif", Font.BOLD, 24));
        monogramme.setHorizontalAlignment(JLabel.CENTER);
        monogramme.setPreferredSize(new Dimension(82, 82));
        monogramme.setBorder(new EmptyBorder(22, 0, 22, 0));
        entete.add(monogramme, BorderLayout.EAST);
        return entete;
    }

    private JPanel creerZoneGestion() {
        JPanel zone = new JPanel(new BorderLayout(0, 16));
        zone.setOpaque(false);
        zone.add(creerActions(), BorderLayout.NORTH);

        JPanel carteTableau = new JPanel(new BorderLayout(0, 12));
        carteTableau.setBackground(SURFACE);
        carteTableau.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(18, 18, 18, 18)));
        JLabel titre = new JLabel(role == RoleUtilisateur.ADMIN
                ? "Toutes les boutiques" : "Mes boutiques");
        titre.setForeground(TEXTE);
        titre.setFont(new Font("SansSerif", Font.BOLD, 17));
        carteTableau.add(titre, BorderLayout.NORTH);
        tableau.setRowHeight(30);
        tableau.getTableHeader().setReorderingAllowed(false);
        tableau.setShowGrid(false);
        tableau.setIntercellSpacing(new Dimension(0, 0));
        JScrollPane defilement = new JScrollPane(tableau);
        defilement.setBorder(BorderFactory.createLineBorder(BORDE));
        carteTableau.add(defilement, BorderLayout.CENTER);
        zone.add(carteTableau, BorderLayout.CENTER);
        return zone;
    }

    private JPanel creerActions() {
        JPanel actions = new JPanel(new BorderLayout(0, 12));
        actions.setOpaque(false);

        JLabel titre = new JLabel("Raccourcis");
        titre.setForeground(TEXTE);
        titre.setFont(new Font("SansSerif", Font.BOLD, 17));
        actions.add(titre, BorderLayout.NORTH);

        JPanel cartes = new JPanel(new GridLayout(0, 4, 12, 12));
        cartes.setOpaque(false);
        cartes.add(creerCarteAction("Actualiser",
                "Recharger les boutiques", "↻",
                event -> chargerBoutiques()));

        if (role == RoleUtilisateur.VENDEUR) {
            cartes.add(creerCarteAction("Nouvelle boutique",
                    "Créer une demande", "+",
                    event -> ouvrirFormulaireBoutique()));
            cartes.add(creerCarteAction("Expéditions",
                    "Suivre les commandes", "→",
                    event -> ouvrirExpeditions()));
            cartes.add(creerCarteAction("Relevé vendeur",
                    "Imprimer les commissions", "≡",
                    event -> imprimerReleve()));
        } else if (role == RoleUtilisateur.ADMIN) {
            cartes.add(creerCarteAction("Valider",
                    "Approuver une boutique", "✓",
                    event -> modifierBoutique(
                            "validée", false, boutiqueService::valider)));
            cartes.add(creerCarteAction("Suspendre",
                    "Bloquer une boutique", "!",
                    event -> modifierBoutique(
                            "suspendue", true, boutiqueService::suspendre)));
            cartes.add(creerCarteAction("Réactiver",
                    "Rouvrir une boutique", "↺",
                    event -> modifierBoutique(
                            "réactivée", false, boutiqueService::reactiver)));
        }
        actions.add(cartes, BorderLayout.CENTER);
        return actions;
    }

    private JPanel creerCarteAction(String titre, String description,
            String symbole, java.awt.event.ActionListener action) {
        JPanel carte = new JPanel(new BorderLayout(10, 8));
        carte.setBackground(SURFACE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(14, 14, 14, 14)));

        JLabel icone = new JLabel(symbole);
        icone.setOpaque(true);
        icone.setBackground(VERT_CLAIR);
        icone.setForeground(VERT);
        icone.setFont(new Font("SansSerif", Font.BOLD, 18));
        icone.setHorizontalAlignment(JLabel.CENTER);
        icone.setPreferredSize(new Dimension(38, 38));
        carte.add(icone, BorderLayout.WEST);

        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        JLabel titreLabel = new JLabel(titre);
        titreLabel.setForeground(TEXTE);
        titreLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setForeground(MUTED);
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        textes.add(titreLabel);
        textes.add(Box.createVerticalStrut(3));
        textes.add(descriptionLabel);
        carte.add(textes, BorderLayout.CENTER);

        JButton bouton = new JButton("Ouvrir");
        bouton.setForeground(VERT);
        bouton.setFont(new Font("SansSerif", Font.BOLD, 11));
        bouton.setBorderPainted(false);
        bouton.setContentAreaFilled(false);
        bouton.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));
        bouton.addActionListener(action);
        boutonsActions.add(bouton);
        carte.add(bouton, BorderLayout.EAST);
        return carte;
    }

    private void imprimerReleve() {
        modifierBoutonActif(true);
        message.setText("Préparation du relevé…");
        new SwingWorker<List<ReleveVendeur>, Void>() {
            @Override
            protected List<ReleveVendeur> doInBackground()
                    throws SQLException {
                return suiviService.listerReleveVendeur(utilisateurId);
            }

            @Override
            protected void done() {
                modifierBoutonActif(false);
                try {
                    List<ReleveVendeur> lignes = get();
                    documentService.imprimer(
                            documentService.creerReleve(
                                    utilisateurNom, lignes),
                            "Relevé vendeur");
                    message.setText(lignes.isEmpty()
                            ? "Aucun mouvement à imprimer."
                            : "Relevé préparé.");
                } catch (InterruptedException erreur) {
                    Thread.currentThread().interrupt();
                    message.setText("Préparation interrompue.");
                } catch (ExecutionException erreur) {
                    message.setText("Impossible de charger le relevé.");
                } catch (PrinterException erreur) {
                    message.setText("Impossible d'imprimer le relevé.");
                }
            }
        }.execute();
    }

    private void ouvrirExpeditions() {
        JDialog dialogue = new JDialog(this, "Expéditions", true);
        dialogue.setSize(650, 430);
        dialogue.setLocationRelativeTo(this);
        dialogue.setLayout(new BorderLayout(0, 12));
        dialogue.getRootPane().setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Commandes à expédier");
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        titre.setForeground(VERT);
        dialogue.add(titre, BorderLayout.NORTH);

        DefaultListModel<SuiviCommande> modele = new DefaultListModel<>();
        JList<SuiviCommande> liste = new JList<>(modele);
        liste.setFixedCellHeight(58);
        liste.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> liste, Object valeur, int index,
                    boolean selectionne, boolean focus) {
                JLabel composant = (JLabel) super.getListCellRendererComponent(
                        liste, valeur, index, selectionne, focus);
                if (valeur instanceof SuiviCommande suivi) {
                    composant.setText("<html><b>Commande n°"
                            + suivi.getId() + "</b> · "
                            + suivi.getStatutExpedition()
                            + "<br>Suivi : " + suivi.getNumeroSuivi()
                            + "</html>");
                }
                return composant;
            }
        });
        dialogue.add(new JScrollPane(liste), BorderLayout.CENTER);

        JLabel statut = new JLabel("Chargement…");
        JButton marquer = new JButton("Marquer expédiée");
        marquer.addActionListener(event -> {
            SuiviCommande suivi = liste.getSelectedValue();
            if (suivi == null) {
                statut.setText("Sélectionnez une commande.");
                return;
            }
            marquer.setEnabled(false);
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws SQLException {
                    return suiviService.expedier(
                            suivi.getId(), utilisateurId);
                }

                @Override
                protected void done() {
                    marquer.setEnabled(true);
                    try {
                        statut.setText(get()
                                ? "Commande expédiée."
                                : "Cette commande est déjà expédiée.");
                        chargerExpeditions(modele, statut);
                    } catch (InterruptedException erreur) {
                        Thread.currentThread().interrupt();
                        statut.setText("Opération interrompue.");
                    } catch (ExecutionException erreur) {
                        statut.setText("Impossible d'expédier la commande.");
                    }
                }
            }.execute();
        });

        JPanel bas = new JPanel(new BorderLayout(12, 0));
        bas.add(statut, BorderLayout.CENTER);
        bas.add(marquer, BorderLayout.EAST);
        dialogue.add(bas, BorderLayout.SOUTH);
        chargerExpeditions(modele, statut);
        dialogue.setVisible(true);
    }

    private void chargerExpeditions(
            DefaultListModel<SuiviCommande> modele, JLabel statut) {
        new SwingWorker<List<SuiviCommande>, Void>() {
            @Override
            protected List<SuiviCommande> doInBackground()
                    throws SQLException {
                return suiviService.listerPourVendeur(utilisateurId);
            }

            @Override
            protected void done() {
                try {
                    List<SuiviCommande> suivis = get();
                    modele.clear();
                    for (SuiviCommande suivi : suivis) {
                        modele.addElement(suivi);
                    }
                    statut.setText(suivis.isEmpty()
                            ? "Aucune commande." : suivis.size()
                                    + " commande(s) trouvée(s).");
                } catch (InterruptedException erreur) {
                    Thread.currentThread().interrupt();
                    statut.setText("Chargement interrompu.");
                } catch (ExecutionException erreur) {
                    statut.setText("Impossible de charger les commandes.");
                }
            }
        }.execute();
    }

    private JPanel creerPied() {
        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);

        message.setForeground(new Color(75, 85, 78));
        pied.add(message, BorderLayout.CENTER);

        JButton deconnexion = new JButton("Se déconnecter");
        deconnexion.addActionListener(event -> deconnecter());
        pied.add(deconnexion, BorderLayout.EAST);
        return pied;
    }

    private void ouvrirFormulaireBoutique() {
        JTextField nom = new JTextField(24);
        JTextArea description = new JTextArea(4, 24);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JTextField reversement = new JTextField(24);

        JPanel formulaire = new JPanel(new BorderLayout(8, 8));
        JPanel champs = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        champs.add(new JLabel("Nom de la boutique *"));
        champs.add(nom);
        champs.add(new JLabel("Description"));
        champs.add(new JScrollPane(description));
        champs.add(new JLabel("Coordonnées de reversement *"));
        champs.add(reversement);
        formulaire.add(champs, BorderLayout.CENTER);

        int resultat = JOptionPane.showConfirmDialog(this, formulaire,
                "Demande d'ouverture", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (resultat != JOptionPane.OK_OPTION) {
            return;
        }
        if (nom.getText().isBlank() || reversement.getText().isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Le nom et les coordonnées de reversement sont obligatoires.",
                    "Formulaire incomplet", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nomBoutique = nom.getText();
        String descriptionBoutique = description.getText();
        String coordonnees = reversement.getText();
        modifierBoutonActif(true);
        message.setText("Envoi de la demande…");

        new SwingWorker<Boutique, Void>() {
            @Override
            protected Boutique doInBackground() throws SQLException {
                return boutiqueService.demanderOuverture(
                        nomBoutique, descriptionBoutique, coordonnees);
            }

            @Override
            protected void done() {
                modifierBoutonActif(false);
                try {
                    Boutique boutique = get();
                    message.setText("Demande envoyée : "
                            + boutique.getNom() + " (en attente de validation).");
                    chargerBoutiques();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreur(e);
                } catch (ExecutionException e) {
                    afficherErreur(e.getCause());
                }
            }
        }.execute();
    }

    private void modifierBoutique(String action, boolean confirmer,
            ModificationBoutique operation) {
        int ligne = tableau.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez une boutique dans la liste.",
                    "Sélection requise", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (confirmer && JOptionPane.showConfirmDialog(this,
                "Confirmer la suspension de cette boutique ?",
                "Confirmation", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }

        int boutiqueId = ((Number) modeleTable.getValueAt(ligne, 0)).intValue();
        modifierBoutonActif(true);
        message.setText("Modification en cours…");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws SQLException {
                return operation.executer(boutiqueId);
            }

            @Override
            protected void done() {
                modifierBoutonActif(false);
                try {
                    if (get()) {
                        message.setText("Boutique " + action + ".");
                        chargerBoutiques();
                    } else {
                        message.setText(
                                "Action impossible : vérifiez le statut actuel de la boutique.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreur(e);
                } catch (ExecutionException e) {
                    afficherErreur(e.getCause());
                }
            }
        }.execute();
    }

    private void chargerBoutiques() {
        if (role == RoleUtilisateur.CLIENT) {
            return;
        }
        modifierBoutonActif(true);
        message.setText("Chargement des boutiques…");
        new SwingWorker<List<Boutique>, Void>() {
            @Override
            protected List<Boutique> doInBackground() throws SQLException {
                if (role == RoleUtilisateur.VENDEUR) {
                    return boutiqueService.listerMesBoutiques();
                }
                return boutiqueService.listerToutes();
            }

            @Override
            protected void done() {
                modifierBoutonActif(false);
                try {
                    List<Boutique> boutiques = get();
                    modeleTable.setRowCount(0);
                    for (Boutique boutique : boutiques) {
                        modeleTable.addRow(new Object[]{
                            boutique.getId(),
                            boutique.getNom(),
                            boutique.getVendeur().getNom(),
                            boutique.getStatut(),
                            boutique.getDescription()
                        });
                    }
                    message.setText(boutiques.size()
                            + " boutique(s) affichée(s).");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreur(e);
                } catch (ExecutionException e) {
                    afficherErreur(e.getCause());
                }
            }
        }.execute();
    }

    private void modifierBoutonActif(boolean actif) {
        for (JButton bouton : boutonsActions) {
            bouton.setEnabled(!actif);
        }
    }

    private void afficherErreur(Throwable erreur) {
        System.err.println("Erreur gestion boutique : "
                + erreur.getMessage());
        message.setText("Une erreur est survenue. Vérifiez la base de données.");
    }

    private void deconnecter() {
        compteService.deconnecter();
        dispose();
        new ConnexionFrame(compteService).setVisible(true);
    }

    private static String titrePour(RoleUtilisateur role) {
        switch (role) {
            case CLIENT:
                return "Espace client";
            case VENDEUR:
                return "Espace vendeur";
            case ADMIN:
                return "Espace administrateur";
            default:
                throw new IllegalArgumentException("Rôle utilisateur inconnu.");
        }
    }

    private static String roleLibelle(RoleUtilisateur role) {
        switch (role) {
            case CLIENT:
                return "Espace client";
            case VENDEUR:
                return "Espace vendeur";
            case ADMIN:
                return "Espace administrateur";
            default:
                throw new IllegalArgumentException("Rôle utilisateur inconnu.");
        }
    }

    private static String sousTitrePour(RoleUtilisateur role) {
        switch (role) {
            case CLIENT:
                return "Consultez vos commandes et votre activité.";
            case VENDEUR:
                return "Gérez votre boutique, vos expéditions et vos revenus.";
            case ADMIN:
                return "Validez, suspendez ou réactivez les boutiques.";
            default:
                throw new IllegalArgumentException("Rôle utilisateur inconnu.");
        }
    }

    private static String initiales(String nom) {
        if (nom == null || nom.isBlank()) {
            return "TM";
        }
        String[] parties = nom.trim().split("\\s+");
        if (parties.length == 1) {
            return parties[0].substring(0,
                    Math.min(2, parties[0].length())).toUpperCase();
        }
        return (parties[0].substring(0, 1)
                + parties[parties.length - 1].substring(0, 1))
                .toUpperCase();
    }

    @FunctionalInterface
    private interface ModificationBoutique {
        boolean executer(int boutiqueId) throws SQLException;
    }
}
