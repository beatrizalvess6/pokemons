package menu;

// imports
import external_memory.Storage;
import pokemon.*;
import battle.*;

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

    // initializes the main menu and builds it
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
        JPanel menuPanel = new JPanel(new GridLayout(7, 1, 10, 10));

        JButton createPokemonButton = new JButton("Create a new Pokemon");
        JButton deletePokemonButton = new JButton("Delete a Pokemon");
        JButton galleryButton = new JButton("Pokemon Gallery");
        JButton customBattleButton = new JButton("Start a new Custom Battle");
        JButton randomBattleButton = new JButton("Start a new Random Battle");
        JButton moveShopButton = new JButton("Move Shop");
        JButton creditsButton = new JButton("Credits");


        menuPanel.add(createPokemonButton);
        menuPanel.add(deletePokemonButton);
        menuPanel.add(galleryButton);
        menuPanel.add(customBattleButton);
        menuPanel.add(randomBattleButton);
        menuPanel.add(moveShopButton);
        menuPanel.add(creditsButton);
        frame.add(menuPanel, BorderLayout.CENTER);

        // this associates each button to the corresponding menu action
        createPokemonButton.addActionListener(e -> createNewPokemon());
        deletePokemonButton.addActionListener(e -> deletePokemon());
        galleryButton.addActionListener(e -> pokemonGallery());
        customBattleButton.addActionListener(e -> customBattle());
        randomBattleButton.addActionListener(e -> randomBattle());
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

    // this deletes a pokemon from storage -- if there is only 5 the user can't delete them
    private void deletePokemon() {
        // we decided to keep at least 5 pokemons to have diff options for battles
        if (Storage.getNumPokemons() <= 5) {
            JOptionPane.showMessageDialog(frame, "You need to keep at least 5 pokemons.");
            return;
        }

        JDialog picker = new JDialog(frame, "Delete a pokemon", true);
        picker.setSize(800, 600);
        picker.setLocationRelativeTo(frame);

        DisplayPokemons grid = new DisplayPokemons(Storage.loadAllPokemons(), p -> {
            int answer = JOptionPane.showConfirmDialog(picker,
                    "Delete " + p.getName() + "? This can't be undone.",
                    "Confirm", JOptionPane.YES_NO_OPTION); // confirmation before deleting
            if (answer == JOptionPane.YES_OPTION) {
                if (Storage.deletePokemon(p.getName())) {
                    JOptionPane.showMessageDialog(picker, p.getName() + " was deleted.");
                    picker.dispose();
                } else {
                    JOptionPane.showMessageDialog(picker, "Couldn't delete the pokemon.");
                }
            }
        });

        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> picker.dispose());

        JPanel southPanel = new JPanel();
        southPanel.add(cancel);

        picker.add(new JScrollPane(grid), BorderLayout.CENTER);
        picker.add(southPanel, BorderLayout.SOUTH);
        picker.setVisible(true);
    }

    // this opens the gallery that displays all stored pokemons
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

    public void customBattle() {
        // calls a user picked battle
        UserPicked battle = new UserPicked();
        battle.startBattle(this);
    }

    public void randomBattle() {
        // calls a random battle
        Random battle = new Random();
        battle.startBattle(this);
    }

    // this just displays the credits
    public void showCredits() {
        String credits = "Pokémon Battle Game\n\n" +
                "Developed by:\n" +
                "Ana Marta Silva 20241822\n" +
                "Beatriz Alves 20241747\n" +
                "Inês Claro 20241760\n\n" +
                "Sprites:\n" +
                "PokeStats.gg\n\n" +
                "Other images:\n" +
                "Google Images\n" +
                "ibisPaint X\n" +
                "Claude\n\n" +
                "2026/2027";
        JOptionPane.showMessageDialog(frame, credits, "Credits",
                JOptionPane.INFORMATION_MESSAGE);
    }

}
