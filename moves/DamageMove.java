package moves;

import pokemon.Pokemon;

import static moves.MultiplierTable.getMultiplier;

public class DamageMove extends Move{

    String type;
    int power;

    protected DamageMove(String name, int currentPP, String type, int power){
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

        int updatedHP = target.getHP() - damage;
        target.setHP(updatedHP);

        return user.getName() + " used " + name + " on " + target.getName()
                + " for " + damage + " damage!";
    }

    public int calculateDamage(Pokemon user, Pokemon target){
        // damage = max(1, round(power x  (atk / def) x multiplier x (level +4)/25)

        double multiplier = MultiplierTable.getMultiplier(this.type, target.getType());

        double atk = user.getAtk();
        double def = user.getDef();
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


}
