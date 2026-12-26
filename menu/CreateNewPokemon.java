package menu;

// imports
import external_memory.Storage;
import moves.*;
import pokemon.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import javax.imageio.*;
import javax.imageio.metadata.*;
import javax.imageio.stream.*;
import org.w3c.dom.*;
import java.awt.image.WritableRaster;

public class CreateNewPokemon {

    /**
     * This class creates a form for the user to create a new pokemon.
     * The user can enter the name, type, stats, growth values and moves,
     * select a sprite, and save the pokemon to the Storage class.
     * It also includes some validations of the information inserted
     * before creating and saving the pokemon.
     */

    // dimensions of the dialog
    private static final int WINDOW_WIDTH = 480;
    private static final int WINDOW_HEIGHT = 720;

    private JDialog dialog;
    private JTextField nameField;
    private JComboBox<String> typeBox;

    // all the types a pokemon can be
    private Type[] allTypes = Type.allTypes();

    // index 0 = HP, 1 = Attack, 2 = Defense, 3 = Speed
    private String[] statNames = {"HP", "Attack", "Defense", "Speed"};
    private JTextField[] statFields = new JTextField[4];
    private JTextField[] growthFields = new JTextField[4];

    // dropdown boxes to select the moves the pokemon can have
    private ArrayList<JComboBox<String>> moveBoxes = new ArrayList<JComboBox<String>>();

    // positions (the indexes) in the Storage move list of the moves this type can have
    private ArrayList<Integer> allowedMoves = new ArrayList<Integer>();

    private File sprite;
    private JLabel spriteLabel;
    private JLabel preview;

    // CONSTRUCTOR: creates the dialog window and the form
    public CreateNewPokemon(StartScreen screen) {

        dialog = new JDialog(screen.getFrame(), "New pokemon", true);
        dialog.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        dialog.setLocationRelativeTo(screen.getFrame());

        createForm();
    }

    // displays this window
    public void show() {
        dialog.setVisible(true);
    }

    // creates and organizes all of the buttons and fields on the dialog window
    private void createForm() {
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // name
        nameField = new JTextField();
        formPanel.add(new JLabel("Pokemon name:"));
        formPanel.add(nameField);

        // type
        typeBox = new JComboBox<String>();
        for (int i = 0; i < allTypes.length; i++) {
            typeBox.addItem(allTypes[i].getName());
        }
        formPanel.add(new JLabel("Pokemon type:"));
        formPanel.add(typeBox);

        // stats and growths
        for (int i = 0; i < 4; i++) {
            statFields[i] = new JTextField();
            growthFields[i] = new JTextField();
            formPanel.add(new JLabel(statNames[i] + ":"));
            formPanel.add(statFields[i]);
            formPanel.add(new JLabel(statNames[i] + " growth:"));
            formPanel.add(growthFields[i]);
        }

        // 4 moves
        for (int i = 0; i < 4; i++) {
            JComboBox<String> box = new JComboBox<String>();
            moveBoxes.add(box);
            formPanel.add(new JLabel("Move " + (i + 1) + ":"));
            formPanel.add(box);
        }
        refreshMoveChoices();
        // when the type changes, the allowed moves change too
        typeBox.addActionListener(e -> refreshMoveChoices());

        // sprite
        JButton spriteButton = new JButton("Select Sprite (.gif)");
        spriteButton.addActionListener(e -> selectSprite());
        spriteLabel = new JLabel("No sprite selected");
        preview = new JLabel();
        formPanel.add(new JLabel("Sprite:"));
        formPanel.add(spriteButton);
        formPanel.add(spriteLabel);
        formPanel.add(preview);

        // save and cancel
        JButton saveButton = new JButton("Save Pokemon");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(e -> savePokemon());
        cancelButton.addActionListener(e -> dialog.dispose());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(saveButton);
        bottomPanel.add(cancelButton);

        dialog.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
    }

    // fills the 4 move boxes with the moves the selected type can have
    private void refreshMoveChoices() {
        Type type = allTypes[typeBox.getSelectedIndex()];

        allowedMoves.clear();
        int totalMoves = Storage.getAvailableMoves().length;

        for (int j = 0; j < totalMoves; j++) {
            Move move = Storage.getMove(j);
            // healing and status moves have no type, so every pokemon can have them
            boolean allowed = true;
            if (move instanceof DamageMove) {
                allowed = type.canHave((DamageMove) move);
            }
            if (allowed) {
                allowedMoves.add(j);
            }
        }

        for (int i = 0; i < moveBoxes.size(); i++) {
            JComboBox<String> box = moveBoxes.get(i);
            box.removeAllItems();

            for (int k = 0; k < allowedMoves.size(); k++) {
                Move move = Storage.getMove(allowedMoves.get(k));
                box.addItem(moveText(move));
            }

            // start with different moves in each box
            if (i < allowedMoves.size()) {
                box.setSelectedIndex(i);
            }
        }
    }

