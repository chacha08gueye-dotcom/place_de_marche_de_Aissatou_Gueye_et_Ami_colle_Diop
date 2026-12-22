package sn.isep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.print.PrinterException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import sn.isep.modele.AdresseLivraison;
import sn.isep.modele.Boutique;
import sn.isep.modele.Categorie;
import sn.isep.modele.Client;
import sn.isep.modele.EtatProduit;
import sn.isep.modele.LignePanier;
import sn.isep.modele.Offre;
import sn.isep.modele.Panier;
import sn.isep.modele.Produit;
import sn.isep.modele.SuiviCommande;
import sn.isep.modele.Vendeur;
import sn.isep.service.AdresseLivraisonService;
import sn.isep.service.CommandeService;
import sn.isep.service.CompteService;
import sn.isep.service.ClientService;
import sn.isep.service.DocumentService;
import sn.isep.service.SoldeInsuffisantException;
import sn.isep.service.StockInsuffisantException;
import sn.isep.service.SuiviService;

public class MarketplaceFrame extends JFrame {
    private static final Color GREEN = new Color(31, 94, 68);
    private static final Color TEXT = new Color(39, 49, 43);
    private static final Color MUTED = new Color(116, 128, 119);
    private static final Color BACKGROUND = new Color(248, 249, 246);
    private static final Color LINE = new Color(229, 234, 228);
    private static final String ALL_CATEGORIES = "Tout le catalogue";

    private final List<Offre> offres = creerOffresExemple();
    private final Client client;
    private final ClientService clientService;
    private final CompteService compteService;
    private final AdresseLivraisonService adresseLivraisonService;
    private final CommandeService commandeService;
    private final SuiviService suiviService;
    private final DocumentService documentService;
    private final JPanel grilleProduits = new JPanel(new GridLayout(0, 3, 16, 16));
    private final Map<String, JButton> boutonsCategorie = new LinkedHashMap<>();
    private final Map<Integer, JLabel> labelsStock = new LinkedHashMap<>();
    private final JTextField recherche = new JTextField();
    private final JButton boutonPanier = new JButton();
    private final JLabel soldeClient = new JLabel();
    private String categorieActive = ALL_CATEGORIES;

    public MarketplaceFrame() {
        this(new Client(0, "Visiteur", "", "", ""), null);
    }

    public MarketplaceFrame(Client client) {
        this(client, null);
    }

