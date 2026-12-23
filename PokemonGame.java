import external_memory.Storage;
import menu.StartScreen;

class PokemonGame {
    public static void main(String[] args){
        Storage.initFromFile();
        StartScreen screen = new StartScreen();
        screen.show();
    }
}
