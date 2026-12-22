package menu;

import pokemon.Pokemon;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

public class DisplayPokemons extends JPanel {

    /**
     * This class shows a grid with all the created pokemons, one square per pokemon
     * It's used in the pokemon gallery, in the move shop, and in the user-picked single battle.
     * The window around it is created by the screen that uses it, and each screen decides
     * what happens when a square is clicked.
     */

    private static final int COLUMNS = 5;
    private static final int SPRITE_SIZE = 80;
    private static final String SPRITES_DIR = "external_memory/sprites/";

    public DisplayPokemons(Pokemon[] pokemons, Consumer<Pokemon> onSelect) {
        setLayout(new BorderLayout());

        JPanel grid = new JPanel(new GridLayout(0, COLUMNS, 8, 8));
        grid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for(int i = 0; i < pokemons.length; i++) {
            grid.add(createSquare(pokemons[i], onSelect));
        }

        if(pokemons.length == 0) {
            grid.add(new JLabel("You don't have any pokemons yet."));
        }

        //NORTH so the squares keep their size when there are only a few pokemons
        add(grid, BorderLayout.NORTH);
    }

    //creates the square of one pokemon: sprite with name and level below
    private JButton createSquare(Pokemon pokemon, Consumer<Pokemon> onSelect) {
        JButton square = new JButton("<html><center>" + pokemon.getName()
                + "<br>Lv. " + pokemon.getLevel() + "</center></html>");

        square.setIcon(loadSprite(pokemon.getName()));
        square.setHorizontalTextPosition(SwingConstants.CENTER);
        square.setVerticalTextPosition(SwingConstants.BOTTOM);
        square.setPreferredSize(new Dimension(120, 130));
        square.setToolTipText(pokemon.getName() + " (" + pokemon.getType() + ")");

        square.addActionListener(e -> onSelect.accept(pokemon));

        return square;
    }

    // loads the sprite of a pokemon and scales it to fit inside the square
    // returns null if the file doesn't exist
    private ImageIcon loadSprite(String name) {
        File file = new File(SPRITES_DIR + name + ".gif");
        if (!file.exists()) {
            file = new File(SPRITES_DIR + name.toLowerCase() + ".gif");
        }
        if (!file.exists()) {
            return null;
        }

        ImageIcon icon = new ImageIcon(file.getPath());
        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }

        // keeps the proportions of the sprite
        double scale = Math.min((double) SPRITE_SIZE / width, (double) SPRITE_SIZE / height);
        Image scaled = icon.getImage().getScaledInstance(
                (int) (width * scale), (int) (height * scale), Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}