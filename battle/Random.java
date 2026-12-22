package battle;

import java.util.Arrays;
import external_memory.Storage;

public class Random extends SingleBattle{
    public Random(){
        super();
    }

    public void pickPokemon(){
        System.out.print(Arrays.toString(Storage.loadAllPokemons()));
    }
}
