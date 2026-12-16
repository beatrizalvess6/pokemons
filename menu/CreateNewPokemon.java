package menu;

import pokemon.*;
import moves.*;
import external_memory.*;

// imports - io
import java.io.File;
import java.io.IOException;

// imports - swing
import javax.imageio.ImageIO;
import javax.swing.*;

// imports - awt & util
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import java.awt.Graphics2D;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class CreateNewPokemon {

    private static final int WINDOW_WIDTH = 480;
    private static final int WINDOW_HEIGHT = 720;
    private static final String FOLDER_FOR_SPRITES = "sprites";
    private static final String FOLDER_FOR_MIRRORED_SPRITES = "sprites_mirrored";

    private JDialog dialog;
    private JTextField nameField;
    private JComboBox<Type> typeBox;

    private JTextField hpField;
    private JTextField hpGrowthField;
    private JTextField atkField;
    private JTextField atkGrowthField;
    private JTextField defField;
    private JTextField defGrowthField;
    private JTextField spdField;
    private JTextField spdGrowthField;

    private JComboBox<Move>[] moveBoxes;
    private File sprite;
    private JLabel spriteLabel;
    private JLabel preview;

    // private Storage storage;

    public CreateNewPokemon(StartScreen screen) {

        dialog = new JDialog(screen.getFrame(), "New pokemon", true);
        dialog.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        dialog.setLocationRelativeTo(screen.getFrame());

        createForm();
    }

    public void show() {
        dialog.setVisible(true);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private void createForm() {
        JPanel formPanel = new JPanel(new GridLayout());

        nameField = new JTextField();
        addField(formPanel, "Pokemon name:", nameField);

        typeBox = new JComboBox<>();
        for (int i = 0; i < Type.allTypes().length; i++) {
            typeBox.addItem(Type.allTypes()[i]);
        }
        formPanel.add(new JLabel("Pokemon type:"));
        formPanel.add(typeBox);

        hpField = new JTextField();
        hpGrowthField = new JTextField();
        atkField = new JTextField();
        atkGrowthField = new JTextField();
        defField = new JTextField();
        defGrowthField = new JTextField();
        spdField = new JTextField();
        spdGrowthField = new JTextField();

        addField(formPanel, "HP (Hit Points):", hpField);
        addField(formPanel, "HP Growth:", hpGrowthField);
        addField(formPanel, "Attack:", atkField);
        addField(formPanel, "Attack Growth:", atkGrowthField);
        addField(formPanel, "Defense:", defField);
        addField(formPanel, "Defense Growth:", defGrowthField);
        addField(formPanel, "Speed:", spdField);
        addField(formPanel, "Speed Growth:", spdGrowthField);

        moveBoxes = (JComboBox<Move>[]) new JComboBox[4];
        for (int i = 0; i < 4; i++) {
            moveBoxes[i] = new JComboBox<>();
            formPanel.add(new JLabel("Move " + (i + 1) + ":"));
            formPanel.add(moveBoxes[i]);
        }

        refreshMoveChoices();
        typeBox.addActionListener(e -> refreshMoveChoices());

        JButton spriteButton = new JButton("Select Sprite");
        spriteLabel = new JLabel("No sprite selected");
        preview = new JLabel();
        spriteButton.addActionListener(e -> selectSprite());
        formPanel.add(new JLabel("Sprite:"));
        formPanel.add(spriteButton);
        formPanel.add(spriteLabel);
        formPanel.add(preview);

        JPanel bottomPanel = new JPanel();
        JButton saveButton = new JButton("Save Pokemon");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(e -> savePokemon());
        cancelButton.addActionListener(e -> dialog.dispose());
        bottomPanel.add(saveButton);
        bottomPanel.add(cancelButton);

        dialog.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
    }

    private void refreshMoveChoices() {
        Type type = (Type) typeBox.getSelectedItem();
        if (type == null) { return;}

        int totalMoves = Storage.getAvailableMoves().length;

        for (int i = 0; i < moveBoxes.length; i++) {
            moveBoxes[i].removeAllItems();   // clear the old choices

            for (int j = 0; j < totalMoves; j++) {
                Move move = Storage.getMove(j);

                // healing and status moves have no type, so any pokemon can have them
                if (!(move instanceof DamageMove) || type.canHave((DamageMove) move)) {
                    moveBoxes[i].addItem(move);
                }
            }
        }

    }

    private void selectSprite() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a sprite for your Pokemon");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "GIF Images", "gif"));

        int result = chooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            sprite = chooser.getSelectedFile();
            spriteLabel.setText(sprite.getName());
            ImageIcon image = new ImageIcon(sprite.getPath());
            preview.setIcon(new ImageIcon(image.getImage()));
        }
    }

    // validations
    private boolean isValidNumber(JTextField field, String fieldName) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value <= 0) {
                JOptionPane.showMessageDialog(dialog,
                        fieldName + " must be positive (> 0).");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog,
                    fieldName + " must be an integer."
            );
            return false;
        }
    }

    private boolean isValidGrowth(JTextField field, String fieldName) {

        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value < 0) {
                JOptionPane.showMessageDialog(
                        dialog,
                        fieldName + " can't be negative.");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    dialog,
                    fieldName + " must be an integer.");
            return false;
        }
    }

    private boolean areValidStats() {
        return isValidNumber(hpField, "HP")
                && isValidGrowth(hpGrowthField, "HP Growth")
                && isValidNumber(atkField, "Attack")
                && isValidGrowth(atkGrowthField, "Attack Growth")
                && isValidNumber(defField, "Defense")
                && isValidGrowth(defGrowthField, "Defense Growth")
                && isValidNumber(spdField, "Speed")
                && isValidGrowth(spdGrowthField, "Speed Growth");
    }

    private boolean isValidName() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "Name cannot be empty."
            );
            return false;
        }

        if (Storage.nameExists(name)) {
            JOptionPane.showMessageDialog(
                    frame,
                    "A Pokemon with the same name already exists."
            );
            return false;
        }
        return true;
    }
    private boolean validMoves() {
        for (int i = 0; i < 4; i++) {
            if (moveBoxes[i].getSelectedItem() == null) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Select all 4 moves.");
                return false;
            }
            Move selectedMove = (Move) moveBoxes[i].getSelectedItem();
            for (int j = 0; j < i; j++) {
                Move prevMove = (Move) moveBoxes[j].getSelectedItem();
                if (selectedMove.getName().equals(prevMove.getName())) {
                    JOptionPane.showMessageDialog(
                            dialog,
                            "You cannot select the same move twice.");
                    return false;
                }
            }
        }
        return true;
    }

    private void flipSprite(String originalPath, String outputPath)
            throws IOException {
        BufferedImage image = ImageIO.read(new File(originalPath));
        if (image == null) {throw new IOException("Invalid or unsupported image.");}
        int width = image.getWidth();
        int height = image.getHeight();

        BufferedImage flipped = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2d = flipped.createGraphics();

        AffineTransform transform = new AffineTransform();

        transform.translate(width, 0);
        transform.scale(-1, 1);
        g2d.drawImage(image, transform, null);
        g2d.dispose();
        Files.createDirectories(Path.of(outputPath).getParent());
        ImageIO.write(flipped, "gif", new File(outputPath));
    }

    private String saveSprite(String pokemonName) {
        try {
            Path originalFolder = Path.of(FOLDER_FOR_SPRITES);
            Path mirroredFolder = Path.of(FOLDER_FOR_MIRRORED_SPRITES);

            Files.createDirectories(originalFolder);
            Files.createDirectories(mirroredFolder);
            String fileName = pokemonName.toLowerCase() + ".gif";

            Path originalPath = originalFolder.resolve(fileName);
            Path mirroredPath = mirroredFolder.resolve(fileName);

            Files.copy(
                    sprite.toPath(),
                    originalPath,
                    StandardCopyOption.REPLACE_EXISTING);

            flipSprite(
                    originalPath.toString(),
                    mirroredPath.toString()
            );

            return originalPath.toString();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    dialog,
                    "Could not save the sprite: " + e.getMessage());
            return null;
        }
    }

    private void savePokemon() {
        // is the name valid ???
        if (!isValidName()) { return;}

        // are all the stats valid ???
        if (!areValidStats()) { return;}

        // user selected all moves ???
        if (!validMoves()) {return;}

        // is the sprite the user selected valid ???
        if (sprite == null) {
            JOptionPane.showMessageDialog(
                    dialog,
                    "Please select a Pokemon sprite.");
            return;
        }

        // get info from the form
        String name = nameField.getText().trim();
        Type type = (Type) typeBox.getSelectedItem();

        int hp = Integer.parseInt(hpField.getText().trim());
        int hpGrowth = Integer.parseInt(hpGrowthField.getText().trim());

        int atk = Integer.parseInt(atkField.getText().trim());
        int atkGrowth = Integer.parseInt(atkGrowthField.getText().trim());

        int def = Integer.parseInt(defField.getText().trim());
        int defGrowth = Integer.parseInt(defGrowthField.getText().trim());

        int spd = Integer.parseInt(spdField.getText().trim());
        int spdGrowth = Integer.parseInt(spdGrowthField.getText().trim());

        // save the sprite
        String spritePath = saveSprite(name);

        if (spritePath == null) {return;}

        String mirroredPath = FOLDER_FOR_MIRRORED_SPRITES + "/" +
                name.toLowerCase() + ".gif";

        Move[] moves = new Move[4];
        for (int i = 0; i < 4; i++) {
            Move selectedMove = (Move) moveBoxes[i].getSelectedItem();
            moves[i] = selectedMove.copy();
        }

        Pokemon p = new Pokemon(
                name,
                type,
                hp, hpGrowth,
                atk, atkGrowth,
                def, defGrowth,
                spd, spdGrowth,
                spritePath,
                mirroredPath,
                moves);

        Storage.savePokemon(p);
        JOptionPane.showMessageDialog(
                dialog,
                name + " was created successfully!");

        dialog.dispose();

    }
}
