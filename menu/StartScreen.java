package menu;

import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.GridLayout;
import java.awt.BorderLayout;

public class StartScreen {

    private static final int WINDOW_WIDTH = 960;
    private static final int WINDOW_HEIGHT = 540;

    private JFrame frame;

    private JLabel balanceLabel;

    private JButton newPokemonButton;
    private JButton galleryButton;
    private JButton storageButton;
    // create the rest: custombattle, randombattle, shop, credits,
    // private Storage storage;

    //public StartScreen(Storage storage) {
    public StartScreen() {
        // this.storage = storage;

        frame = new JFrame("Pokemon Menu");
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //showScreen();
    }

    public void show() {
        // refreshBalance();
        frame.setVisible(true);
    }

    public void showScreen() {
        frame.setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
    }

    // public int getBalance() {return }

}
