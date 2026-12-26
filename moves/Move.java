package moves;

import battle.BattleScreen;
import pokemon.Pokemon;

public abstract class Move {

    String name;
    int currentPP;
    int maxPP;

    public abstract String getType();

    protected Move(String name, int maxPP){
        this.name = name;
        this.maxPP = maxPP;
        this.currentPP = maxPP;
    }

    public boolean hasPP(){
        if (currentPP >0){
            return true;
        } else{
            return false;
        }
    }

    public String getName() {
        return name;
    }

    public int getCurrentPP() {
        return currentPP;
    }

    public int getMaxPP(){ return maxPP;}

    public abstract Move copy();

    // abstract method apply, in each kind of Move the apply function will be different
    // returns a String, the message (??)
    public abstract String apply(Pokemon user, Pokemon target);

    public void showEffect(BattleScreen screen, boolean fromUser) {
    }
}
