package menu;

// imports
import external_memory.Storage;
import moves.Move;
import pokemon.Pokemon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MoveShop {
    private static final int WINDOW_WIDTH = 600;
    private static final int WINDOW_HEIGHT = 450;
    public static final int MAX_MOVES = 6;

    private JDialog dialog;
    private JLabel balanceLabel;
    private JTable table;
    private Move[] shopMoves;

    private Storage storage;

    public MoveShop(StartScreen screen) {
        shopMoves = storage.movesShop(); // ??? - ver no Storage
        dialog = new JDialog(screen.getFrame(), "Move shop", true);
        dialog.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        dialog.setLocationRelativeTo(screen.getFrame());

        String[] moveFields = {"Name", "Type", "Power", "PP", "Cost"};
        DefaultTableModel model = new DefaultTableModel(moveFields, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        for (Object[] row : Storage.getShopRows()) {
            model.addRow(row);
        }

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        balanceLabel = new JLabel();
        refreshBalance();

        JPanel southPanel = new JPanel();

        JButton buy = new JButton("Buy selected move");
        buy.addActionListener(e -> buyMove());

        JButton goBack = new JButton("Back");
        goBack.addActionListener(e -> dialog.dispose());

        southPanel.add(buy);
        southPanel.add(goBack);

        dialog.add(balanceLabel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(southPanel, BorderLayout.SOUTH);
    }

    public void show() {
        dialog.setVisible(true);
    }

    private void refreshBalance() {

        balanceLabel.setText("Balance: " + Storage.getBalance() + "pokecoins");
    }

    private void buyMove() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(dialog, "Select a move.");
            return;
        }

        if (Storage.getBalance() < Storage.getShopPrice(row)) {
            JOptionPane.showMessageDialog(dialog, "Not enough pokecoins!");
            return;
        }

        choosePokemon(row);
    }

    private void choosePokemon(int row) {
        JDialog picker = new JDialog(dialog, "Pick a pokemon", true);
        picker.setSize(WINDOW_WIDTH + 200, WINDOW_HEIGHT + 150);
        picker.setLocationRelativeTo(dialog);

        DisplayPokemons grid = new DisplayPokemons(
                Storage.loadAllPokemons(),
                p -> {picker.dispose(); completePurchase(row, p);});

        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> picker.dispose());

        picker.add(grid, BorderLayout.CENTER);
        picker.add(cancel, BorderLayout.SOUTH);
        picker.setVisible(true);
    }

    private void completePurchase(int row, Pokemon p) {
        String error = Storage.buyMove(row, p);
        refreshBalance();
        JOptionPane.showMessageDialog(dialog,
                error != null ? error : p.getName() + " has learned the move.");
    }



}
