package menu;

import javax.swing.*;
import java.awt.*;

import pokemon.*;
import moves.*;

public class PokemonGallery {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;

    private JDialog dialog;

    public PokemonGallery(StartScreen screen) {
        dialog = new JDialog(screen.getFrame(), "Pokemon Gallery", true);
        dialog.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        dialog.setLocationRelativeTo(screen.getFrame());

        DisplayPokemons grid = new DisplayPokemons(
                storage.loadAllPokemons(),
                p -> showDetails(p));

        JButton goBack = new JButton("Back");
        goBack.addActionListener(e -> dialog.dispose());

        JPanel southPanel = new JPanel();
        southPanel.add(goBack);

        dialog.add(grid, BorderLayout.CENTER);
        dialog.add(southPanel, BorderLayout.SOUTH);
    }

    public void show() {
        dialog.setVisible(true);
    }

    private void showDetails(Pokemon p) {
        JDialog details = new JDialog(dialog, p.getName(), true);
        JLabel sprite = new JLabel(new ImageIcon(p.getSpritePath()));
        sprite.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        String infoPokemon = "<html><h2>" + p.getName() + "</h2>"
                + "Type: " + p.getType().getName() + "<br>"
                + "Level: " + p.getLevel() + "<br>"
                + "XP: " + p.getXp() + "<br><br>"
                + "<b>Stats</b><br>"
                + "HP: " + p.getMaxHP() + "<br>"
                + "ATK: " + p.getAtk() + "<br>"
                + "DEF: " + p.getDef() + "<br>"
                + "SPD: " + p.getSpd() + "<br><br>"
                + "<b>Moves</b><br>";

        Move[] moves = p.getMoves();
        for (int i = 0; i < moves.length; i++) {
            infoPokemon += moves[i].getName() + " (PP " + moves[i].getMaxPP() + ")<br>";
        }
        infoPokemon += "</html>";

        JButton goBack = new JButton("Back");
        goBack.addActionListener(e -> details.dispose());

        JPanel southPanel = new JPanel();
        southPanel.add(goBack);

        details.add(sprite, BorderLayout.WEST);
        details.add(new JLabel(infoPokemon), BorderLayout.CENTER);
        details.add(southPanel, BorderLayout.SOUTH);

        details.pack();
        details.setLocationRelativeTo(dialog);
        details.setVisible(true);
    }
}
