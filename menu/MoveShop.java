package menu;

// imports
import external_memory.Storage;
import moves.*;
import pokemon.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MoveShop {

    /**
     * This class creates a shop where the user can purchase new moves for their pokemons.
     * It displays all of the available moves, their properties, prices and the user's balance.
     * The user can select a move, choose a pokemon and complete the purchase.
     * It also includes some validations to make sure the purchase can happen, otherwise it is cancelled.
     */

    // dimensions for the dialog
    private static final int WINDOW_WIDTH = 600;
    private static final int WINDOW_HEIGHT = 450;

    private JDialog dialog;
    private JLabel balanceLabel;
    private JTable table;

    // CONSTRUCTOR: creates the shop window and displays all the moves and buttons
    public MoveShop(StartScreen screen) {
        dialog = new JDialog(screen.getFrame(), "Move shop", true);
        dialog.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        dialog.setLocationRelativeTo(screen.getFrame());

        // table with the moves that are for sale
        String[] moveFields = {"Name", "Type", "Power", "PP", "Cost (pokecoins)"};
        DefaultTableModel model = new DefaultTableModel(moveFields, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // this is to make sure the user can't edit the table
            }
        };

        // this adds all of the available moves to the table
        Object[][] rows = Storage.getShopRows();
        for (int i = 0; i < rows.length; i++) {
            model.addRow(rows[i]);
        }

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        balanceLabel = new JLabel("", JLabel.CENTER);
        // updates the balance
        refreshBalance();

        // buttons in the shop
        JButton buy = new JButton("Buy selected move");
        buy.addActionListener(e -> buyMove());

        JButton goBack = new JButton("Back");
        goBack.addActionListener(e -> dialog.dispose());

        JPanel southPanel = new JPanel();
        southPanel.add(buy);
        southPanel.add(goBack);

        dialog.add(balanceLabel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(southPanel, BorderLayout.SOUTH);
    }

    public void show() {
        dialog.setVisible(true);
    }

    // updates the balance with the available amount of pokecoins
    private void refreshBalance() {
        balanceLabel.setText("Balance: " + Storage.getBalance() + " pokecoins");
    }

    // this checks the move the user selected, gets the user's balance
    // and checks if the purchase is valid
    private void buyMove() {
        // get the row of the move (if the user didn't select one this is -1)
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(dialog, "Select a move.");
            return;
        }

        // checking if the user can afford to buy that move or not
        int price = Storage.getShopPrice(row);
        if (Storage.getBalance() < price) {
            JOptionPane.showMessageDialog(dialog, "Not enough pokecoins!");
            return;
        }

        // asks the user to confirm that they want to buy that move before picking a pokemon
        String moveName = (String) table.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(dialog,
                "Buy " + moveName + " for " + price + " pokecoins?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            choosePokemon(row);
        }
    }

    // this fetches the pokemons gallery again
    // so the user can choose the pokemon for the purchased move
    private void choosePokemon(int row) {
        JDialog picker = new JDialog(dialog, "Pick a pokemon", true);
        picker.setSize(WINDOW_WIDTH + 200, WINDOW_HEIGHT + 150);
        picker.setLocationRelativeTo(dialog);

        // this displays all of the stored pokemons and completes the purchase when
        // one is selected
        DisplayPokemons grid = new DisplayPokemons(
                Storage.loadAllPokemons(),
                p -> {picker.dispose(); completePurchase(row, p);});

        // to go back to the main menu WITHOUT completing the purchase
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> picker.dispose());

        JPanel southPanel = new JPanel();
        southPanel.add(cancel);

        picker.add(new JScrollPane(grid), BorderLayout.CENTER);
        picker.add(southPanel, BorderLayout.SOUTH);
        picker.setVisible(true);
    }

    // this completes the purchase
    // says if the pokemon learned the move or not
    private void completePurchase(int row, Pokemon p) {
        // attempting the purchase
        String error = Storage.buyMove(row, p);
        // updating the balance
        refreshBalance();
        // displaying the error if it failed or confirming the purchase
        if (error != null) {
            JOptionPane.showMessageDialog(dialog, error);
        } else {
            JOptionPane.showMessageDialog(dialog, p.getName() + " has learned the move.");
        }
    }
}
