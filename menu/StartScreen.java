package menu;

// imports - swing
import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

// imports - awt
import java.awt.GridLayout;
import java.awt.BorderLayout;

public class StartScreen {

    private static final int WINDOW_WIDTH = 960;
    private static final int WINDOW_HEIGHT = 540;

    private JFrame frame;

    private JLabel balanceLabel;

    private JButton createPokemonButton;
    private JButton galleryButton;
    // create the rest: custombattle, randombattle, shop, credits,
    private Storage storage;

    public StartScreen(Storage storage) {
        this.storage = storage;

        frame = new JFrame("Pokemon Menu");
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        showScreen();
    }

    public void show() {
        refreshBalance();
        frame.setVisible(true);
    }

    public void showScreen() {
        frame.setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        JLabel title = new JLabel("POKEMON BATTLE", JLabel.CENTER);
        balanceLabel = new JLabel("Balance: " + getBalance(), JLabel.CENTER);

        // add title
        // add balanceLabel
        // topPanel.add()

        frame.add(topPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        createPokemonButton = new JButton("Create a new Pokemon");
        // etc

        menuPanel.add(createPokemonButton);
        // etc

        frame.add(menuPanel, BorderLayout.CENTER);

        // button listeners
    }

    public int getBalance() {return storage.getBalance();}
    private void refreshBalance() {
        balanceLabel.setText("Balance: " + getBalance());
    }

    public void createNewPokemon() {
        // warning saying if it's full won't allow

        CreateNewPokemon screen = new CreateNewPokemon(this, storage);
        frame.setVisible(false);
        screen.show();
    }

    // credits method, etc
}
