package menu;

// imports
import moves.Move;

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
        for (int i = 0; i < shopMoves.length; i++) {
            Move m = shopMoves[i];
            model.addRow(new Object[]{
                    m.getName(),
                    m.getType(),
                    m.getPower(),
                    m.getPP(),
                    m.getCost()
            });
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
        balanceLabel.setText("Balance: " + storage.getBalance() + "pokecoins");
    }

    private void buyMove() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(dialog, "Select a move.");
            return;
        }

        Move move = shopMoves[row];

        if (storage.getBalance() < move.getCost()) {
            JOptionPane.showMessageDialog(dialog, "Not enough pokecoins!");
            return;
        }

        choosePokemon(move);
    }

    private void choosePokemon(Move move) {
        JDialog picker = new JDialog(dialog, "Pick a pokemon", true);
        picker.setSize(WINDOW_WIDTH + 200, WINDOW_HEIGHT + 150);
        picker.setLocationRelativeTo(dialog);

        DisplayPokemons grid = new DisplayPokemons(
                storage.loadAllPokemons(),
                p -> {picker.dispose(); completePurchase(move, p);});

        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> picker.dispose());

        picker.add(grid, BorderLayout.CENTER);
        picker.add(cancel, BorderLayout.SOUTH);
        picker.setVisible(true);
    }

    private void completePurchase(Move move, Pokemon p) {
        if (p.getMoves().length >= MAX_MOVES) {
            JOptionPane.showMessageDialog(
                    dialog,
                    p.getName() + " already has the max number of moves. " +
                            "The operation was cancelled.");
            return;
        }

        if (!p.getType().canHave(move)) {
            JOptionPane.showMessageDialog(dialog,
                    p.getName() + " can't learn this type of move. " +
                            "The operation was cancelled.");
            return;
        }

        storage.setBalance(storage.getBalance() - move.getCost());
        p.addMove(move.copy());
        storage.savePokemon(p);
        refreshBalance();
        JOptionPane.showMessageDialog(dialog,
                p.getName() + " has learned " + move.getName() + ".");
    }

}
