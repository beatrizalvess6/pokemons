package moves;

import battle.BattleScreen;
import pokemon.Pokemon;

public class HealingMove extends Move{

    int healingPower;

    public HealingMove(String name, int currentPP, int healingPower){
        super(name, currentPP);
        this.healingPower = healingPower;
    }

    public String getType(){
        return "";
    }

    @Override
    public String apply(Pokemon user, Pokemon target){

        if (hasPP()){ // move needs PP higher than 0
            currentPP = currentPP-1;

        }  else{
            return user.getName() + " tried to use " + name + ", but has no PP left!";
        }

        int updatedHP = user.getHP() + healingPower;


        if (updatedHP >= user.getMaxHP()){ // HP cant go above max hp
            user.setHP(user.getMaxHP());
            return user.getName() + " restored its HP to its maximum.";
        } else{
            user.setHP(updatedHP);
            return user.getName() + " healed, their current HP is " + updatedHP + ".";
        }
    }

    @Override
    public Move copy() {
        return new HealingMove(this.name, this.currentPP, this.healingPower);
    }

    @Override
    public void showEffect(BattleScreen screen, boolean fromUser){
        // animation of a healing move (green sparks)
        screen.playHealingEffect(fromUser);
    }
}
