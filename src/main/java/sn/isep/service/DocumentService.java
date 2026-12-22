package sn.isep.service;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import sn.isep.modele.AdresseLivraison;
import sn.isep.modele.Client;
import sn.isep.modele.LignePanier;
import sn.isep.modele.ReleveVendeur;

public class DocumentService {
    private static final NumberFormat PRIX =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("fr-SN"));
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public List<String> creerFacture(int commandeId, Client client,
            AdresseLivraison adresse, List<LignePanier> lignes,
            BigDecimal total) {
        if (commandeId <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant de commande doit être positif.");
        }
        Objects.requireNonNull(client);
        Objects.requireNonNull(adresse);
        Objects.requireNonNull(lignes);
        Objects.requireNonNull(total);

        List<String> texte = new ArrayList<>();
        texte.add("TERANGA MARKET - FACTURE");
        texte.add("Commande n° " + commandeId);
        texte.add("Date : " + DATE.format(LocalDateTime.now()));
        texte.add("Client : " + client.getNom());
        texte.add("E-mail : " + client.getEmail());
        texte.add("Livraison : " + adresse.getLibelle()
                + " - " + adresse.getAdresse() + ", " + adresse.getVille());
        texte.add("");
        for (LignePanier ligne : lignes) {
            texte.add(ligne.getQuantite() + " x "
                    + ligne.getOffre().getProduit().getNom()
                    + " - " + PRIX.format(ligne.getOffre().getPrix())
                    + " = " + PRIX.format(ligne.getOffre().getPrix()
                            .multiply(BigDecimal.valueOf(
                                    ligne.getQuantite()))));
        }
        texte.add("");
        texte.add("TOTAL PAYE : " + PRIX.format(total));
        texte.add("Paiement : mode test");
        texte.add("Merci pour votre achat.");
        return texte;
    }

    public List<String> creerReleve(String vendeur,
            List<ReleveVendeur> lignes) {
        Objects.requireNonNull(vendeur);
        Objects.requireNonNull(lignes);
        List<String> texte = new ArrayList<>();
        texte.add("TERANGA MARKET - RELEVE VENDEUR");
        texte.add("Vendeur : " + vendeur);
        texte.add("Date : " + DATE.format(LocalDateTime.now()));
        texte.add("");
        BigDecimal ventes = BigDecimal.ZERO;
        BigDecimal commissions = BigDecimal.ZERO;
        BigDecimal nets = BigDecimal.ZERO;
        for (ReleveVendeur ligne : lignes) {
            texte.add("Commande n° " + ligne.getCommandeId()
                    + " - " + DATE.format(ligne.getDate()));
            texte.add("Ventes " + PRIX.format(ligne.getVentes())
                    + " | Commission " + PRIX.format(ligne.getCommission())
                    + " | Net " + PRIX.format(ligne.getNet()));
            ventes = ventes.add(ligne.getVentes());
            commissions = commissions.add(ligne.getCommission());
            nets = nets.add(ligne.getNet());
        }
        texte.add("");
        texte.add("TOTAL VENTES : " + PRIX.format(ventes));
        texte.add("TOTAL COMMISSION : " + PRIX.format(commissions));
        texte.add("TOTAL NET : " + PRIX.format(nets));
        return texte;
    }

    public boolean imprimer(List<String> lignes, String titre)
            throws PrinterException {
        Objects.requireNonNull(lignes);
        Objects.requireNonNull(titre);
        PrinterJob travail = PrinterJob.getPrinterJob();
        travail.setJobName(titre);
        travail.setPrintable(new Imprimable(lignes));
        if (!travail.printDialog()) {
            return false;
        }
        travail.print();
        return true;
    }

    private static final class Imprimable implements Printable {
        private static final int LIGNES_PAR_PAGE = 42;
        private final List<String> lignes;

        private Imprimable(List<String> lignes) {
            this.lignes = lignes;
        }

        @Override
        public int print(Graphics graphics, PageFormat format, int pageIndex) {
            int debut = pageIndex * LIGNES_PAR_PAGE;
            if (debut >= lignes.size()) {
                return NO_SUCH_PAGE;
            }
            Graphics2D dessin = (Graphics2D) graphics;
            dessin.translate(format.getImageableX(), format.getImageableY());
            int y = 24;
            int fin = Math.min(debut + LIGNES_PAR_PAGE, lignes.size());
            for (int i = debut; i < fin; i++) {
                dessin.drawString(lignes.get(i), 24, y);
                y += 16;
            }
            return PAGE_EXISTS;
        }
    }
}
