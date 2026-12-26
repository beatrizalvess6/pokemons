package moves;

import battle.BattleScreen;
import pokemon.Pokemon;

public class Fallback extends Move{

    int power;

    public Fallback(){
        super("Fallback", 1);
        this.power= 60;
    }

    public String getType(){
        return "";
    }

    public int calculateDamage(Pokemon user, Pokemon target){
        // damage = max(1, round(power x  (atk / def) x multiplier x (level +4)/25)

        double atk = user.getAtk();
        double def = target.getDef();
        double level = user.getLevel();

        if (user.getWeakenRounds() >0){
            atk = atk *0.5;
        }

        double damage = power * (atk / def) * ((level + 4.0) / 25.0);

        int rounded = (int) Math.floor(damage + 0.5);

        return Math.max(1, rounded);
    }

    @Override
    public Move copy() {
        return new Fallback();
    }

    @Override
    public String apply(Pokemon user, Pokemon target){

        int damage = calculateDamage(user, target);
        int updatedHP = Math.max(0, target.getHP() - damage);
        target.setHP(updatedHP);

        return user.getName() + " used Fallback, applying " +
        damage + " damage on " + target.getName() + ".";
    }

    @Override
    public void showEffect(BattleScreen screen, boolean fromUser){
        screen.playAttackEffect(fromUser, getType());
    }
}
