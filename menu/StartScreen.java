package menu;

// imports
import external_memory.Storage;

import javax.swing.*;
import java.awt.*;

public class StartScreen {

    /**
     * This class represents the main menu of our Pokemon Battle game.
     * The user can access the pokemon creation form, gallery,
     * custom and random battles, move shop and credits.
     * It also displays the user's current Pokecoin balance.
     */

    // dimensions of the frame
    private static final int WINDOW_WIDTH = 960;
    private static final int WINDOW_HEIGHT = 540;

    private JFrame frame;
    private JLabel balanceLabel;

    // CONSTRUCTOR: initializes the main menu and builds it
    public StartScreen() {

        frame = new JFrame("Pokemon Menu");
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        buildScreen();
    }

    public void show() {
        refreshBalance();
        frame.setVisible(true);
    }

    // this getter is needed by the other dialog windows
    // (CreateNewPokemon, PokemonGallery, MoveShop)
    public JFrame getFrame() {
        return frame;
    }

    // this creates the layout, menu buttons, title and balance labels
    private void buildScreen() {
        frame.setLayout(new BorderLayout());

        // top panel will have the title and the balance
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        JLabel title = new JLabel("POKEMON BATTLE", JLabel.CENTER);
        balanceLabel = new JLabel("", JLabel.CENTER);

        topPanel.add(title);
        topPanel.add(balanceLabel);

        frame.add(topPanel, BorderLayout.NORTH);

        // center panel will have the buttons for the menu
        JPanel menuPanel = new JPanel(new GridLayout(6, 1, 10, 10));

        JButton createPokemonButton = new JButton("Create a new Pokemon");
        JButton galleryButton = new JButton("Pokemon Gallery");
        JButton customBattleButton = new JButton("Start a new Custom Battle");
        JButton randomBattleButton = new JButton("Start a new Random Battle");
        JButton moveShopButton = new JButton("Move Shop");
        JButton creditsButton = new JButton("Credits");

        menuPanel.add(createPokemonButton);
        menuPanel.add(galleryButton);
        menuPanel.add(customBattleButton);
        menuPanel.add(randomBattleButton);
        menuPanel.add(moveShopButton);
        menuPanel.add(creditsButton);
        frame.add(menuPanel, BorderLayout.CENTER);

        // this associates each button to the corresponding menu action
        createPokemonButton.addActionListener(e -> createNewPokemon());
        galleryButton.addActionListener(e -> pokemonGallery());
        //customBattleButton.addActionListener(e -> customBattle());
        //randomBattleButton.addActionListener(e -> randomBattle());
        moveShopButton.addActionListener(e -> moveShop());
        creditsButton.addActionListener(e -> showCredits());
    }

    private void refreshBalance() {
        balanceLabel.setText("Balance: " + Storage.getBalance() + " pokecoins.");
    }

    public void createNewPokemon() {
        // before letting the user create a new pokemon, we need to make sure
        // the max number of pokemons hasn't been reached yet
        if (Storage.getNumPokemons() >= Storage.getMaxPokemons()) {
            JOptionPane.showMessageDialog(frame,
                    "Your collection is full! (max " + Storage.getMaxPokemons() + ")");
            return;
        }

        CreateNewPokemon createDialog = new CreateNewPokemon(this);
        createDialog.show();
    }

    // this opens the gallery that displays all pokemons stored
    private void pokemonGallery() {
        PokemonGallery gallery = new PokemonGallery(this);
        gallery.show();
    }

    // this opens the shop and refreshes the user's balanced when they return
    // (in case they made a purchase)
    private void moveShop() {
        MoveShop shop = new MoveShop(this);
        shop.show();
        refreshBalance();
    }

    /* public void customBattle() {
        UserPicked battle = new UserPicked(this);
        frame.setVisible(false);
        battle.startBattle();
    } */

    /* public void randomBattle() {
        RandomBattle battle = new RandomBattle(this);
        frame.setVisible(false);
        battle.startBattle();
    } */

    // this just displays the credits
    public void showCredits() {
        String credits = "Pokémon Battle Game\n\n" +
                "Developed by:\n" +
                "Ana Marta Silva 20241822\n" +
                "Beatriz Alves 20241747\n" +
                "Inês Claro 20241760\n\n" +
                "Sprites:\n" +
                "archives.bulbagarden.net\n" +
                "PokeStats.gg\n\n" +
                "Other images:\n" +
                "ibisPaint X\n" +
                "Claude\n\n" +
                "2026/2027";
        JOptionPane.showMessageDialog(frame, credits, "Credits",
                JOptionPane.INFORMATION_MESSAGE);
    }

}
