package moves;

import pokemon.Pokemon;

public class StatusEffect{

    public static void applyWeaken(Pokemon target){

        // the logic of multiplying the atk by 0.5 is handled in damage calculations
        // set the weaken rounds to 3
        target.setWeakenRounds(3);
    }

    public static void applyPoison(Pokemon target){
        target.setPoisonRounds(3);
    }

    public static String applyPoisonDamage(Pokemon target){
        // int division rounds down so it needs minimum 1 damage
        int damage = Math.max(1,target.getMaxHP()/8);

        int updatedHP = Math.max(0, target.getHP() - damage); // HP cant go below 0
        target.setHP(updatedHP);

        String message = target.getName() + " lost " + damage + " HP from poison.";
        return message;
    }

    public static void applyParalysis(Pokemon target){
        target.setParalysisRounds(3);
    }

    public static boolean isParalysed(Pokemon target) {
        // theres a 1 in 4 chance its turn will be skipped
        return target.getParalysisRounds() > 0 && Math.random() < 0.25;
    }



}
