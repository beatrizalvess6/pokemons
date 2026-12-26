package moves;

import battle.BattleScreen;
import pokemon.Pokemon;

public class StatusMove extends Move{

    private final String statusEffect;

    public String getType(){
        return "";
    }

    public StatusMove(String name, int currentPP, String statusEffect){

        super(name, currentPP);
        this.statusEffect = statusEffect;
    }
    public String getStatusEffect() {
        return statusEffect;
    }

    @Override
    public String apply(Pokemon user, Pokemon target){

        if (hasPP()){
            currentPP = currentPP-1;
        } else {
            return user.getName() + " tried to use " + name + ", but has no PP left!";
        }

        if ("Weaken".equalsIgnoreCase(statusEffect)){
            StatusEffect.applyWeaken(target);
        } else if("Poison".equalsIgnoreCase(statusEffect)){
            StatusEffect.applyPoison(target);
        } else if("Paralysis".equalsIgnoreCase(statusEffect)){
            StatusEffect.applyParalysis(target);
        } else{
            return user.getName() + " tried to use " + name + ", but " + statusEffect + " is not a valid status effect.";
        }
        return user.getName() + " applies " + name + " on " + target.getName()
                + ". It has " + statusEffect + " for 3 rounds.";
    }

    @Override
    public Move copy() {
        return new StatusMove(this.name, this.currentPP, this.statusEffect);
    }

    @Override
    public void showEffect(BattleScreen screen, boolean fromUser){
        screen.playAttackEffect(fromUser, getType());
    }
}