    public MarketplaceFrame(Client client, CompteService compteService) {
        super("Teranga Market");
        this.client = Objects.requireNonNull(client);
        this.clientService = new ClientService(
                new Panier(this.client));
        this.compteService = compteService;
        this.adresseLivraisonService = this.client.getId() > 0
                ? new AdresseLivraisonService() : null;
        this.commandeService = this.client.getId() > 0
                ? new CommandeService() : null;
        this.suiviService = this.client.getId() > 0
                ? new SuiviService() : null;
        this.documentService = new DocumentService();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 650));
        setSize(1280, 820);
        setLocationRelativeTo(null);

        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(BACKGROUND);
        racine.add(creerNavigation(), BorderLayout.WEST);
        racine.add(creerContenu(), BorderLayout.CENTER);
        setContentPane(racine);
        actualiserProduits();
    }

    private JPanel creerNavigation() {
        JPanel navigation = new JPanel();
        navigation.setBackground(Color.WHITE);
        navigation.setPreferredSize(new Dimension(225, 0));
        navigation.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, LINE),
                new EmptyBorder(27, 18, 18, 18)));
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("teranga");
        logo.setFont(new Font("SansSerif", Font.BOLD, 29));
        logo.setForeground(GREEN);
        JLabel baseline = new JLabel("LE MARCHÉ DU QUOTIDIEN");
        baseline.setFont(new Font("SansSerif", Font.BOLD, 9));
        baseline.setForeground(MUTED);
        navigation.add(logo);
        navigation.add(Box.createVerticalStrut(3));
        navigation.add(baseline);
        navigation.add(Box.createVerticalStrut(38));

        JLabel section = new JLabel("CATÉGORIES");
        section.setForeground(MUTED);
        section.setFont(new Font("SansSerif", Font.BOLD, 10));
        navigation.add(section);
        navigation.add(Box.createVerticalStrut(12));
        for (String nom : Arrays.asList(ALL_CATEGORIES, "Mode", "Maison",
                "Beauté", "Électronique", "Épicerie")) {
            JButton bouton = new JButton(nom);
            bouton.setHorizontalAlignment(SwingConstants.LEFT);
            bouton.setFont(new Font("SansSerif", Font.PLAIN, 13));
            bouton.setBorder(new EmptyBorder(11, 12, 11, 8));
            bouton.setFocusPainted(false);
            bouton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            bouton.setAlignmentX(Component.LEFT_ALIGNMENT);
            bouton.addActionListener(event -> {
                categorieActive = nom;
                actualiserCategories();
                actualiserProduits();
            });
            boutonsCategorie.put(nom, bouton);
            navigation.add(bouton);
            navigation.add(Box.createVerticalStrut(3));
        }

        navigation.add(Box.createVerticalGlue());
        JPanel encart = new JPanel();
        encart.setBackground(new Color(239, 246, 240));
        encart.setBorder(new EmptyBorder(14, 13, 14, 13));
        encart.setLayout(new BoxLayout(encart, BoxLayout.Y_AXIS));
        encart.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel encartTitre = new JLabel("Achetez local");
        encartTitre.setForeground(GREEN);
        encartTitre.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel encartTexte = new JLabel(
                "<html><div style='width:155px'>Des boutiques d’ici et des trouvailles pour tous les jours.</div></html>");
        encartTexte.setForeground(MUTED);
        encartTexte.setFont(new Font("SansSerif", Font.PLAIN, 11));
        encart.add(encartTitre);
        encart.add(Box.createVerticalStrut(6));
        encart.add(encartTexte);
        navigation.add(encart);
        navigation.add(Box.createVerticalStrut(14));

        JLabel demo = new JLabel("DÉMONSTRATION · DONNÉES D’EXEMPLE");
        demo.setForeground(MUTED);
        demo.setFont(new Font("SansSerif", Font.PLAIN, 8));
        navigation.add(demo);
        actualiserCategories();
        return navigation;
    }

    private JPanel creerContenu() {
        JPanel contenu = new JPanel(new BorderLayout());
        contenu.setBackground(BACKGROUND);
        contenu.add(creerEntete(), BorderLayout.NORTH);

        JPanel page = new JPanel();
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(25, 28, 30, 28));
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.add(creerBanniere());
        page.add(Box.createVerticalStrut(26));

        JPanel titreSection = new JPanel(new BorderLayout());
        titreSection.setOpaque(false);
        JLabel titre = new JLabel("À découvrir cette semaine");
        titre.setForeground(TEXT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 21));
        JButton toutVoir = bouton("Tout voir", GREEN, false);
        toutVoir.addActionListener(event -> {
            categorieActive = ALL_CATEGORIES;
            recherche.setText("");
            actualiserCategories();
            actualiserProduits();
        });
        titreSection.add(titre, BorderLayout.WEST);
        titreSection.add(toutVoir, BorderLayout.EAST);
        titreSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        page.add(titreSection);
        page.add(Box.createVerticalStrut(5));

        JLabel description = new JLabel("Une sélection de nos boutiques partenaires");
        description.setForeground(MUTED);
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(description);
        page.add(Box.createVerticalStrut(18));

        grilleProduits.setOpaque(false);
        grilleProduits.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(grilleProduits);

        JScrollPane defilement = new JScrollPane(page);
        defilement.setBorder(null);
        defilement.getViewport().setBackground(BACKGROUND);
        defilement.getVerticalScrollBar().setUnitIncrement(18);
        contenu.add(defilement, BorderLayout.CENTER);
        return contenu;
    }

    private JPanel creerEntete() {
        JPanel entete = new JPanel(new BorderLayout(18, 0));
        entete.setBackground(Color.WHITE);
        entete.setBorder(new EmptyBorder(16, 28, 16, 28));
        entete.setPreferredSize(new Dimension(0, 76));

        JPanel informations = new JPanel();
        informations.setOpaque(false);
        informations.setLayout(new BoxLayout(informations, BoxLayout.Y_AXIS));
        JLabel lieu = new JLabel("Dakar, Sénégal");
        lieu.setForeground(MUTED);
        lieu.setFont(new Font("SansSerif", Font.PLAIN, 12));
        informations.add(lieu);
        if (client.getId() > 0) {
            soldeClient.setForeground(GREEN);
            soldeClient.setFont(new Font("SansSerif", Font.BOLD, 12));
            informations.add(soldeClient);
            actualiserSolde();
        }
        entete.add(informations, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 11, 0));
        actions.setOpaque(false);
        recherche.setPreferredSize(new Dimension(270, 40));
        recherche.setFont(new Font("SansSerif", Font.PLAIN, 13));
        recherche.setForeground(TEXT);
        recherche.setToolTipText("Rechercher un produit ou une boutique");
        recherche.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                new EmptyBorder(0, 11, 0, 11)));
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                actualiserProduits();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                actualiserProduits();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                actualiserProduits();
            }
        });
        boutonPanier.setFont(new Font("SansSerif", Font.BOLD, 12));
        boutonPanier.setForeground(Color.WHITE);
        boutonPanier.setBackground(GREEN);
        boutonPanier.setFocusPainted(false);
        boutonPanier.setBorder(new EmptyBorder(12, 17, 12, 17));
        boutonPanier.addActionListener(event -> ouvrirPanier());
        actions.add(recherche);
        if (adresseLivraisonService != null) {
            JButton adresses = new JButton("Mes adresses");
            adresses.addActionListener(event -> ouvrirAdresses());
            actions.add(adresses);
        }
        if (suiviService != null) {
            JButton suivi = new JButton("Suivi");
            suivi.addActionListener(event -> ouvrirSuivi());
            actions.add(suivi);
        }
        if (compteService != null) {
            JButton deconnexion = new JButton("Déconnexion");
            deconnexion.addActionListener(event -> deconnecter());
            actions.add(deconnexion);
        }
        actions.add(boutonPanier);
        entete.add(actions, BorderLayout.EAST);
        actualiserCompteurPanier();
        return entete;
    }

    private void ouvrirSuivi() {
        JDialog dialogue = new JDialog(this, "Suivi de mes commandes", true);
        dialogue.setSize(700, 450);
        dialogue.setLocationRelativeTo(this);
        dialogue.setLayout(new BorderLayout(0, 12));
        dialogue.getRootPane().setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Suivi de mes commandes");
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        titre.setForeground(TEXT);
        dialogue.add(titre, BorderLayout.NORTH);

        DefaultListModel<SuiviCommande> modele = new DefaultListModel<>();
        JList<SuiviCommande> liste = new JList<>(modele);
        liste.setFixedCellHeight(62);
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
                            + suivi.getStatutCommande()
                            + "<br>Paiement : " + suivi.getStatutPaiement()
                            + " · Expédition : "
                            + suivi.getStatutExpedition()
                            + " · Suivi : " + suivi.getNumeroSuivi()
                            + "</html>");
                }
                return composant;
            }
        });
        dialogue.add(new JScrollPane(liste), BorderLayout.CENTER);

        JLabel message = new JLabel("Chargement…");
        message.setForeground(MUTED);
        dialogue.add(message, BorderLayout.SOUTH);

        new SwingWorker<List<SuiviCommande>, Void>() {
            @Override
            protected List<SuiviCommande> doInBackground() throws Exception {
                return suiviService.listerPourClient(client.getId());
            }

            @Override
            protected void done() {
                try {
                    List<SuiviCommande> suivis = get();
                    modele.clear();
                    for (SuiviCommande suivi : suivis) {
                        modele.addElement(suivi);
                    }
                    message.setText(suivis.isEmpty()
                            ? "Aucune commande." : suivis.size()
                                    + " commande(s) trouvée(s).");
                } catch (InterruptedException erreur) {
                    Thread.currentThread().interrupt();
                    message.setText("Chargement interrompu.");
                } catch (java.util.concurrent.ExecutionException erreur) {
                    message.setText("Impossible de charger le suivi.");
                }
            }
        }.execute();
        dialogue.setVisible(true);
    }

    private void ouvrirAdresses() {
        JDialog dialogue = new JDialog(this, "Mes adresses de livraison", true);
        dialogue.setSize(620, 520);
        dialogue.setLocationRelativeTo(this);
        dialogue.setLayout(new BorderLayout(0, 12));
        dialogue.getContentPane().setBackground(Color.WHITE);
        dialogue.getRootPane().setBorder(new EmptyBorder(20, 20, 18, 20));

        JLabel titre = new JLabel("Mes adresses de livraison");
        titre.setForeground(TEXT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        dialogue.add(titre, BorderLayout.NORTH);

        DefaultListModel<AdresseLivraison> modele =
                new DefaultListModel<>();
        JList<AdresseLivraison> liste = new JList<>(modele);
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setFixedCellHeight(72);
        liste.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> liste, Object valeur, int index,
                    boolean selectionne, boolean focus) {
                JLabel composant = (JLabel) super.getListCellRendererComponent(
                        liste, valeur, index, selectionne, focus);
                if (valeur instanceof AdresseLivraison adresse) {
                    String defaut = adresse.isParDefaut()
                            ? " · Adresse par défaut" : "";
                    composant.setText("<html><b>" + adresse.getLibelle()
                            + defaut + "</b><br>" + adresse.getAdresse()
                            + ", " + adresse.getVille()
                            + (adresse.getTelephone() == null
                                    ? "" : " · " + adresse.getTelephone())
                            + "</html>");
                }
                return composant;
            }
        });
        JScrollPane defilement = new JScrollPane(liste);
        defilement.setBorder(BorderFactory.createLineBorder(LINE));
        dialogue.add(defilement, BorderLayout.CENTER);

        JLabel message = new JLabel(" ");
        message.setForeground(MUTED);
        JPanel bas = new JPanel(new BorderLayout(0, 10));
        bas.setOpaque(false);
        bas.add(message, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton ajouter = bouton("Ajouter", GREEN, true);
        JButton parDefaut = bouton("Définir par défaut", GREEN, false);
        JButton supprimer = bouton("Supprimer", MUTED, false);
        JButton fermer = bouton("Fermer", MUTED, false);
        ajouter.addActionListener(event -> ajouterAdresse(modele, message));
        parDefaut.addActionListener(event -> definirAdresseParDefaut(
                liste, modele, message));
        supprimer.addActionListener(event -> supprimerAdresse(
                liste, modele, message));
        fermer.addActionListener(event -> dialogue.dispose());
        actions.add(ajouter);
        actions.add(parDefaut);
        actions.add(supprimer);
        actions.add(fermer);
        bas.add(actions, BorderLayout.SOUTH);
        dialogue.add(bas, BorderLayout.SOUTH);

        chargerAdresses(modele, message, liste);
        dialogue.setVisible(true);
    }

    private void chargerAdresses(DefaultListModel<AdresseLivraison> modele,
            JLabel message, JList<AdresseLivraison> liste) {
        message.setText("Chargement des adresses…");
        new SwingWorker<List<AdresseLivraison>, Void>() {
            @Override
            protected List<AdresseLivraison> doInBackground()
                    throws Exception {
                return adresseLivraisonService.listerPour(client);
            }

            @Override
            protected void done() {
                try {
                    modele.clear();
                    for (AdresseLivraison adresse : get()) {
                        modele.addElement(adresse);
                    }
                    message.setText(modele.isEmpty()
                            ? "Aucune adresse enregistrée."
                            : modele.getSize() + " adresse(s) enregistrée(s).");
                    if (liste == null) {
                        return;
                    }
                    for (int i = 0; i < modele.getSize(); i++) {
                        if (modele.getElementAt(i).isParDefaut()) {
                            liste.setSelectedIndex(i);
                            break;
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreurAdresse(e, message);
                } catch (java.util.concurrent.ExecutionException e) {
                    afficherErreurAdresse(e.getCause(), message);
                }
            }
        }.execute();
    }

    private void ajouterAdresse(DefaultListModel<AdresseLivraison> modele,
            JLabel message) {
        AdresseLivraison adresse = saisirAdresse();
        if (adresse == null) {
            return;
        }
        message.setText("Ajout de l'adresse…");
        new SwingWorker<AdresseLivraison, Void>() {
            @Override
            protected AdresseLivraison doInBackground() throws Exception {
                return adresseLivraisonService.ajouterPour(client, adresse);
            }

            @Override
            protected void done() {
                try {
                    get();
                    message.setText("Adresse ajoutée.");
                    chargerAdresses(modele, message, null);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreurAdresse(e, message);
                } catch (java.util.concurrent.ExecutionException e) {
                    afficherErreurAdresse(e.getCause(), message);
                }
            }
        }.execute();
    }

    private void definirAdresseParDefaut(JList<AdresseLivraison> liste,
            DefaultListModel<AdresseLivraison> modele, JLabel message) {
        AdresseLivraison adresse = liste.getSelectedValue();
        if (adresse == null) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez une adresse.",
                    "Sélection requise", JOptionPane.WARNING_MESSAGE);
            return;
        }
        message.setText("Modification de l'adresse par défaut…");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return adresseLivraisonService.definirParDefaut(
                        client, adresse.getId());
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        message.setText("Adresse par défaut mise à jour.");
                        chargerAdresses(modele, message, liste);
                    } else {
                        message.setText("Cette adresse n'existe plus.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreurAdresse(e, message);
                } catch (java.util.concurrent.ExecutionException e) {
                    afficherErreurAdresse(e.getCause(), message);
                }
            }
        }.execute();
    }

    private void supprimerAdresse(JList<AdresseLivraison> liste,
            DefaultListModel<AdresseLivraison> modele, JLabel message) {
        AdresseLivraison adresse = liste.getSelectedValue();
        if (adresse == null) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez une adresse.",
                    "Sélection requise", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Supprimer l'adresse \"" + adresse.getLibelle() + "\" ?",
                "Confirmation", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        message.setText("Suppression de l'adresse…");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return adresseLivraisonService.supprimerPour(
                        client, adresse.getId());
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        message.setText("Adresse supprimée.");
                        chargerAdresses(modele, message, liste);
                    } else {
                        message.setText("Cette adresse n'existe plus.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreurAdresse(e, message);
                } catch (java.util.concurrent.ExecutionException e) {
                    afficherErreurAdresse(e.getCause(), message);
                }
            }
        }.execute();
    }

    private AdresseLivraison saisirAdresse() {
        JTextField libelle = new JTextField(24);
        JTextField adresse = new JTextField(24);
        JTextField ville = new JTextField(24);
        JTextField telephone = new JTextField(24);
        JCheckBox parDefaut = new JCheckBox("Adresse par défaut");

        JPanel formulaire = new JPanel(new GridLayout(0, 1, 4, 4));
        formulaire.add(new JLabel("Libellé *"));
        formulaire.add(libelle);
        formulaire.add(new JLabel("Adresse *"));
        formulaire.add(adresse);
        formulaire.add(new JLabel("Ville *"));
        formulaire.add(ville);
        formulaire.add(new JLabel("Téléphone"));
        formulaire.add(telephone);
        formulaire.add(parDefaut);

        int resultat = JOptionPane.showConfirmDialog(this, formulaire,
                "Ajouter une adresse", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (resultat != JOptionPane.OK_OPTION) {
            return null;
        }
        try {
            return new AdresseLivraison(0, libelle.getText(),
                    adresse.getText(), ville.getText(), telephone.getText(),
                    parDefaut.isSelected());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Formulaire incomplet", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void afficherErreurAdresse(Throwable erreur, JLabel message) {
        System.err.println("Erreur gestion des adresses : "
                + erreur.getMessage());
        message.setForeground(new Color(177, 42, 42));
        message.setText("Impossible de gérer les adresses. "
                + "Vérifiez la base de données.");
    }

    private void afficherErreurCommande(Throwable erreur, JDialog dialogue) {
        System.err.println("Erreur commande : " + erreur.getMessage());
        String message;
        if (erreur instanceof SoldeInsuffisantException
                || erreur instanceof StockInsuffisantException) {
            message = erreur.getMessage();
        } else {
            message = "La commande n'a pas pu être enregistrée. "
                    + "Vérifiez la base de données.";
        }
        JOptionPane.showMessageDialog(dialogue,
                message,
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void actualiserSolde() {
        if (client.getId() > 0) {
            soldeClient.setText("Solde : "
                    + formaterPrix(client.getSolde()));
        }
    }

    private void deconnecter() {
        compteService.deconnecter();
        dispose();
        new ConnexionFrame(compteService).setVisible(true);
    }

    private JPanel creerBanniere() {
        JPanel banniere = new JPanel(new BorderLayout(15, 0)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(235, 243, 232));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        banniere.setOpaque(false);
        banniere.setBorder(new EmptyBorder(25, 28, 25, 24));
        banniere.setMaximumSize(new Dimension(Integer.MAX_VALUE, 178));

        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        JLabel bienvenue = new JLabel("BIENVENUE CHEZ TERANGA");
        bienvenue.setFont(new Font("SansSerif", Font.BOLD, 10));
        bienvenue.setForeground(GREEN);
        JLabel titre = new JLabel("<html>Le meilleur d’ici,<br>juste à côté.</html>");
        titre.setFont(new Font("SansSerif", Font.BOLD, 27));
        titre.setForeground(TEXT);
        JLabel sousTitre = new JLabel("Découvrez les produits de vos boutiques locales.");
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sousTitre.setForeground(MUTED);
        textes.add(bienvenue);
        textes.add(Box.createVerticalStrut(8));
        textes.add(titre);
        textes.add(Box.createVerticalStrut(7));
        textes.add(sousTitre);

        JLabel illustration = new JLabel("🧺", SwingConstants.CENTER);
        illustration.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 62));
        illustration.setPreferredSize(new Dimension(130, 105));
        banniere.add(textes, BorderLayout.CENTER);
        banniere.add(illustration, BorderLayout.EAST);
        return banniere;
    }

    private JPanel creerCarte(Offre offre) {
        Produit produit = offre.getProduit();
        String categorie = produit.getCategorie().getNom();
        JPanel carte = new JPanel(new BorderLayout(0, 9));
        carte.setBackground(Color.WHITE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                new EmptyBorder(9, 9, 10, 9)));
        carte.setPreferredSize(new Dimension(240, 278));

        JPanel visuel = new JPanel(new BorderLayout());
        visuel.setBackground(couleurCategorie(categorie));
        visuel.setPreferredSize(new Dimension(0, 126));
        JLabel imageProduit = creerImageProduit(produit);
        visuel.add(imageProduit, BorderLayout.CENTER);
        JLabel etat = new JLabel(offre.getEtat() == EtatProduit.NEUF ? " NEUF " : " OCCASION ");
        etat.setOpaque(true);
        etat.setBackground(Color.WHITE);
        etat.setForeground(GREEN);
        etat.setFont(new Font("SansSerif", Font.BOLD, 9));
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
        badge.setOpaque(false);
        badge.add(etat);
        visuel.add(badge, BorderLayout.NORTH);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        JLabel famille = new JLabel(categorie.toUpperCase(Locale.ROOT));
        famille.setForeground(MUTED);
        famille.setFont(new Font("SansSerif", Font.BOLD, 9));
        JLabel nom = new JLabel(produit.getNom());
        nom.setForeground(TEXT);
        nom.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel boutique = new JLabel(offre.getBoutique().getNom());
        boutique.setForeground(MUTED);
        boutique.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JLabel stock = new JLabel();
        stock.setForeground(MUTED);
        stock.setFont(new Font("SansSerif", Font.PLAIN, 11));
        stock.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        stock.setToolTipText("Cliquer pour voir tous les motifs");
        stock.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                ouvrirDetailsProduit(offre);
            }
        });
        labelsStock.put(offre.getId(), stock);
        actualiserLabelStock(offre, stock);
        JLabel couleurs = new JLabel("Couleurs : "
                + produit.getAttributs().getOrDefault(
                        "couleurs", "Non renseignées"));
        couleurs.setForeground(MUTED);
        couleurs.setFont(new Font("SansSerif", Font.PLAIN, 11));
        details.add(famille);
        details.add(Box.createVerticalStrut(4));
        details.add(nom);
        details.add(Box.createVerticalStrut(3));
        details.add(boutique);
        details.add(Box.createVerticalStrut(3));
        details.add(stock);
        details.add(Box.createVerticalStrut(3));
        details.add(couleurs);
        details.add(Box.createVerticalGlue());

        JPanel pied = new JPanel(new BorderLayout(5, 0));
        pied.setOpaque(false);
        JLabel prix = new JLabel(formaterPrix(offre.getPrix()));
        prix.setForeground(GREEN);
        prix.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton ajouter = bouton("+ Ajouter", GREEN, true);
        ajouter.addActionListener(event -> ajouterAuPanier(offre));
        pied.add(prix, BorderLayout.WEST);
        pied.add(ajouter, BorderLayout.EAST);
        details.add(Box.createVerticalStrut(11));
        details.add(pied);
        carte.add(visuel, BorderLayout.NORTH);
        carte.add(details, BorderLayout.CENTER);
        return carte;
    }

    private void ouvrirDetailsProduit(Offre offre) {
        Produit produit = offre.getProduit();
        JDialog dialogue = new JDialog(this, "Détails du produit", true);
        dialogue.setSize(620, 620);
        dialogue.setLocationRelativeTo(this);
        dialogue.setLayout(new BorderLayout(18, 18));
        dialogue.getContentPane().setBackground(Color.WHITE);
        dialogue.getRootPane().setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel titre = new JLabel(produit.getNom());
        titre.setForeground(TEXT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 24));
        dialogue.add(titre, BorderLayout.NORTH);

        JPanel contenu = new JPanel(new BorderLayout(18, 18));
        contenu.setOpaque(false);
        contenu.add(creerImageProduit(produit), BorderLayout.WEST);

        JPanel informations = new JPanel();
        informations.setOpaque(false);
        informations.setLayout(new BoxLayout(informations, BoxLayout.Y_AXIS));
        JLabel boutique = new JLabel("Boutique : "
                + offre.getBoutique().getNom());
        JLabel prix = new JLabel("Prix : " + formaterPrix(offre.getPrix()));
        JLabel stock = new JLabel("Stock disponible : "
                + offre.getStockDisponible());
        JLabel couleurs = new JLabel("Couleurs : "
                + produit.getAttributs().getOrDefault(
                        "couleurs", "Non renseignées"));
        JLabel description = new JLabel("<html><b>Description :</b><br>"
                + produit.getDescription() + "</html>");
        for (JLabel ligne : new JLabel[]{
                boutique, prix, stock, couleurs, description}) {
            ligne.setForeground(TEXT);
            ligne.setFont(new Font("SansSerif", Font.PLAIN, 13));
            ligne.setAlignmentX(Component.LEFT_ALIGNMENT);
            informations.add(ligne);
            informations.add(Box.createVerticalStrut(10));
        }
        contenu.add(informations, BorderLayout.CENTER);
        dialogue.add(contenu, BorderLayout.CENTER);

        JPanel motifs = new JPanel(new BorderLayout(8, 8));
        motifs.setOpaque(false);
        JLabel titreMotifs = new JLabel("Tous les motifs disponibles");
        titreMotifs.setForeground(GREEN);
        titreMotifs.setFont(new Font("SansSerif", Font.BOLD, 16));
        motifs.add(titreMotifs, BorderLayout.NORTH);

        DefaultListModel<String> modeleMotifs = new DefaultListModel<>();
        String liste = produit.getAttributs().getOrDefault(
                "motifs", "Motif standard");
        for (String motif : liste.split(" • ")) {
            modeleMotifs.addElement(motif);
        }
        JList<String> listeMotifs = new JList<>(modeleMotifs);
        listeMotifs.setFixedCellHeight(32);
        listeMotifs.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listeMotifs.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane defilement = new JScrollPane(listeMotifs);
        defilement.setPreferredSize(new Dimension(0, 150));
        motifs.add(defilement, BorderLayout.CENTER);
        JPanel choixCouleur = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        choixCouleur.setOpaque(false);
        JLabel etiquetteCouleur = new JLabel("Choisir une couleur :");
        etiquetteCouleur.setForeground(TEXT);
        String couleursDisponibles = produit.getAttributs().getOrDefault(
                "couleurs", "");
        String[] couleursOptions = couleursDisponibles.split(", ");
        JComboBox<String> couleur = new JComboBox<>(couleursOptions);
        JButton verifier = bouton("Vérifier", GREEN, true);
        JLabel resultat = new JLabel(" ");
        resultat.setForeground(MUTED);
        verifier.addActionListener(event -> {
            String couleurChoisie = (String) couleur.getSelectedItem();
            boolean existe = couleurChoisie != null
                    && couleursDisponibles.toLowerCase(Locale.ROOT)
                            .contains(couleurChoisie.toLowerCase(Locale.ROOT));
            if (existe) {
                resultat.setForeground(GREEN);
                resultat.setText("Disponible : " + couleurChoisie);
            } else {
                resultat.setForeground(new Color(177, 42, 42));
                resultat.setText("Cette couleur n'est pas disponible.");
            }
        });
        choixCouleur.add(etiquetteCouleur);
        choixCouleur.add(couleur);
        choixCouleur.add(verifier);
        choixCouleur.add(resultat);
        motifs.add(choixCouleur, BorderLayout.SOUTH);
        dialogue.add(motifs, BorderLayout.SOUTH);

        dialogue.setVisible(true);
    }

    private JLabel creerImageProduit(Produit produit) {
        String nomImage = produit.getAttributs().get("image");
        java.net.URL ressource = nomImage == null ? null
                : MarketplaceFrame.class.getResource("/images/" + nomImage);
        if (ressource != null) {
            ImageIcon image = new ImageIcon(ressource);
            Image reduite = image.getImage().getScaledInstance(
                    220, 126, Image.SCALE_SMOOTH);
            JLabel etiquette = new JLabel(new ImageIcon(reduite),
                    SwingConstants.CENTER);
            etiquette.setOpaque(true);
            etiquette.setBackground(Color.WHITE);
            return etiquette;
        }

        JLabel etiquette = new JLabel(
                produit.getAttributs().getOrDefault("icone", "🛍"),
                SwingConstants.CENTER);
        etiquette.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 51));
        return etiquette;
    }

    private void actualiserProduits() {
        if (grilleProduits == null || recherche == null) {
            return;
        }
        grilleProduits.removeAll();
        labelsStock.clear();
        String terme = recherche.getText().trim().toLowerCase(Locale.ROOT);
        int resultats = 0;
        for (Offre offre : offres) {
            Produit produit = offre.getProduit();
            String nomCategorie = produit.getCategorie().getNom();
            boolean correspondCategorie = ALL_CATEGORIES.equals(categorieActive)
                    || nomCategorie.equalsIgnoreCase(categorieActive);
            boolean correspondRecherche = terme.isEmpty()
                    || contient(produit.getNom(), terme)
                    || contient(produit.getDescription(), terme)
                    || contient(produit.getMarque(), terme)
                    || contient(offre.getBoutique().getNom(), terme);
            if (offre.isActive() && correspondCategorie && correspondRecherche) {
                grilleProduits.add(creerCarte(offre));
                resultats++;
            }
        }
        if (resultats == 0) {
            JLabel vide = new JLabel("Aucun produit ne correspond à votre recherche.");
            vide.setForeground(MUTED);
            vide.setFont(new Font("SansSerif", Font.PLAIN, 14));
            grilleProduits.add(vide);
        }
        grilleProduits.revalidate();
        grilleProduits.repaint();
    }

    private void ajouterAuPanier(Offre offre) {
        LignePanier ligneExistante = null;
        for (LignePanier ligne : clientService.consulterPanier().getLignes()) {
            if (ligne.getOffre().getId() == offre.getId()) {
                ligneExistante = ligne;
                break;
            }
        }
        int quantiteActuelle = ligneExistante == null ? 0 : ligneExistante.getQuantite();
        if (quantiteActuelle >= offre.getStockDisponible()) {
            JOptionPane.showMessageDialog(this, "Le stock disponible est insuffisant.",
                    "Stock épuisé", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ligneExistante == null) {
            clientService.ajouterAuPanier(new LignePanier(offre, 1));
        } else {
            ligneExistante.setQuantite(quantiteActuelle + 1);
        }
        actualiserCompteurPanier();
        actualiserStockProduits();
    }

    private void ouvrirPanier() {
        JDialog dialogue = new JDialog(this, "Votre panier", true);
        dialogue.setSize(500, 490);
        dialogue.setLocationRelativeTo(this);
        dialogue.setLayout(new BorderLayout(0, 12));
        dialogue.getContentPane().setBackground(Color.WHITE);
        dialogue.getRootPane().setBorder(new EmptyBorder(20, 20, 18, 20));

        JLabel titre = new JLabel("Votre panier");
        titre.setForeground(TEXT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        dialogue.add(titre, BorderLayout.NORTH);

        JPanel lignes = new JPanel();
        lignes.setOpaque(false);
        lignes.setLayout(new BoxLayout(lignes, BoxLayout.Y_AXIS));
        JScrollPane liste = new JScrollPane(lignes);
        liste.setBorder(null);
        liste.getViewport().setBackground(Color.WHITE);
        dialogue.add(liste, BorderLayout.CENTER);

        JPanel bas = new JPanel(new BorderLayout(0, 12));
        bas.setOpaque(false);
        JLabel total = new JLabel();
        total.setForeground(GREEN);
        total.setFont(new Font("SansSerif", Font.BOLD, 16));
        JPanel actions = new JPanel(new BorderLayout(10, 0));
        actions.setOpaque(false);
        JButton vider = bouton("Vider le panier", MUTED, false);
        JButton commander = bouton("Commander", GREEN, true);
        JButton fermer = bouton("Continuer mes achats", GREEN, true);
        fermer.addActionListener(event -> dialogue.dispose());
        actions.add(vider, BorderLayout.WEST);
        actions.add(commander, BorderLayout.CENTER);
        actions.add(fermer, BorderLayout.EAST);
        bas.add(total, BorderLayout.NORTH);
        bas.add(actions, BorderLayout.SOUTH);
        dialogue.add(bas, BorderLayout.SOUTH);

        vider.addActionListener(event -> {
            if (JOptionPane.showConfirmDialog(dialogue,
                    "Voulez-vous vraiment vider le panier ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                clientService.viderPanier();
                actualiserCompteurPanier();
                actualiserPanier(lignes, total, vider, commander);
                actualiserStockProduits();
            }
        });
        commander.addActionListener(event -> passerCommande(
                dialogue, lignes, total, vider, commander));
        actualiserPanier(lignes, total, vider, commander);
        dialogue.setVisible(true);
    }

    private void actualiserPanier(JPanel lignes, JLabel total, JButton vider,
            JButton commander) {
        lignes.removeAll();
        List<LignePanier> elements = new ArrayList<>(
                clientService.consulterPanier().getLignes());
        if (elements.isEmpty()) {
            JLabel vide = new JLabel("Votre panier est encore vide.");
            vide.setForeground(MUTED);
            vide.setBorder(new EmptyBorder(20, 0, 20, 0));
            lignes.add(vide);
        } else {
            for (LignePanier ligne : elements) {
                JPanel rangee = new JPanel(new BorderLayout(12, 0));
                rangee.setOpaque(false);
                rangee.setBorder(new EmptyBorder(11, 2, 11, 2));
                JPanel description = new JPanel();
                description.setOpaque(false);
                description.setLayout(new BoxLayout(description, BoxLayout.Y_AXIS));
                JLabel nom = new JLabel(ligne.getOffre().getProduit().getNom());
                nom.setForeground(TEXT);
                nom.setFont(new Font("SansSerif", Font.BOLD, 13));
                JLabel quantite = new JLabel(ligne.getQuantite() + " × "
                        + formaterPrix(ligne.getOffre().getPrix()));
                quantite.setForeground(MUTED);
                quantite.setFont(new Font("SansSerif", Font.PLAIN, 11));
                description.add(nom);
                description.add(Box.createVerticalStrut(4));
                description.add(quantite);

                JButton diminuer = bouton("−", MUTED, false);
                diminuer.addActionListener(event -> modifierQuantite(
                        ligne, -1, lignes, total, vider, commander));
                JButton augmenter = bouton("+", GREEN, false);
                augmenter.addActionListener(event -> modifierQuantite(
                        ligne, 1, lignes, total, vider, commander));
                JButton retirer = bouton("Retirer", MUTED, false);
                retirer.addActionListener(event -> {
                    clientService.retirerDuPanier(ligne);
                    actualiserCompteurPanier();
                    actualiserPanier(lignes, total, vider, commander);
                    actualiserStockProduits();
                });
                JPanel prixEtAction = new JPanel();
                prixEtAction.setOpaque(false);
                prixEtAction.setLayout(new BoxLayout(prixEtAction, BoxLayout.Y_AXIS));
                JLabel sousTotal = new JLabel(formaterPrix(
                        BigDecimal.valueOf(ligne.calculerSousTotal())));
                sousTotal.setForeground(GREEN);
                sousTotal.setFont(new Font("SansSerif", Font.BOLD, 12));
                sousTotal.setAlignmentX(Component.RIGHT_ALIGNMENT);
                JPanel commandesQuantite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
                commandesQuantite.setOpaque(false);
                commandesQuantite.add(diminuer);
                commandesQuantite.add(new JLabel(String.valueOf(ligne.getQuantite())));
                commandesQuantite.add(augmenter);
                commandesQuantite.add(retirer);
                prixEtAction.add(sousTotal);
                prixEtAction.add(Box.createVerticalStrut(5));
                prixEtAction.add(commandesQuantite);

                rangee.add(description, BorderLayout.CENTER);
                rangee.add(prixEtAction, BorderLayout.EAST);
                rangee.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
                lignes.add(rangee);
                lignes.add(new javax.swing.JSeparator());
            }
        }
        total.setText("Total : " + formaterPrix(
                BigDecimal.valueOf(clientService.calculerTotal())));
        vider.setEnabled(!elements.isEmpty());
        commander.setEnabled(!elements.isEmpty());
        lignes.revalidate();
        lignes.repaint();
    }

    private void modifierQuantite(LignePanier ligne, int variation,
            JPanel lignes, JLabel total, JButton vider, JButton commander) {
        int nouvelleQuantite = ligne.getQuantite() + variation;
        if (nouvelleQuantite > ligne.getOffre().getStockDisponible()) {
            JOptionPane.showMessageDialog(this, "Le stock disponible est insuffisant.",
                    "Stock épuisé", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nouvelleQuantite <= 0) {
            clientService.retirerDuPanier(ligne);
        } else {
            ligne.setQuantite(nouvelleQuantite);
        }
        actualiserCompteurPanier();
        actualiserPanier(lignes, total, vider, commander);
        actualiserStockProduits();
    }

    private void passerCommande(JDialog dialogue, JPanel lignes, JLabel total,
            JButton vider, JButton commander) {
        if (commandeService == null) {
            JOptionPane.showMessageDialog(dialogue,
                    "Connectez-vous pour passer une commande.",
                    "Connexion requise", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        commander.setEnabled(false);
        new SwingWorker<AdresseLivraison, Void>() {
            @Override
            protected AdresseLivraison doInBackground() throws Exception {
                return adresseLivraisonService.listerPour(client).stream()
                        .filter(AdresseLivraison::isParDefaut)
                        .findFirst()
                        .orElse(null);
            }

            @Override
            protected void done() {
                try {
                    AdresseLivraison adresse = get();
                    if (adresse == null) {
                        commander.setEnabled(true);
                        JOptionPane.showMessageDialog(dialogue,
                                "Ajoutez une adresse de livraison par défaut.",
                                "Adresse requise",
                                JOptionPane.WARNING_MESSAGE);
                        ouvrirAdresses();
                        return;
                    }
                    if (JOptionPane.showConfirmDialog(dialogue,
                            "Confirmer la commande pour l'adresse "
                                    + adresse.getLibelle() + " ?",
                            "Confirmation", JOptionPane.YES_NO_OPTION,
                            JOptionPane.INFORMATION_MESSAGE)
                            != JOptionPane.YES_OPTION) {
                        commander.setEnabled(true);
                        return;
                    }
                    validerCommande(dialogue, adresse, lignes, total,
                            vider, commander);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    commander.setEnabled(true);
                    afficherErreurCommande(e, dialogue);
                } catch (java.util.concurrent.ExecutionException e) {
                    commander.setEnabled(true);
                    afficherErreurCommande(e.getCause(), dialogue);
                }
            }
        }.execute();
    }

    private void validerCommande(JDialog dialogue, AdresseLivraison adresse,
            JPanel lignes, JLabel total, JButton vider, JButton commander) {
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return commandeService.passerCommande(client,
                        clientService.consulterPanier(), adresse);
            }

            @Override
            protected void done() {
                try {
                    int commandeId = get();
                    List<LignePanier> lignesCommande = new ArrayList<>(
                            clientService.consulterPanier().getLignes());
                    BigDecimal totalCommande = BigDecimal.valueOf(
                            clientService.calculerTotal());
                    for (LignePanier ligne : lignesCommande) {
                        ligne.getOffre().reserverStock(ligne.getQuantite());
                    }
                    clientService.viderPanier();
                    client.setSolde(client.getSolde().subtract(
                            totalCommande));
                    actualiserSolde();
                    actualiserStockProduits();
                    actualiserCompteurPanier();
                    actualiserPanier(lignes, total, vider, commander);
                    JOptionPane.showMessageDialog(dialogue,
                            "Commande n°" + commandeId + " enregistrée.",
                            "Commande confirmée",
                            JOptionPane.INFORMATION_MESSAGE);
                    if (JOptionPane.showConfirmDialog(dialogue,
                            "Imprimer la facture de cette commande ?",
                            "Facture", JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE)
                            == JOptionPane.YES_OPTION) {
                        documentService.imprimer(
                                documentService.creerFacture(
                                        commandeId, client, adresse,
                                        lignesCommande, totalCommande),
                                "Facture commande n°" + commandeId);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    commander.setEnabled(true);
                    afficherErreurCommande(e, dialogue);
                } catch (java.util.concurrent.ExecutionException e) {
                    commander.setEnabled(true);
                    afficherErreurCommande(e.getCause(), dialogue);
                } catch (PrinterException e) {
                    afficherErreurCommande(e, dialogue);
                }
            }
        }.execute();
    }

    private void actualiserCategories() {
        for (Map.Entry<String, JButton> entree : boutonsCategorie.entrySet()) {
            boolean active = entree.getKey().equals(categorieActive);
            entree.getValue().setForeground(active ? GREEN : TEXT);
            entree.getValue().setBackground(active
                    ? new Color(239, 246, 240) : Color.WHITE);
        }
    }

    private void actualiserCompteurPanier() {
        int nombreArticles = 0;
        for (LignePanier ligne : clientService.consulterPanier().getLignes()) {
            nombreArticles += ligne.getQuantite();
        }
        boutonPanier.setText("Panier (" + nombreArticles + ")");
    }

    private void actualiserStockProduits() {
        for (Offre offre : offres) {
            JLabel label = labelsStock.get(offre.getId());
            if (label != null) {
                actualiserLabelStock(offre, label);
            }
        }
    }

    private void actualiserLabelStock(Offre offre, JLabel label) {
        int quantitePanier = clientService.consulterPanier().getLignes()
                .stream()
                .filter(ligne -> ligne.getOffre().getId() == offre.getId())
                .mapToInt(LignePanier::getQuantite)
                .sum();
        int stockRestant = offre.getStockDisponible() - quantitePanier;
        label.setText("Stock restant : " + stockRestant);
    }

    private JButton bouton(String texte, Color couleur, boolean rempli) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("SansSerif", Font.BOLD, 11));
        bouton.setForeground(rempli ? Color.WHITE : couleur);
        bouton.setBackground(rempli ? couleur : Color.WHITE);
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(rempli ? couleur : LINE),
                new EmptyBorder(8, 10, 8, 10)));
        return bouton;
    }

    private boolean contient(String texte, String terme) {
        return texte != null && texte.toLowerCase(Locale.ROOT).contains(terme);
    }

    private String formaterPrix(BigDecimal prix) {
        return NumberFormat.getIntegerInstance(Locale.FRANCE).format(prix) + " FCFA";
    }

    private Color couleurCategorie(String categorie) {
        switch (categorie) {
            case "Mode":
                return new Color(246, 235, 225);
            case "Maison":
                return new Color(235, 239, 226);
            case "Beauté":
                return new Color(247, 231, 233);
            case "Électronique":
                return new Color(230, 235, 245);
            default:
                return new Color(239, 239, 220);
        }
    }

    private static List<Offre> creerOffresExemple() {
        List<Offre> offres = new ArrayList<>();
        ajouterOffre(offres, 1, "Sac en tissu wax", "Sac artisanal en tissu wax",
                "Fatima Hijab", "Mode", "🧵", "12 500",
                "sac-wax.png",
                "Bleu wax, Rouge, Vert",
                "Wax géométrique • Wax floral • Wax rayé • Wax étoilé");
        ajouterOffre(offres, 2, "Panier tressé", "Panier artisanal tressé à la main",
                "Fatima Hijab", "Maison", "🧺", "8 500",
                "panier-tresse.png",
                "Naturel, Marron",
                "Tressage croisé • Tressage en spirale • Motif chevron");
        ajouterOffre(offres, 3, "Huile de baobab", "Soin naturel nourrissant",
                "Fatima Hijab", "Beauté", "🌿", "6 000",
                "huile-baobab.png",
                "Naturel",
                "Naturel • Doré • Foncé");
        ajouterOffre(offres, 4, "Écouteurs sans fil", "Écouteurs avec étui de recharge",
                "Fatima Hijab", "Électronique", "🎧", "18 500",
                "ecouteurs.png",
                "Noir, Blanc",
                "Sans motif • Lignes fines • Texture carbone");
        ajouterOffre(offres, 5, "Tunique artisanale", "Tunique légère en coton",
                "Fatima Hijab", "Mode", "👘", "16 000",
                "tunique.png",
                "Bleu, Blanc, Rouge",
                "Broderie florale • Broderie géométrique • Motif étoilé");
        ajouterOffre(offres, 6, "Miel local", "Miel pur récolté au Sénégal",
                "Fatima Hijab", "Épicerie", "🍯", "4 500",
                "miel.png",
                "Naturel",
                "Naturel • Doré • Ambré");
        return offres;
    }

    private static void ajouterOffre(List<Offre> offres, int id, String nom,
            String description, String boutiqueNom, String categorieNom,
            String icone, String prix, String image, String couleurs,
            String motifs) {
        Vendeur vendeur = new Vendeur(id, boutiqueNom, "", "", "");
        Boutique boutique = new Boutique(id, vendeur, boutiqueNom,
                "Produits sélectionnés localement", "Wave : 78 675 9 75");
        Categorie categorie = new Categorie(id, categorieNom, "");
        Produit produit = new Produit(id, nom, description, boutiqueNom, categorie);
        produit.ajouterAttribut("icone", icone);
        produit.ajouterAttribut("image", image);
        produit.ajouterAttribut("couleurs", couleurs);
        produit.ajouterAttribut("motifs", motifs);
        Offre offre = new Offre(id, produit, boutique, new BigDecimal(prix.replace(" ", "")),
                20, EtatProduit.NEUF);
        offre.setActive(true);
        offres.add(offre);
    }
}
