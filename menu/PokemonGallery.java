package menu;

// imports
import external_memory.Storage;
import pokemon.*;
import moves.*;

import javax.swing.*;
import java.awt.*;

public class PokemonGallery {

    /**
     * This class displays a gallery that has all of the pokemons stored in Storage.
     * If the user selects a specific pokemon, they can visualize its specs.
     */

    // dimensions for the dialog
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;

    private JDialog dialog;

    // CONSTRUCTOR: creates the gallery window
    // and loads all of the pokemons that are stored
    public PokemonGallery(StartScreen screen) {
        dialog = new JDialog(screen.getFrame(), "Pokemon Gallery", true);
        dialog.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        dialog.setLocationRelativeTo(screen.getFrame());

        // this uses the grid from DisplayPokemons
        // clicking on a specific pokemon opens up their details
        DisplayPokemons grid = new DisplayPokemons(
                Storage.loadAllPokemons(),
                p -> showDetails(p));

        // closes the gallery and returns to the main menu
        JButton goBack = new JButton("Back");
        goBack.addActionListener(e -> dialog.dispose());

        JPanel southPanel = new JPanel();
        southPanel.add(goBack);

        dialog.add(new JScrollPane(grid), BorderLayout.CENTER);
        dialog.add(southPanel, BorderLayout.SOUTH);
    }

    public void show() {
        dialog.setVisible(true);
    }

    // this opens a new window displaying the info of the selected pokemon
    private void showDetails(Pokemon p) {
        JDialog details = new JDialog(dialog, p.getName(), true);

        // scale sprites if they're too big with the method from display pokemons
        ImageIcon icon = DisplayPokemons.loadScaledSprite(Storage.getSpritePath(p.getName()), DisplayPokemons.getSpriteSize());
        JLabel sprite = new JLabel(icon);
        sprite.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        String info = "<html><h2>" + p.getName() + "</h2>"
                + "Type: " + p.getType() + "<br>"
                + "Level: " + p.getLevel() + "<br>"
                + "XP: " + p.getXP() + "<br><br>"
                + "<b>Stats</b><br>"
                + "HP: " + p.getMaxHP() + "<br>"
                + "ATK: " + p.getAtk() + "<br>"
                + "DEF: " + p.getDef() + "<br>"
                + "SPD: " + p.getSpd() + "<br><br>"
                + "<b>Moves</b><br>";

        // this adds the pokemon's moves and their max PP to the info
        for (int i = 0; i < p.getMovesIdx().length; i++) {
            info = info + p.getMoveObject(i).getName()
                    + " (PP " + p.getMoveObject(i).getMaxPP() + ")<br>";
        }
        info = info + "</html>";
        JLabel infoLabel = new JLabel(info);

        // this closes the details window and goes back to the gallery with all the pokemons
        JButton goBack = new JButton("Back");
        goBack.addActionListener(e -> details.dispose());

        JPanel southPanel = new JPanel();
        southPanel.add(goBack);

        details.add(sprite, BorderLayout.WEST);
        details.add(infoLabel, BorderLayout.CENTER);
        details.add(southPanel, BorderLayout.SOUTH);

        details.pack();
        details.setLocationRelativeTo(dialog);
        details.setVisible(true);
    }
}
