package moves;

import battle.BattleScreen;
import pokemon.Pokemon;

import static moves.MultiplierTable.getMultiplier;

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

        }  else{
            return user.getName() + " tried to use " + name + ", but has no PP left!";
        }

        int damage = calculateDamage(user, target);

        target.setHP(Math.max(0, target.getHP() - damage));
        if(user.getWeakenRounds() >0)
            return user.getName() + " is weakened. It used " + name + " on " +
                    target.getName() + " for " + damage + " damage!";
        return user.getName() + " used " + name + " on " + target.getName()
                + " for " + damage + " damage!";
    }

    public int calculateDamage(Pokemon user, Pokemon target){
        // damage = max(1, round(power x  (atk / def) x multiplier x (level +4)/25)

        double multiplier = MultiplierTable.getMultiplier(this.type, target.getType());

        double atk = user.getAtk();
        double def = target.getDef();
        double level = user.getLevel();

        if (user.getWeakenRounds() >0){
            atk = atk *0.5;
        }

        double damage = power * (atk / def) * multiplier * ((level + 4.0) / 25.0);

        int rounded = (int) Math.floor(damage + 0.5);

        return Math.max(1, rounded);
    }

    @Override
    public Move copy() {
        return new DamageMove(this.name, this.currentPP, this.type, this.power);
    }

    @Override
    public void showEffect(BattleScreen screen, boolean fromUser){
        screen.playAttackEffect(fromUser, getType());
    }
}
