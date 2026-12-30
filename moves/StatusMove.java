package moves;

import battle.BattleScreen;
import pokemon.Pokemon;

public class StatusMove extends Move{

    private final StatusEffect statusEffect;

    public String getType(){
        return "";
    }

    public StatusMove(String name, int currentPP, String statusEffect){
        super(name, currentPP);
        this.statusEffect = StatusEffect.fromName(statusEffect);
    }

    @Override
    public String apply(Pokemon user, Pokemon target){
        if (hasPP()){
            currentPP = currentPP-1;
        } else { // move needs PP to be applied
            return user.getName() + " tried to use " + name + ", but has no PP left!";
        }

        target.applyStatus(statusEffect);
        return user.getName() + " applies " + name + " on " + target.getName() +
                ". It has " + statusEffect.getName() + " for 3 rounds.";
    }

    @Override
    public Move copy() {
        return new StatusMove(this.name, this.currentPP, this.statusEffect.getName());
    }

    @Override
    public void showEffect(BattleScreen screen, boolean fromUser){
        // animated as an attack move without type (yellow orb)
        screen.playAttackEffect(fromUser, getType());
    }
}
