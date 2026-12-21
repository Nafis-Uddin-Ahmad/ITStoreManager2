package main;

import javax.swing.SwingUtilities;
import ui.StoreGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StoreGUI().setVisible(true));
    }
}