    // text shown in the move boxes
    private String moveText(Move move) {
        if (move instanceof DamageMove) {
            DamageMove damageMove = (DamageMove) move;
            return move.getName() + " (" + damageMove.getType()
                    + ", power " + damageMove.getPower() + ")";
        }
        return move.getName();
    }

    // opens a file chooser so the user can select the sprite they want
    // and they can preview it
    private void selectSprite() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a sprite for your Pokemon");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "GIF Images", "gif"));

        int result = chooser.showOpenDialog(dialog);
        if (result == JFileChooser.APPROVE_OPTION) {
            sprite = chooser.getSelectedFile();
            spriteLabel.setText(sprite.getName());

            ImageIcon image = new ImageIcon(sprite.getPath());
            preview.setIcon(new ImageIcon(
                    image.getImage().getScaledInstance(96, 96, Image.SCALE_DEFAULT)));
        }
    }

    // VALIDATIONS

    // 1. checking if a field has a valid int (the min depends on the field: base or growth)
    private boolean isValidInt(JTextField field, String fieldName, int minimum) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value < minimum) {
                JOptionPane.showMessageDialog(dialog,
                        fieldName + " must be at least " + minimum + ".");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, fieldName + " must be an integer.");
            return false;
        }
    }

    // checking if all base and growth values are valid
    private boolean areValidStats() {
        for (int i = 0; i < 4; i++) {
            // base stats have to be > 0, growths can be 0
            if (!isValidInt(statFields[i], statNames[i], 1)) {
                return false;
            }
            if (!isValidInt(growthFields[i], statNames[i] + " growth", 0)) {
                return false;
            }
        }
        return true;
    }

    // 2. checking if the name the user wants to give the pokemon is valid
    // a valid name means it's not empty, can only have letters and numbers
    // (bc this will be used when creating the files) and there isn't already
    // a pokemon with the same name
    private boolean isValidName() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Name can't be empty.");
            return false;
        }

        // only letters and numbers, because the name is used in the files
        for (int i = 0; i < name.length(); i++) {
            if (!Character.isLetterOrDigit(name.charAt(i))) {
                JOptionPane.showMessageDialog(dialog,
                        "The name can only have letters and numbers (no spaces).");
                return false;
            }
        }
        if (Storage.nameExists(name)) {
            JOptionPane.showMessageDialog(dialog,
                    "A Pokemon with the same name already exists.");
            return false;
        }
        return true;
    }

    // 3. checking that the user selected all the 4 moves and none are repeated
    private boolean areValidMoves() {
        for (int i = 0; i < 4; i++) {
            if (moveBoxes.get(i).getSelectedIndex() < 0) {
                JOptionPane.showMessageDialog(dialog, "Select all 4 moves.");
                return false;
            }
        }
        // comparing every move with the ones before it
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < i; j++) {
                if (moveBoxes.get(i).getSelectedIndex() == moveBoxes.get(j).getSelectedIndex()) {
                    JOptionPane.showMessageDialog(dialog,
                            "You can't select the same move twice.");
                    return false;
                }
            }
        }
        return true;
    }

    // this mirrors the sprite horizontally so two pokemons can be facing each other
    // in the battles. animated gifs keep their animation, jpgs are read and
    // written back as a single-frame gif
    public static void flipSprite(String originalPath, String outputPath) throws IOException {
        File outputFile = new File(outputPath);
        outputFile.delete();

        // detect whether this is a real (possibly animated) GIF we can process frame-by-frame
        boolean isGif = false;
        try (ImageInputStream probe = ImageIO.createImageInputStream(new File(originalPath))) {
            java.util.Iterator<ImageReader> readers = ImageIO.getImageReaders(probe);
            if (readers.hasNext()) {
                ImageReader r = readers.next();
                String format = r.getFormatName();
                r.dispose();
                isGif = "gif".equalsIgnoreCase(format);
            }
        }

        if (isGif) {
            flipGif(originalPath, outputPath);
        } else {
            flipStillImage(originalPath, outputPath);
        }
    }

    // GIF animation
    private static void flipGif(String originalPath, String outputPath) throws IOException {
        ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
        ImageWriter writer = ImageIO.getImageWritersByFormatName("gif").next();

        try (ImageInputStream in = ImageIO.createImageInputStream(new File(originalPath));
             ImageOutputStream out = ImageIO.createImageOutputStream(new File(outputPath))) {
            reader.setInput(in);
            writer.setOutput(out);

            // information about the whole gif, such as its size
            IIOMetadata gifData = reader.getStreamMetadata();
            Element screen = (Element) ((Element) gifData.getAsTree("javax_imageio_gif_stream_1.0"))
                    .getElementsByTagName("LogicalScreenDescriptor").item(0);
            int screenWidth = Integer.parseInt(screen.getAttribute("logicalScreenWidth"));

            writer.prepareWriteSequence(gifData);
            int frames = reader.getNumImages(true);

            for (int i = 0; i < frames; i++) {
                BufferedImage frame = reader.read(i);
                IIOMetadata frameData = reader.getImageMetadata(i);
                String format = frameData.getNativeMetadataFormatName();
                Element tree = (Element) frameData.getAsTree(format);
                Element position = (Element) tree.getElementsByTagName("ImageDescriptor").item(0);

                // a frame can be smaller than the gif, so its position is mirrored too
                int left = Integer.parseInt(position.getAttribute("imageLeftPosition"));
                int newLeft = screenWidth - left - frame.getWidth();
                position.setAttribute("imageLeftPosition", String.valueOf(newLeft));

                // the original data is read-only, so we put the changes in a new one
                IIOMetadata newData = writer.getDefaultImageMetadata(new ImageTypeSpecifier(frame), null);
                newData.setFromTree(format, tree);

                writer.writeToSequence(new IIOImage(mirror(frame), null, newData), null);
            }
            writer.endWriteSequence();
        } finally {
            reader.dispose();
            writer.dispose();
        }
    }

    // JPG or single-frame GIF: read, mirror, write as GIF
    private static void flipStillImage(String originalPath, String outputPath) throws IOException {
        BufferedImage image = ImageIO.read(new File(originalPath));
        if (image == null) {
            throw new IOException("Unsupported image format: " + originalPath);
        }

        BufferedImage mirrored = mirror(image);

        File outputFile = new File(outputPath);
        outputFile.getParentFile().mkdirs();

        ImageWriter writer = ImageIO.getImageWritersByFormatName("gif").next();
        try (ImageOutputStream out = new MemoryCacheImageOutputStream(
                new FileOutputStream(outputFile))) {
            writer.setOutput(out);
            ImageWriteParam param = writer.getDefaultWriteParam();
            IIOMetadata meta = writer.getDefaultImageMetadata(
                    ImageTypeSpecifier.createFromRenderedImage(mirrored), param);
            writer.write(null, new IIOImage(mirrored, null, meta), param);
        } finally {
            writer.dispose();
        }
    }

    // this mirrors one frame pixel by pixel, keeping its colors and transparency
    private static BufferedImage mirror(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        WritableRaster source = image.getRaster();
        WritableRaster result = source.createCompatibleWritableRaster();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                result.setDataElements(width - 1 - x, y, source.getDataElements(x, y, null));
            }
        }
        return new BufferedImage(image.getColorModel(), result, image.isAlphaPremultiplied(), null);
    }

    // copies the sprite to the sprites folder and creates the mirrored one
    private boolean saveSprites(String name) {
        try {
            String originalPath = "external_memory/sprites/" + name.toLowerCase() + ".gif";
            String mirroredPath = "external_memory/mirrored_sprites/" + name.toLowerCase() + ".gif";

            Files.createDirectories(Path.of("external_memory/sprites"));
            Files.createDirectories(Path.of("external_memory/mirrored_sprites"));

            Files.copy(sprite.toPath(), Path.of(originalPath),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            flipSprite(originalPath, mirroredPath);
            return true;

        } catch (IOException e) {
            JOptionPane.showMessageDialog(dialog,
                    "Couldn't save the sprite: " + e.getMessage());
            return false;
        }
    }

    // this calls all the validation methods to check if the info the user gave is valid
    // and creates the pokemon
    private void savePokemon() {
        // is the name valid??
        if (!isValidName()) {
            return;
        }
        // are the stats valid (according to their diff min values)??
        if (!areValidStats()) {
            return;
        }
        // did the user selected 4 diff moves??
        if (!areValidMoves()) {
            return;
        }
        // did the user provide a valid sprite for the pokemon???
        if (sprite == null) {
            JOptionPane.showMessageDialog(dialog,
                    "Please select a Pokemon sprite.");
            return;
        }

        // reading everything from the form
        String name = nameField.getText().trim();
        String type = allTypes[typeBox.getSelectedIndex()].getName();

        int[] base = new int[4];
        int[] growth = new int[4];

        for (int i = 0; i < 4; i++) {
            base[i] = Integer.parseInt(statFields[i].getText().trim());
            growth[i] = Integer.parseInt(growthFields[i].getText().trim());
        }

        // this is to get this indexes of the moves the user selected from the original
        // move list that is in the Storage class
        int[] moveIdx = new int[4];

        for (int i = 0; i < 4; i++) {
            int selected = moveBoxes.get(i).getSelectedIndex();
            moveIdx[i] = allowedMoves.get(selected);
        }

        // this creates the pokemon with the info provided
        // the pokemon starts at level 1 and XP 0
        // and the rounds for the status moves default to 0
        Pokemon pokemon = new Pokemon(
                name, 1, 0,
                base[0], base[0], growth[0],
                base[1], growth[1],
                base[2], growth[2],
                base[3], growth[3],
                new String[0], 0, 0, 0,
                moveIdx, type
        );

        // saving the sprites
        if (!saveSprites(name)) {
            return;
        }

        String error = Storage.createPokemon(name, base, growth, moveIdx, type);
        if (error != null) {
            JOptionPane.showMessageDialog(dialog, error);
            return;
        }

        JOptionPane.showMessageDialog(dialog, name + " was created successfully!");
        dialog.dispose();

    }
}
