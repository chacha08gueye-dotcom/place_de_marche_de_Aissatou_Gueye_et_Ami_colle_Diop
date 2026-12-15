package sn.isep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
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
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import sn.isep.modele.Boutique;
import sn.isep.modele.Categorie;
import sn.isep.modele.Client;
import sn.isep.modele.EtatProduit;
import sn.isep.modele.LignePanier;
import sn.isep.modele.Offre;
import sn.isep.modele.Panier;
import sn.isep.modele.Produit;
import sn.isep.modele.Vendeur;
import sn.isep.service.CompteService;
import sn.isep.service.ClientService;

public class MarketplaceFrame extends JFrame {
    private static final Color GREEN = new Color(31, 94, 68);
    private static final Color TEXT = new Color(39, 49, 43);
    private static final Color MUTED = new Color(116, 128, 119);
    private static final Color BACKGROUND = new Color(248, 249, 246);
    private static final Color LINE = new Color(229, 234, 228);
    private static final String ALL_CATEGORIES = "Tout le catalogue";

    private final List<Offre> offres = creerOffresExemple();
    private final ClientService clientService;
    private final CompteService compteService;
    private final JPanel grilleProduits = new JPanel(new GridLayout(0, 3, 16, 16));
    private final Map<String, JButton> boutonsCategorie = new LinkedHashMap<>();
    private final JTextField recherche = new JTextField();
    private final JButton boutonPanier = new JButton();
    private String categorieActive = ALL_CATEGORIES;

    public MarketplaceFrame() {
        this(new Client(0, "Visiteur", "", "", ""), null);
    }

    public MarketplaceFrame(Client client) {
        this(client, null);
    }

    public MarketplaceFrame(Client client, CompteService compteService) {
        super("Teranga Market");
        this.clientService = new ClientService(
                new Panier(Objects.requireNonNull(client)));
        this.compteService = compteService;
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

        JLabel lieu = new JLabel("Dakar, Sénégal");
        lieu.setForeground(MUTED);
        lieu.setFont(new Font("SansSerif", Font.PLAIN, 12));
        entete.add(lieu, BorderLayout.WEST);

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
        JLabel icone = new JLabel(produit.getAttributs().getOrDefault("icone", "🛍"),
                SwingConstants.CENTER);
        icone.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 51));
        visuel.add(icone, BorderLayout.CENTER);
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
        details.add(famille);
        details.add(Box.createVerticalStrut(4));
        details.add(nom);
        details.add(Box.createVerticalStrut(3));
        details.add(boutique);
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

    private void actualiserProduits() {
        if (grilleProduits == null || recherche == null) {
            return;
        }
        grilleProduits.removeAll();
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
        JButton fermer = bouton("Continuer mes achats", GREEN, true);
        fermer.addActionListener(event -> dialogue.dispose());
        actions.add(vider, BorderLayout.WEST);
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
                actualiserPanier(lignes, total, vider);
            }
        });
        actualiserPanier(lignes, total, vider);
        dialogue.setVisible(true);
    }

    private void actualiserPanier(JPanel lignes, JLabel total, JButton vider) {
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
                        ligne, -1, lignes, total, vider));
                JButton augmenter = bouton("+", GREEN, false);
                augmenter.addActionListener(event -> modifierQuantite(
                        ligne, 1, lignes, total, vider));
                JButton retirer = bouton("Retirer", MUTED, false);
                retirer.addActionListener(event -> {
                    clientService.retirerDuPanier(ligne);
                    actualiserCompteurPanier();
                    actualiserPanier(lignes, total, vider);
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
        lignes.revalidate();
        lignes.repaint();
    }

    private void modifierQuantite(LignePanier ligne, int variation,
            JPanel lignes, JLabel total, JButton vider) {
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
        actualiserPanier(lignes, total, vider);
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
                "Atelier Nafi", "Mode", "🧵", "12 500");
        ajouterOffre(offres, 2, "Panier tressé", "Panier artisanal tressé à la main",
                "Maison Baobab", "Maison", "🧺", "8 500");
        ajouterOffre(offres, 3, "Huile de baobab", "Soin naturel nourrissant",
                "Jardin de Dakar", "Beauté", "🌿", "6 000");
        ajouterOffre(offres, 4, "Écouteurs sans fil", "Écouteurs avec étui de recharge",
                "Tech Teranga", "Électronique", "🎧", "18 500");
        ajouterOffre(offres, 5, "Tunique artisanale", "Tunique légère en coton",
                "Atelier Nafi", "Mode", "👘", "16 000");
        ajouterOffre(offres, 6, "Miel local", "Miel pur récolté au Sénégal",
                "Ruchers du Sahel", "Épicerie", "🍯", "4 500");
        return offres;
    }

    private static void ajouterOffre(List<Offre> offres, int id, String nom,
            String description, String boutiqueNom, String categorieNom,
            String icone, String prix) {
        Vendeur vendeur = new Vendeur(id, boutiqueNom, "", "", "");
        Boutique boutique = new Boutique(id, vendeur, boutiqueNom,
                "Produits sélectionnés localement", "Wave : 78 675 9 75");
        Categorie categorie = new Categorie(id, categorieNom, "");
        Produit produit = new Produit(id, nom, description, boutiqueNom, categorie);
        produit.ajouterAttribut("icone", icone);
        Offre offre = new Offre(id, produit, boutique, new BigDecimal(prix.replace(" ", "")),
                20, EtatProduit.NEUF);
        offre.setActive(true);
        offres.add(offre);
    }
}
