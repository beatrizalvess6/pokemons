package battle;

import java.util.Arrays;

import static external_memory.Storage.loadAllPokemons;

public class Random extends SingleBattle{
    public Random(){
        super();
    }

    public void pickPokemon(){
        System.out.print(Arrays.toString(loadAllPokemons()));
    }
}
