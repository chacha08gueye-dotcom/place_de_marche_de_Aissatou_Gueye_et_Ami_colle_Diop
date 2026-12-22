package sn.isep.modele;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class ReleveVendeur {
    private final int commandeId;
    private final LocalDateTime date;
    private final BigDecimal ventes;
    private final BigDecimal commission;
    private final BigDecimal net;

    public ReleveVendeur(int commandeId, LocalDateTime date,
            BigDecimal ventes, BigDecimal commission, BigDecimal net) {
        if (commandeId <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant de commande doit être positif.");
        }
        this.commandeId = commandeId;
        this.date = Objects.requireNonNull(date);
        this.ventes = Objects.requireNonNull(ventes);
        this.commission = Objects.requireNonNull(commission);
        this.net = Objects.requireNonNull(net);
    }

    public int getCommandeId() {
        return commandeId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public BigDecimal getVentes() {
        return ventes;
    }

    public BigDecimal getCommission() {
        return commission;
    }

    public BigDecimal getNet() {
        return net;
    }
}
