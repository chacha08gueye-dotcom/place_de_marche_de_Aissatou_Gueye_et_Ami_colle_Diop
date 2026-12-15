package sn.isep;

import javax.swing.SwingUtilities;
import sn.isep.ui.MarketplaceFrame;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MarketplaceFrame().setVisible(true));
    }
}
