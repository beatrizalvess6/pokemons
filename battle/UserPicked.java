package battle;

import external_memory.Storage;
import menu.DisplayPokemons;
import menu.StartScreen;
import pokemon.Pokemon;

import javax.swing.*;
import java.awt.*;

public class UserPicked extends SingleBattle{

    public UserPicked() {
        super();
    }

    public void pickPokemon(StartScreen screen) {
        Pokemon[] all = Storage.loadAllPokemons();
        if (all.length < 2) { // this is checked in the start screen but just in case
            // not enough pokemons to pick two distinct ones
            return;
        }
        // first click: user's pokemon
        openPicker(screen, "Choose your pokemon", p -> {
            super.setUserPok(p);
            // second click: enemy's pokemon
            openPicker(screen, "Choose the enemy pokemon", e -> {
                super.setEnemyPok(e);
                super.startBattle();
            });
        });
    }

    // generic picker helper
    private void openPicker(StartScreen screen, String title,
                            java.util.function.Consumer<Pokemon> onSelect) {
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
