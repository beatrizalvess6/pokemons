package battle;

import java.util.Arrays;
import external_memory.Storage;
import menu.StartScreen;
import pokemon.Pokemon;

public class Random extends SingleBattle{
    public Random(){
        super();
    }

    public void pickPokemon(StartScreen screen){
        Pokemon[] allPoks = Storage.loadAllPokemons();

        // java.util.Random instead of importing, bc this class is also called Random
        java.util.Random randNum = new java.util.Random();

        int first = randNum.nextInt(allPoks.length);
        int second = randNum.nextInt(allPoks.length);
        while(second==first){
            second = randNum.nextInt(allPoks.length);
        }

        super.setUserPok(allPoks[first]);
        super.setEnemyPok(allPoks[second]);
    }
}
