package menu;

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

    private static final int WINDOW_WIDTH = 550;
    private static final int WINDOW_HEIGHT = 750;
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

    private JComboBox<Move>[] moves;
    private File sprite;

    private Storage storage;

    public CreateNewPokemon(StartScreen startScreen, Storage storage) {
        this.screen = startScreen;
        this.storage = storage;

        frame = new JFrame("Create a new Pokemon: ");
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        createForm();
    }

    public void show() {
        frame.setVisible(true);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private void createForm() {
        frame.setLayout(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 8, 8));

        nameField = new JTextField();
        addField(formPanel, "Pokemon name:", nameField);

        typeBox = new JComboBox<>(Type.getTypes());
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

        frame.add(formPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(createMoveBoxes(), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel();
        JButton spriteButton = new JButton("Select Sprite");
        JButton saveButton = new JButton("Save Pokemon");
        spriteButton.addActionListener(e -> selectSprite());
        saveButton.addActionListener(e -> savePokemon());

        actionPanel.add(spriteButton);
        actionPanel.add(saveButton);

        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        frame.add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createMoveBoxes() {
        moves = new ArrayList<>();
        JPanel movePanel = new JPanel(new GridLayout(4, 2, 8, 8));
        for (int i = 0; i < 4; i++) {
            movePanel.add(new JLabel("Move " + (i + 1) + ":"));
            JComboBox<String> moveBox = new JComboBox<>();
            moveBox.addItem("-- Select move --");
            moves.add(moveBox);
            movePanel.add(moveBox);
        }

        return movePanel;
    }

    // updateMoveOptions

    private void selectSprite() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a sprite for your Pokemon");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "GIF Images", "gif"));

        int result = chooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            sprite = chooser.getSelectedFile();
            JOptionPane.showMessageDialog(
                    frame,
                    "Sprite selected: " + sprite.getName()
            );
        }
    }

    // validations
    private boolean isValidNumber(JTextField field, String fieldName) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value <= 0) {
                JOptionPane.showMessageDialog(frame,
                        fieldName + " must be positive (> 0).");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame,
                    fieldName + " must be an integer."
            );
            return false;
        }
    }

    private boolean areValidStats() {
        return isValidNumber(hpField, "HP")
                && isValidNumber(hpGrowthField, "HP Growth")
                && isValidNumber(atkField, "Attack")
                && isValidNumber(atkGrowthField, "Attack Growth")
                && isValidNumber(defField, "Defense")
                && isValidNumber(defGrowthField, "Defense Growth")
                && isValidNumber(spdField, "Speed")
                && isValidNumber(spdGrowthField, "Speed Growth");
    }

    private boolean isValidName() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "Name cannot be empty."
            );
            return false;
        }
        if (storage.nameExists(name)) {
            JOptionPane.showMessageDialog(
                    frame,
                    "A Pokemon with the same name already exists."
            );
            return false;
        }
        return true;
    }
    private boolean validMoves() {
        String[] selectedMoves = new String[4];

        for (int i = 0; i < 4; i++) {
            String move = (String) moves.get(i).getSelectedItem();
            if (moves.get(i).getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(frame, "Select all 4 moves."
                );
                return false;
            }

            for (int j = 0; j < i; j++) {
                if (selectedMoves[j].equals(move)) {
                    JOptionPane.showMessageDialog(
                            frame,
                            "You cannot select the same move more than once."
                    );
                    return false;
                }
            }

            selectedMoves[i] = move;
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

        ImageIO.write(flipped, "gif", new File(outputPath));
    }

    private String saveSprite(String pokemonName) {
        try {
            Path originalFolder = Path.of("sprites");
            Path mirroredFolder = Path.of("sprites_mirrored");
            Files.createDirectories(originalFolder);
            Files.createDirectories(mirroredFolder);
            Path originalPath = originalFolder.resolve(
                    pokemonName.toLowerCase() + ".gif");
            Files.copy(
                    sprite.toPath(),
                    originalPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            flipSprite(originalPath.toString(),
                    mirroredFolder.resolve(
                            pokemonName.toLowerCase() + ".gif"
                    ).toString());

            return originalPath.toString();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Could not save the sprite: " + e.getMessage()
            );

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
                    frame,
                    "Please select a Pokemon sprite.");
            return;
        }

        // get info from the form
        String name = nameField.getText().trim();
        String type = (String) typeBox.getSelectedItem();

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

        // pokemon constructor ....

    }
}
