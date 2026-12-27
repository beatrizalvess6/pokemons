import external_memory.Storage;
import menu.*;

class PokemonGame {
    public static void main(String[] args){
        // initialize pokemons and moves
        Storage.initFromFile();
        // call the menu (main window)
        StartScreen screen = new StartScreen();
        screen.show();
    }
}
