package moves;

import pokemon.Pokemon;

public class StatusEffect{

    public static void applyWeaken(Pokemon target){

        // the logic of multiplying the atk by 0.5 is handled in damage calculations
        // there checks for the weaken rounds

        // set the weakenrounds to 3
        target.setWeakenRounds(3);

    }

    public static void applyPoison(Pokemon target){

        target.setPoisonRounds(3);
    }

    public static void applyPoisonDamage(Pokemon target){

        if(target.getPoisonRounds() >0){
            int currentHP = Math.max(target.getHP(),1);
            double damage = currentHP/8;

            int updatedHP = Math.max(0, target.getHP() - damage);
            target.setHP(updatedHP);
        }
    }

    public static void applyParalysis(Pokemon target){

        target.setParalysisRounds(3);
    }

    public static boolean isParalysed(Pokemon target){
        if (target.getParalysisRounds() >0){
            return Math.random() < 0.25;
        }
    }
}
