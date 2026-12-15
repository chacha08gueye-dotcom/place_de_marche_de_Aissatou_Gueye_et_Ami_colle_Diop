package sn.isep;

import javax.swing.SwingUtilities;
import sn.isep.service.CompteService;
import sn.isep.ui.ConnexionFrame;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new ConnexionFrame(new CompteService()).setVisible(true));
    }
}
