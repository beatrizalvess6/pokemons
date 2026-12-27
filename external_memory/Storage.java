package external_memory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

import moves.DamageMove;
import moves.HealingMove;
import moves.Move;
import moves.StatusMove;
import pokemon.Pokemon;

public class Storage {

    // paths
    private static final String BASE_DIR = "external_memory";
    private static final String POKEMONS_FILE = BASE_DIR + "/pokemons.txt";
    private static final String MOVES_FILE = BASE_DIR + "/moves.txt";
    private static final String BALANCE_FILE = BASE_DIR + "/balance.txt";
    private static final String SHOP_FILE = BASE_DIR + "/moves_shop.txt";

    private static final String BATTLE_SCREEN_DIR = BASE_DIR + "/battle_screen";
    private static final String SPRITES_DIR = BASE_DIR + "/sprites";
    private static final String MIRRORED_DIR = BASE_DIR + "/mirrored_sprites";

    private static final String BACKGROUND_FILE = BATTLE_SCREEN_DIR + "/background.jpg";
    private static final String PARALYSIS_ICON = BATTLE_SCREEN_DIR + "/paralysis.png";
    private static final String POISON_ICON = BATTLE_SCREEN_DIR + "/poison.png";
    private static final String WEAKEN_ICON = BATTLE_SCREEN_DIR + "/weaken.png";
    private static final String INFO_ICON = BATTLE_SCREEN_DIR + "/info.png";

    // the user can have only MAX_POKEMONS and MAX_MOVES
    private static final int MAX_POKEMONS = 20;
    private static final int MAX_MOVES = 25;


    // initialize lists with the predefined move names and pokemon names
    private static final String[] moveNames = new String[MAX_MOVES];
    private static final Move[] moveCatalog = new Move[MAX_MOVES];
    private static final String[] pokemonNames = new String[MAX_POKEMONS];
    private static final Pokemon[] pokemons = new Pokemon[MAX_POKEMONS];

    // number of moves and pokemons currently stored
    // for easily finding the next free position when adding new Pokemons/Moves
    private static int numbPokemons = 0;
    private static int numbMoves = 0;

    //  initialize the bank balance as zero
    private static int bankBalance = 0;

    // initialize the moves in the shop, their price
    private static final ArrayList<Move> shopMoves = new ArrayList<Move>();
    private static final ArrayList<Integer> shopPrices = new ArrayList<Integer>();
    private static final ArrayList<String> shopLines = new ArrayList<String>();

    // From file initialization
    public static ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<String>();
        try {
            Scanner reader = new Scanner(new File(fileName));
            while (reader.hasNextLine()) {
                lines.add(reader.nextLine());
            }
            reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }

    public static void initFromFile() {
        // initialize game data
        readMoves();
        readShop();
        readPokemons();
        bankBalance = readBalance();
    }

