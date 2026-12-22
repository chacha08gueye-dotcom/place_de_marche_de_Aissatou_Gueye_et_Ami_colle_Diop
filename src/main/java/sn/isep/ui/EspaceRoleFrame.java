package sn.isep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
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

        JPanel racine = new JPanel(new BorderLayout(0, 18));
        racine.setBackground(new Color(248, 249, 246));
        racine.setBorder(new EmptyBorder(28, 36, 24, 36));
        racine.add(creerEntete(utilisateur), BorderLayout.NORTH);
        racine.add(creerZoneGestion(), BorderLayout.CENTER);
        racine.add(creerPied(), BorderLayout.SOUTH);
        setContentPane(racine);

        if (role != RoleUtilisateur.CLIENT) {
            chargerBoutiques();
        }
    }

    private JPanel creerEntete(Utilisateur utilisateur) {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);

        JLabel titre = new JLabel(titrePour(role));
        titre.setForeground(VERT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 27));
        JLabel bienvenue = new JLabel("Bienvenue, "
                + utilisateur.getNom());
        bienvenue.setForeground(new Color(75, 85, 78));

        entete.add(titre, BorderLayout.NORTH);
        entete.add(bienvenue, BorderLayout.SOUTH);
        return entete;
    }

    private JPanel creerZoneGestion() {
        JPanel zone = new JPanel(new BorderLayout(0, 12));
        zone.setOpaque(false);
        zone.add(creerActions(), BorderLayout.NORTH);

        tableau.setRowHeight(30);
        tableau.getTableHeader().setReorderingAllowed(false);
        zone.add(new JScrollPane(tableau), BorderLayout.CENTER);
        return zone;
    }

    private JPanel creerActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);

        JButton actualiser = new JButton("Actualiser");
        actualiser.addActionListener(event -> chargerBoutiques());
        boutonsActions.add(actualiser);
        actions.add(actualiser);

        if (role == RoleUtilisateur.VENDEUR) {
            JButton demander = new JButton("Demander l'ouverture d'une boutique");
            demander.addActionListener(event -> ouvrirFormulaireBoutique());
            boutonsActions.add(demander);
            actions.add(demander);
            JButton expedier = new JButton("Expédier mes commandes");
            expedier.addActionListener(event -> ouvrirExpeditions());
            boutonsActions.add(expedier);
            actions.add(expedier);
            JButton releve = new JButton("Imprimer le relevé");
            releve.addActionListener(event -> imprimerReleve());
            boutonsActions.add(releve);
            actions.add(releve);
        } else if (role == RoleUtilisateur.ADMIN) {
            JButton valider = new JButton("Valider");
            valider.addActionListener(event -> modifierBoutique(
                    "validée", false, boutiqueService::valider));
            JButton suspendre = new JButton("Suspendre");
            suspendre.addActionListener(event -> modifierBoutique(
                    "suspendue", true, boutiqueService::suspendre));
            JButton reactiver = new JButton("Réactiver");
            reactiver.addActionListener(event -> modifierBoutique(
                    "réactivée", false, boutiqueService::reactiver));
            boutonsActions.add(valider);
            boutonsActions.add(suspendre);
            boutonsActions.add(reactiver);
            actions.add(valider);
            actions.add(suspendre);
            actions.add(reactiver);
        }
        return actions;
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

    @FunctionalInterface
    private interface ModificationBoutique {
        boolean executer(int boutiqueId) throws SQLException;
    }
}
