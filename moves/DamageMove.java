package moves;

import battle.BattleScreen;
import pokemon.Pokemon;

public class DamageMove extends Move{

    String type;
    int power;

    public DamageMove(String name, int currentPP, String type, int power){
        super(name, currentPP);
        this.type= type;
        this.power = power;
    }

    public String getType() {
        return type;
    }

    public int getPower() {
        return power;
    }

    @Override
    public String apply(Pokemon user, Pokemon target){
        if (hasPP()){
            currentPP = currentPP-1;

        }  else{ // move cant be used without PP
            return user.getName() + " tried to use " + name + ", but has no PP left!";
        }

        int damage = calculateDamage(user, target);

        target.setHP(Math.max(0, target.getHP() - damage)); // HP cannot go below 0
        if(user.getWeakenRounds() >0) // the message is different if the user is weakened
            return user.getName() + " is weakened. It used " + name + " on " +
                    target.getName() + " for " + damage + " damage!";
        return user.getName() + " used " + name + " on " + target.getName()
                + " for " + damage + " damage!";
    }

    public int calculateDamage(Pokemon user, Pokemon target){
        // damage = max(1, round(power x  (atk / def) x multiplier x (level +4)/25)

        double multiplier = MultiplierTable.getMultiplier(this.type, target.getTypeName());

        double atk = user.getAtk();
        double def = target.getDef();
        double level = user.getLevel();

        if (user.getWeakenRounds() >0){ // weaken lowers the damage from the attack
            atk = atk *0.5;
        }

        double damage = power * (atk / def) * multiplier * ((level + 4.0) / 25.0);

        int rounded = (int) Math.floor(damage + 0.5); // rounds to nearest integer

        return Math.max(1, rounded); // the damage is always at least 1
    }

    @Override
    public Move copy() {
        return new DamageMove(this.name, this.currentPP, this.type, this.power);
    }

    @Override
    public void showEffect(BattleScreen screen, boolean fromUser){
        // animation of an attack move, the color depends on the type
        screen.playAttackEffect(fromUser, getType());
    }
}
