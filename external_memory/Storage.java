package external_memory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import moves.Move;
import pokemon.Pokemon;

public class Storage {

    // paths
    private static final String BASE_DIR = "external_memory";
    private static final String STORAGE_FILE = BASE_DIR + "/storage.dat";
    private static final String POKEMONS_FILE = BASE_DIR + "/pokemons.txt";
    private static final String MOVES_FILE = BASE_DIR + "/moves.txt";
    private static final String BALANCE_FILE = BASE_DIR + "/balance.txt";

    private static final String BATTLE_SCREEN_DIR = BASE_DIR + "/battle_screen";
    private static final String SPRITES_DIR = BASE_DIR + "/sprites";

    private static final String BACKGROUND_FILE = BATTLE_SCREEN_DIR + "/background.jpg";
    private static final String PARALYSIS_ICON = BATTLE_SCREEN_DIR + "/paralysis.png";
    private static final String POISON_ICON = BATTLE_SCREEN_DIR + "/poison.png";
    private static final String WEAKEN_ICON = BATTLE_SCREEN_DIR + "/weaken.png";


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
    private static double bankBalance = 0.0;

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
        readMoves();
        readPokemons();
        getBalance();
    }

    public static void readMoves() {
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

    public static double getBalance() {
        ArrayList<String> lines = readLines(BALANCE_FILE);
        if (!lines.isEmpty()) {
            String raw = lines.get(0).trim();
            if (!raw.isEmpty()) {
                try {
                    bankBalance = Double.parseDouble(raw);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid balance format: " + e.getMessage());
                }
            }
        }
        return bankBalance;
    }

    // =========================================================
    // Helper methods for reading & placing into arrays
    // =========================================================
    private static void addOrUpdateMoveSlot(Move move) {
        String name = getMoveName(move);
        if (name == null || name.isBlank()) {
            return;
        }
        String cleanName = name.trim();
        int existingIndex = findMoveIndex(cleanName);

        if (existingIndex >= 0) {
            moveNames[existingIndex] = cleanName;
            moveCatalog[existingIndex] = move;
        } else if (numbMoves < MAX_MOVES) {
            moveNames[numbMoves] = cleanName;
            moveCatalog[numbMoves] = move;
            numbMoves++;
        } else {
            System.out.println("Maximum moves reached (" + MAX_MOVES + ")");
        }
    }

    private static void addOrUpdatePokemonSlot(Pokemon pokemon) {
        String name = getPokemonName(pokemon);
        if (name == null || name.isBlank()) {
            return;
        }
        String cleanName = name.trim();
        int existingIndex = findPokemonIndex(cleanName);

        if (existingIndex >= 0) {
            pokemonNames[existingIndex] = cleanName;
            pokemons[existingIndex] = pokemon;
        } else if (numbPokemons < MAX_POKEMONS) {
            pokemonNames[numbPokemons] = cleanName;
            pokemons[numbPokemons] = pokemon;
            numbPokemons++;
        } else {
            System.out.println("Maximum pokemons reached (" + MAX_POKEMONS + ")");
        }
    }

    private static int findMoveIndex(String name) {
        for (int i = 0; i < numbMoves; i++) {
            if (moveNames[i] != null && moveNames[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static int findPokemonIndex(String name) {
        for (int i = 0; i < numbPokemons; i++) {
            if (pokemonNames[i] != null && pokemonNames[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static String getMoveName(Move move) {
        return move.getName();
    }

    private static String getPokemonName(Pokemon pokemon) {
        return pokemon.getName();
    }

    private static Move parseMoveLine(String line) {
        // TODO: parse a line from moves.txt and return a Move instance
        return null;
    }

    private static Pokemon parsePokemonLine(String line) {
        // Expected format example:
        // name;level;xp;hp,atk,def,spd;splice1,splice2;0,2,1
        String[] parts = line.split(";");
        if (parts.length < 6) {
            System.out.println("Skipping malformed pokemon line: " + line);
            return null;
        }

        String name = parts[0].trim();
        int level = Integer.parseInt(parts[1].trim());
        int xp = Integer.parseInt(parts[2].trim());
        String[] stats = parts[3].trim().isEmpty() ? new String[0] : parts[3].split(",");
        String[] splices = parts[4].trim().isEmpty() ? new String[0] : parts[4].split(",");

        int[] moveIndexes;
        if (parts[5].trim().isEmpty()) {
            moveIndexes = new int[0];
        } else {
            String[] idxParts = parts[5].split(",");
            moveIndexes = new int[idxParts.length];
            for (int i = 0; i < idxParts.length; i++) {
                moveIndexes[i] = Integer.parseInt(idxParts[i].trim());
            }
        }

        // TODO: replace with your Pokemon constructor storing `moveIndexes`
        return null;

    }

    public static Move getMove(int movePosition){
        return moveCatalog[movePosition].copy();
    }

    public double getBalance(){
        return bankBalance;
    }

    public static Pokemon(int pokemonPosition){
        return pokemons[pokemonPosition].copy();
    }

    public String[] getAvailableMoves(){
        return String[];
    }
    }

