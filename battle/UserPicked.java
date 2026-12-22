package battle;

import external_memory.Storage;
import menu.DisplayPokemons;
import menu.StartScreen;

import javax.swing.*;
import java.awt.*;

public class UserPicked extends SingleBattle{
    public UserPicked(){
        super();
    }

    public void pickPokemon(){
        // display pokemon interface
        // first click
        // set user pokemon
        // second click
        // set enemy pokemon
        super.startBattle();
    }

    private void chooseBattlePokemon(StartScreen screen) {
        JDialog picker = new JDialog(screen.getFrame(), "Choose your pokemon", true);
        picker.setSize(720, 640);
        picker.setLocationRelativeTo(screen.getFrame());

        DisplayPokemons grid = new DisplayPokemons(Storage.loadAllPokemons(),
                p -> { picker.dispose(); startBattle(p); });

        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> picker.dispose());
        JPanel southPanel = new JPanel();
        southPanel.add(cancel);

        picker.add(new JScrollPane(grid), BorderLayout.CENTER);
        picker.add(southPanel, BorderLayout.SOUTH);
        picker.setVisible(true);
    }
}
