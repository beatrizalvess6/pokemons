package moves;

import battle.BattleScreen;
import pokemon.Pokemon;

public class Fallback extends Move{
    // fallback appears when all of the user's moves have 0 PP
    int power;

    public Fallback(){
        super("Fallback", 1);
        this.power= 20;
    }

    public String getType(){
        return "";
    }

    public int calculateDamage(Pokemon user, Pokemon target){
        // damage = max(1, round(power x  (atk / def) x multiplier x (level +4)/25)
        // calculated the same way as damage move but without type multipliers

        double atk = user.getAtk();
        double def = target.getDef();
        double level = user.getLevel();

        if (user.getWeakenRounds() >0){ // weaken reduces the damage
            atk = atk * 0.5;
        }

        double damage = power * (atk / def) * ((level + 4.0) / 25.0);

        int rounded = (int) Math.floor(damage + 0.5); // rounds to the nearest int

        return Math.max(1, rounded); // damage is always at least 1
    }

    @Override
    public Move copy() {
        return new Fallback();
    }

    @Override
    public String apply(Pokemon user, Pokemon target){

        int damage = calculateDamage(user, target);
        int updatedHP = Math.max(0, target.getHP() - damage); // HP cant go below 0
        target.setHP(updatedHP);

        return user.getName() + " used Fallback, applying " +
        damage + " damage on " + target.getName() + ".";
    }

    @Override
    public void showEffect(BattleScreen screen, boolean fromUser){
        // animation of an attack move without type (yellow orb)
        screen.playAttackEffect(fromUser, getType());
    }
}
