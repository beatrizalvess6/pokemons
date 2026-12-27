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

        // north so the squares keep their size when there are only a few pokemons
        add(grid, BorderLayout.NORTH);
    }

    private JButton createSquare(Pokemon pokemon, Consumer<Pokemon> onSelect) {
        //creates the square of one pokemon: sprite with name and level below
        JButton square = new JButton("<html><center>" + pokemon.getName()
                + "<br>Lv. " + pokemon.getLevel() + "</center></html>");

        square.setIcon(loadSprite(pokemon.getName()));
        square.setHorizontalTextPosition(SwingConstants.CENTER);
        square.setVerticalTextPosition(SwingConstants.BOTTOM);
        square.setPreferredSize(new Dimension(120, 130));
        square.setToolTipText(pokemon.getName() + " (" + pokemon.getTypeName() + ")");

        square.addActionListener(e -> onSelect.accept(pokemon));

        return square;
    }

    private ImageIcon loadSprite(String name) {
        // gets the sprite from the external memory and creates an image, used for the squares in the pokemon grid
        ImageIcon icon = loadScaledSprite(SPRITES_DIR + name + ".gif", SPRITE_SIZE);
        if (icon == null) {
            icon = loadScaledSprite(SPRITES_DIR + name.toLowerCase() + ".gif", SPRITE_SIZE);
        }
        return icon;
    }

    public static ImageIcon loadScaledSprite(String path, int target) {
        /**
         * loads a sprite from a file path
         * if it's bigger than the threshold it gets scaled
         * otherwise it's returned as it is and gifs keep their animations
         * returns null if the file doesn't exist.
         * used inside loadSprite.
         */
        int threshold = 100;
        File file = new File(path);
        if (!file.exists()) { //if file doesnt exist
            return null;
        }

        ImageIcon icon = new ImageIcon(path);
        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }

        if (width > threshold || height > threshold) {
            double scale = Math.min((double) target / width, (double) target / height);
            Image scaled = icon.getImage().getScaledInstance(
                    (int) (width * scale), (int) (height * scale), Image.SCALE_DEFAULT);
            return new ImageIcon(scaled);
        }
        return icon;
    }

    public static int getSpriteSize(){ return SPRITE_SIZE;}
}