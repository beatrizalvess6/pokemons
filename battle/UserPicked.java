package battle;

import external_memory.Storage;
import menu.DisplayPokemons;
import menu.StartScreen;
import pokemon.Pokemon;

import javax.swing.*;
import java.awt.*;

public class UserPicked extends SingleBattle{
    // extends singlebattle, pokemons that will fight are picked by the user
    public UserPicked() {
        super();
    }

    public void pickPokemon(StartScreen screen) {
        // first click: user's pokemon
        openPicker(screen, "Choose your pokemon", p -> {
            super.setUserPok(p);
            // second click: enemy's pokemon
            pickEnemy(screen, p); // cant be the same as the user's
        });
    }

    private void pickEnemy(StartScreen screen, Pokemon userPok) {
        openPicker(screen, "Choose the enemy pokemon", e -> {
            if (e.getName().equals(userPok.getName())) { // cant make a pokemon fight itself
                JOptionPane.showMessageDialog(
                        null,
                        "You already chose " + e.getName() + ". Pick a different pokemon for the enemy.",
                        "Same pokemon",
                        JOptionPane.WARNING_MESSAGE);
                pickEnemy(screen, userPok); // open the picker again
            } else {
                super.setEnemyPok(e);
            }
        });
    }

    // generic picker helper
    private void openPicker(StartScreen screen, String title,
                            java.util.function.Consumer<Pokemon> onSelect) {
        // use display pokemons to show the options for the user to pick
        JDialog picker = new JDialog(screen.getFrame(), title, true);
        picker.setSize(720, 640);
        picker.setLocationRelativeTo(screen.getFrame());

        DisplayPokemons grid = new DisplayPokemons(
                Storage.loadAllPokemons(),
                p -> { picker.dispose(); onSelect.accept(p); }
        );

        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> picker.dispose());

        JPanel southPanel = new JPanel();
        southPanel.add(cancel);

        picker.add(new JScrollPane(grid), BorderLayout.CENTER);
        picker.add(southPanel, BorderLayout.SOUTH);
        picker.setVisible(true);
    }
}
