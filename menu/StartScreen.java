package menu;

// imports
import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;

public class StartScreen {

    /*
    This class represents the main menu of our game.
    This is the first screen to appear and the screen that appears to users after they come down from a battle.
     */

    private static final int WINDOW_WIDTH = 960;
    private static final int WINDOW_HEIGHT = 540;

    private JFrame frame;
    private JLabel balanceLabel;

    private JButton createPokemonButton;
    private JButton galleryButton;
    private JButton customBattleButton;
    private JButton randomBattleButton;
    private JButton moveShopButton;
    private JButton creditsButton;

    private Storage storage;

    public StartScreen(Storage storage) {
        this.storage = storage;

        frame = new JFrame("Pokemon Menu");
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        showScreen();
    }

    public void show() {
        refreshBalance();
        frame.setVisible(true);
    }

    private void showScreen() {
        frame.setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        JLabel title = new JLabel("POKEMON BATTLE", JLabel.CENTER);
        balanceLabel = new JLabel("Balance: " + getBalance() + " pokecoins.", JLabel.CENTER);

        topPanel.add(title);
        topPanel.add(balanceLabel);

        frame.add(topPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        createPokemonButton = new JButton("Create a new Pokemon");
        galleryButton = new JButton("Pokemon Gallery");
        customBattleButton = new JButton("Start a new Custom Battle");
        randomBattleButton = new JButton("Start a new Random Battle");
        moveShopButton = new JButton("Move Shop");
        creditsButton = new JButton("Credits");

        menuPanel.add(createPokemonButton);
        menuPanel.add(galleryButton);
        menuPanel.add(customBattleButton);
        menuPanel.add(randomBattleButton);
        menuPanel.add(moveShopButton);
        menuPanel.add(creditsButton);

        frame.add(menuPanel, BorderLayout.CENTER);

        createPokemonButton.addActionListener(e -> createNewPokemon());
        galleryButton.addActionListener(e -> pokemonGallery());
        customBattleButton.addActionListener(e -> customBattle());
        randomBattleButton.addActionListener(e -> randomBattle());
        moveShopButton.addActionListener(e -> moveShop());
        creditsButton.addActionListener(e -> showCredits());
    }

    private int getBalance() {return storage.getBalance();}
    private void refreshBalance() {
        balanceLabel.setText("Balance: " + getBalance() + " pokecoins.");
    }

    public void createNewPokemon() {

        if (storage.getPokemons().size() >= storage.getMaxPokemons()) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Your Pokemon collection is full!");
            return;
        }

        CreateNewPokemon screen = new CreateNewPokemon(this, storage);
        frame.setVisible(false);
        screen.show();
    }

    public void pokemonGallery() {
        PokemonGallery gallery = new PokemonGallery(this, storage);
        frame.setVisible(false);
        gallery.show();
    }

    public void customBattle() {
        UserPicked battle = new UserPicked(this, storage);
        frame.setVisible(false);
        battle.startBattle();
    }

    public void randomBattle() {
        RandomBattle battle = new RandomBattle(this, storage);
        frame.setVisible(false);
        battle.startBattle();
    }

    public void moveShop() {
        MoveShop shop = new MoveShop(this, storage);
        frame.setVisible(false);
        shop.show();
    }

    public void showCredits() {
        String credits = "Pokémon Battle Game\n\n" +
                "Developed by:\n" + "Ana Marta Silva 20241822\n" +
                "Beatriz Alves 20241747\n" +
                "Inês Claro 20241760\n\n" + "2026/2027";
        JOptionPane.showMessageDialog(
                frame,
                credits,
                "Credits",
                JOptionPane.INFORMATION_MESSAGE);
    }

}