    public static void readMoves() {
        // loads the moves from the txt file
        ArrayList<String> lines = readLines(MOVES_FILE);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            Move move = parseMoveLine(line);
            if (move != null) {
                addOrUpdateMoveSlot(move);
            }
        }
    }

    public static void readPokemons() {
        // loads the pokemons from the txt file
        ArrayList<String> lines = readLines(POKEMONS_FILE);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            Pokemon pokemon = parsePokemonLine(line);
            if (pokemon != null) {
                addOrUpdatePokemonSlot(pokemon);
            }
        }
    }

    public static int readBalance() {
        // reads balance from the txt file and stores it
        ArrayList<String> lines = readLines(BALANCE_FILE);
        if (!lines.isEmpty()) {
            String raw = lines.get(0).trim();
            if (!raw.isEmpty()) {
                try {
                    bankBalance = Integer.parseInt(raw);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid balance format: " + e.getMessage());
                }
            }
        }
        return bankBalance;
    }

    private static void readShop() {
        // reads the moves in the shop from the txt file
        shopMoves.clear();
        shopPrices.clear();
        shopLines.clear();

        for (String raw : readLines(SHOP_FILE)) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int split = line.lastIndexOf(';');
            if (split < 0) {
                System.out.println("Skipping malformed shop line: " + line);
                continue;
            }
            String moveLine = line.substring(0, split);
            Move move = parseMoveLine(moveLine);
            if (move == null) {
                continue;
            }
            try {
                shopPrices.add(Integer.parseInt(line.substring(split + 1).trim()));
                shopMoves.add(move);
                shopLines.add(moveLine);
            } catch (NumberFormatException e) {
                System.out.println("Invalid price in shop line: " + line);
            }
        }
    }

    // helper methods for reading and placing into arrays
    private static void addOrUpdateMoveSlot(Move move) {
        // stores a move in moveCatalog, its name in moveNames, increments numbMoves
        String name = getMoveName(move);
        if (name == null || name.isBlank()) {
            return;
        }
        String cleanName = name.trim();
        int existingIndex = findMoveIndex(cleanName);

        if (existingIndex >= 0) { // if the move already exists in the txt
            moveNames[existingIndex] = cleanName;
            moveCatalog[existingIndex] = move;
        } else if (numbMoves < MAX_MOVES) { // if it's a new move
            moveNames[numbMoves] = cleanName;
            moveCatalog[numbMoves] = move;
            numbMoves++;
        } else { // if there are already the max number of moves
            System.out.println("Maximum moves reached (" + MAX_MOVES + ")");
        }
    }

    private static void addOrUpdatePokemonSlot(Pokemon pokemon) {
        // stores a pokemon in pokemnos, its name in pokemonNames, increments numbPokemons
        String name = getPokemonName(pokemon);
        if (name == null || name.isBlank()) {
            return;
        }
        String cleanName = name.trim();
        int existingIndex = findPokemonIndex(cleanName);

        if (existingIndex >= 0) { // if this pokemon already exists
            pokemonNames[existingIndex] = cleanName;
            pokemons[existingIndex] = pokemon;
        } else if (numbPokemons < MAX_POKEMONS) { // if it's a new pokemon
            pokemonNames[numbPokemons] = cleanName;
            pokemons[numbPokemons] = pokemon;
            numbPokemons++;
        } else { // there's already the maximum amount of pokemons
            System.out.println("Maximum pokemons reached (" + MAX_POKEMONS + ")");
        }
    }

    public static int findMoveIndex(String name) {
        // find a move's index in moveCatalog from its name in moveNames
        for (int i = 0; i < numbMoves; i++) {
            if (moveNames[i] != null && moveNames[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1; // doesnt exist
    }

    public static int findPokemonIndex(String name) {
        // find a pokemon's index in pokemons from its name in pokemonNames
        for (int i = 0; i < numbPokemons; i++) {
            if (pokemonNames[i] != null && pokemonNames[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    public static String getMoveName(Move move) {
        return move.getName();
    }

    public static String getPokemonName(Pokemon pokemon) {
        return pokemon.getName();
    }

    public static int getNumPokemons() {return numbPokemons;}

    public static int getMaxPokemons() {return MAX_POKEMONS;}

    // name;kind;type;power or effect;maxPP
    private static Move parseMoveLine(String line) {
        // helper for reading move txt files
        String[] parts = line.split(";", -1);
        if (parts.length != 5) {
            System.out.println("Skipping malformed move line: " + line);
            return null;
        }

        String name = parts[0].trim();
        String kind = parts[1].trim();
        String type = parts[2].trim();

        if (name.isEmpty()) {
            System.out.println("Skipping move line with empty name: " + line);
            return null;
        }

        try {
            int power = Integer.parseInt(parts[3].trim());
            int maxPP = Integer.parseInt(parts[4].trim());

            switch (kind.toLowerCase()) {
                case "damage":
                    return new DamageMove(name, maxPP, type, power);
                case "healing":
                    return new HealingMove(name, maxPP, power);
                case "status":
                    // use name twice since name is equal to the status effect
                    // there is only one move per status effect
                    return new StatusMove(name, maxPP, name);
                default:
                    System.out.println("Unknown move kind in line: " + line);
                    return null;
            }
        } catch (IllegalArgumentException e) {
            // bad number or unknown type
            System.out.println("Invalid move line \"" + line + "\": " + e.getMessage());
            return null;
        }
    }

    // name;level;xp;hp,atk,def,spd;growth hp,atk,def,spd;moves;type
    private static Pokemon parsePokemonLine(String line) {
        // helper method for reading the pokemon txt file
        String[] parts = line.split(";", -1);
        if (parts.length != 7) {
            System.out.println("Skipping malformed pokemon line: " + line);
            return null;
        }

        try {
            String name = parts[0].trim();
            int level = Integer.parseInt(parts[1].trim());
            int xp = Integer.parseInt(parts[2].trim());
            int[] base = parseInts(parts[3]);
            int[] growth = parseInts(parts[4]);
            int[] moveIndexes = parseInts(parts[5]);
            String type = parts[6].trim();

            if (base.length != 4 || growth.length != 4
                    || moveIndexes.length < 4 || moveIndexes.length > 6) {
                System.out.println("Expected 4 stats, 4 growths and 4 to 6 moves: " + line);
                return null;
            }
            for (int index : moveIndexes) {
                if (index < 0 || index >= numbMoves) {
                    System.out.println("Unknown move " + index + " in line: " + line);
                    return null;
                }
            }

            int startHP = base[0] + growth[0] * level;

            return new Pokemon(name, level, xp,
                    startHP, base[0], growth[0],
                    base[1], growth[1],
                    base[2], growth[2],
                    base[3], growth[3],
                    new String[0], 0, 0, 0,
                    moveIndexes, type);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number in pokemon line \"" + line + "\": " + e.getMessage());
            return null;
        }
    }

    private static int[] parseInts(String text) {
        // parse multiple ints (4 bases, 4 growths, 4-6 moves)
        String[] pieces = text.split(",");
        int[] numbers = new int[pieces.length];
        for (int i = 0; i < pieces.length; i++) {
            numbers[i] = Integer.parseInt(pieces[i].trim());
        }
        return numbers;
    }

    public static Move getMove(int movePosition){
        return moveCatalog[movePosition].copy();
    }

    public static int getBalance(){
        return bankBalance;
    }

    public static Pokemon getPokemon(int pokemonPosition) {
        return pokemons[pokemonPosition].copy();
    }

    public static String[] getAvailableMoves() {
        return Arrays.copyOf(moveNames, numbMoves);
    }

    // create moveShop
    public static Object[][] getShopRows() {
        Object[][] rows = new Object[shopLines.size()][];
        for (int i = 0; i < rows.length; i++) {
            String[] p = shopLines.get(i).split(";");   // name;kind;type;power;maxPP
            if (p[1].trim().equalsIgnoreCase("Damage"))
                rows[i] = new Object[]{p[0], p[2], p[3], p[4], shopPrices.get(i)};
            // this is so the healing and status moves don't just appear with "None" in the type col
            else rows[i] = new Object[]{p[0], p[1], p[3], p[4], shopPrices.get(i)};
        }
        return rows;
    }

    public static int getShopPrice(int row) {
        return shopPrices.get(row);
    }

    public static Pokemon[] loadAllPokemons() {
        return Arrays.copyOf(pokemons, numbPokemons);
    }

    private static boolean canLearn(String pokemonType, String moveType) {
        // returns true if this pokemon type can learn this move type
        if (moveType.equalsIgnoreCase("None")) {
            return true;
        }
        String allowed = switch (pokemonType.toLowerCase()) {
            case "fire" -> "fire,ground,grass";
            case "water" -> "water,ground,grass,rock";
            case "grass" -> "grass,ground";
            case "ground" -> "ground,rock,fire";
            case "rock" -> "ground,grass,rock,fire";
            default -> "";
        };
        return Arrays.asList(allowed.split(",")).contains(moveType.toLowerCase());
    }

    public static boolean savePokemon(Pokemon p) {
        // updates existing pokemons
        // returns true if the save was successful
        ArrayList<String> lines = readLines(POKEMONS_FILE);
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(";", -1);
            if (parts.length == 7 && parts[0].trim().equalsIgnoreCase(p.getName())) {
                parts[1] = String.valueOf(p.getLevel());
                parts[2] = String.valueOf(p.getXP());
                parts[5] = Arrays.toString(p.getMovesIdx()).replaceAll("[\\[\\] ]", "");
                lines.set(i, String.join(";", parts));
            }
        }
        try {
            Files.write(Path.of(POKEMONS_FILE), lines);
        } catch (IOException e) {
            System.out.println("Could not save " + p.getName() + ": " + e.getMessage());
            return false;
        }
        addOrUpdatePokemonSlot(p.copy()); // keeps the loaded list up to date
        return true;
    }

    public static String buyMove(int row, Pokemon p) {
        // adds a move to a pokemon, decreases balance
        Move move = shopMoves.get(row);
        int price = shopPrices.get(row);
        int index = findMoveIndex(move.getName());

        if (bankBalance < price) return "Not enough PokeCoins!"; // user needs to have enough money
        if (p.getMovesIdx().length >= 6) return p.getName() + " already has the max number of moves."; // poks can have up to 6 moves
        for (int known : p.getMovesIdx()) {
            if (known == index) return p.getName() + " already knows this move."; // move is already in the pok's moves list
        }
        if (!canLearn(p.getType(), shopLines.get(row).split(";")[2])) { // types conflict
            return p.getName() + " can't learn this type of move.";
        }
        if (index < 0 && numbMoves >= MAX_MOVES) return "The move list is full."; // hit max amount of moves in moveCatalog

        try {
            if (index < 0) { // adding a new move to moveCatalog and moveNames
                Files.writeString(Path.of(MOVES_FILE),
                        System.lineSeparator() + shopLines.get(row), StandardOpenOption.APPEND);
                addOrUpdateMoveSlot(move.copy());
                index = findMoveIndex(move.getName());
            }
            p.addMove(index); // add the move to the pokemon's move list
            if (!savePokemon(p) || !updateBalance(-price)) {
                return "Could not save the purchase.";
            }
        } catch (IOException e) {
            return "Could not save the purchase: " + e.getMessage();
        }
        return null;
    }

    public static boolean updateBalance(int i) {
        // increase bank money and write the new value in the balance file
        int newBalance = bankBalance + i;
        try {
            Files.writeString(Path.of(BALANCE_FILE), String.valueOf(newBalance));
        } catch (IOException e) {
            System.out.println("Could not save the balance: " + e.getMessage());
            return false;
        }
        bankBalance = newBalance;
        return true;
    }

    public static boolean nameExists(String name){
        return findPokemonIndex(name.trim()) >= 0;
    }

    public static String getSpritePath(String name){
        String path = SPRITES_DIR + "/" + name.trim().toLowerCase() + ".gif";
        return path;
    }

    public static String getMirroredPath(String name){
        String path = MIRRORED_DIR + "/" + name.trim().toLowerCase() + ".gif";
        return path;
    }

    // returns null on success, or an error message
    public static String createPokemon(String name, int[] base, int[] growth,
                                       int[] moves, String type) {
        if (nameExists(name)) return "That Pokemon already exists.";
        if (numbPokemons >= MAX_POKEMONS) return "The Pokemon list is full.";

        // name;level;xp;stats;growths;moves;type
        String line = String.join(";", name, "1", "0",
                joinInts(base), joinInts(growth), joinInts(moves), type);

        Pokemon pokemon = parsePokemonLine(line);
        if (pokemon == null) return "Invalid Pokemon data.";

        try {
            Files.writeString(Path.of(POKEMONS_FILE), System.lineSeparator() + line,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            return "Could not save the Pokemon: " + e.getMessage();
        }
        addOrUpdatePokemonSlot(pokemon);
        return null;
    }

    private static String joinInts(int[] numbers) {
        return Arrays.toString(numbers).replaceAll("[\\[\\] ]", "");
    }

    public static String getBackgroundFile(){
        return BACKGROUND_FILE;
    }

    public static String getParalysisIcon(){
        return PARALYSIS_ICON;
    }

    public static String getPoisonIcon(){
        return POISON_ICON;
    }

    public static String getWeakenIcon(){
        return WEAKEN_ICON;
    }

    public static String getInfoIcon(){
        return INFO_ICON;
    }

    // returns true if the Pokemon was deleted
    public static boolean deletePokemon(String name) {
        String cleanName = name.trim();
        ArrayList<String> lines = readLines(POKEMONS_FILE);

        boolean removed = lines.removeIf(line -> {
            String[] parts = line.split(";", -1);
            return parts.length == 7 && parts[0].trim().equalsIgnoreCase(cleanName);
        });
        if (!removed) { // failed to remove
            return false;
        }

        try {
            Files.write(Path.of(POKEMONS_FILE), lines);
        } catch (IOException e) {
            System.out.println("Could not delete " + cleanName + ": " + e.getMessage());
            return false;
        }

        // also remove it from the loaded list, shifting the later ones back
        int index = findPokemonIndex(cleanName);
        if (index >= 0) {
            int after = numbPokemons - index - 1;
            System.arraycopy(pokemons, index + 1, pokemons, index, after);
            System.arraycopy(pokemonNames, index + 1, pokemonNames, index, after);
            numbPokemons--;
            pokemons[numbPokemons] = null;
            pokemonNames[numbPokemons] = null;
        }

        // delete the sprite files too
        try {
            Files.deleteIfExists(Path.of("external_memory/sprites/" + cleanName + ".gif"));
            Files.deleteIfExists(Path.of("external_memory/mirrored_sprites/" + cleanName + ".gif"));
        } catch (IOException e) {
            System.out.println("Could not delete sprites for " + cleanName + ": " + e.getMessage());
        }
        return true;
    }

    public static String getTypeIcon(String type){
        return BATTLE_SCREEN_DIR  + "/" + type.toLowerCase() + ".png";
    }
}