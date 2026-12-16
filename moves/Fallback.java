package moves;

import pokemon.Pokemon;

public class Fallback extends Move{

    int power;

    protected Fallback(String name, int currentPP, int power){
        super(name, currentPP);
        this.power= power;
    }

    public static void checkFallback(Pokemon user){
        user.checkFallback();
    }

    public int calculateDamage(Pokemon user, Pokemon target){
        // damage = max(1, round(power x  (atk / def) x multiplier x (level +4)/25)

        double atk = user.getAtk();
        double def = user.getDef();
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
        return null;
    }

    @Override
    public String apply(Pokemon user, Pokemon target){

        int damage = calculateDamage(user, target);
        int updatedHP = Math.max(0, target.getHP() - damage);
        target.setHP(updatedHP);

        return user.getName() + " used Fallback";
    }
}
