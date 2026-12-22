package sn.isep.modele;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class SuiviCommande {
    private final int id;
    private final BigDecimal total;
    private final String statutCommande;
    private final String statutPaiement;
    private final String statutExpedition;
    private final String numeroSuivi;
    private final LocalDateTime dateCreation;

    public SuiviCommande(int id, BigDecimal total, String statutCommande,
            String statutPaiement, String statutExpedition,
            String numeroSuivi, LocalDateTime dateCreation) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant de commande doit être positif.");
        }
        this.id = id;
        this.total = Objects.requireNonNull(total);
        this.statutCommande = Objects.requireNonNull(statutCommande);
        this.statutPaiement = Objects.requireNonNull(statutPaiement);
        this.statutExpedition = Objects.requireNonNull(statutExpedition);
        this.numeroSuivi = numeroSuivi;
        this.dateCreation = Objects.requireNonNull(dateCreation);
    }

    public int getId() {
        return id;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getStatutCommande() {
        return statutCommande;
    }

    public String getStatutPaiement() {
        return statutPaiement;
    }

    public String getStatutExpedition() {
        return statutExpedition;
    }

    public String getNumeroSuivi() {
        return numeroSuivi;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
