package moves;

import pokemon.Type;

public class MultiplierTable {


    private static final String[] TYPES = {
            "fire", "water", "grass", "ground", "rock"
    };

    // rows are the move type of the move being applied
    // columns are the target creature type
    private static final double[][] MULTIPLIERS = {
            { 1.0, 0.5, 2.0, 0.5, 0.5 }, // fire
            { 2.0, 1.0, 0.5, 2.0, 2.0 }, // water
            { 0.5, 2.0, 1.0, 2.0, 0.5 }, // grass
            { 2.0, 0.5, 0.5, 1.0, 2.0 }, // ground
            { 2.0, 0.5, 2.0, 0.5, 1.0 }  // rock
    };

    private static final int FALLBACK = 1;


    public static double getMultiplier(String moveType, String targetType){
        // search move type in rows
        // target type in columns
        // return the corresponding multiplier in the table
        int row = -1;
        int col = -1;
        for (int i=0; i < TYPES.length; i++){

            // use equals because == on String checks if both objects point to the same memory place
            if (TYPES[i].equalsIgnoreCase(moveType)){
                row = i;
            }
        }

        for (int j=0; j<TYPES.length; j++){
            if (TYPES[j].equalsIgnoreCase(targetType)){
                col = j;
            }
        }

        // if any of the types don't exist return fallback
        if (row <0  || col<0){
            return FALLBACK;
        } else{
            return MULTIPLIERS[row][col];
        }
    }

    public static double[][] getMultipliers(){
        return MULTIPLIERS;
    }

    public static String[] getTypes(){
        return TYPES;
    }
}
