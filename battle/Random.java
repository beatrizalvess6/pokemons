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
        Pokemon[] all = Storage.loadAllPokemons();
        if (all.length < 2) { // this is checked in the start screen but just in case
            // not enough pokemons to pick two distinct ones
            return;
        }

        // java.util.Random instead of importing, bc this class is also called Random
        java.util.Random randNum = new java.util.Random();

        int first = randNum.nextInt(all.length);
        int second = randNum.nextInt(all.length);
        while(second==first){
            second = randNum.nextInt(all.length);
        }

        super.setUserPok(all[first]);
        super.setEnemyPok(all[second]);

        super.startBattle();
    }
}
