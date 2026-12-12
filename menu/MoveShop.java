package menu;

// imports
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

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
    }

    public void show() {
        dialog.setVisible(true);
    }

    private void refreshBalance() {
        balanceLabel.setText("Balance: " + storage.getBalance() + "pokecoins");
    }

}
