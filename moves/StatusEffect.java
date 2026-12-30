package moves;

import pokemon.Pokemon;

public class StatusEffect{
    // the fields describe what the effect does
    // the pokemon keeps the number of rounds left
    // one object can be shared by all moves

    private final String name;
    private final int index;            // position of this status in the pok's counters
    private final int damageDivisor;    // loses maxHP/divisor per round, for poison
    private final double skipChance;    // chance of skipping the turn, for paralysis
    private final double atkMultiplier; // for weaken

    // define the status effects
    public static final StatusEffect POISON = new StatusEffect("Poison", 0, 8, 0.0, 1.0);
    public static final StatusEffect PARALYSIS = new StatusEffect("Paralysis", 1, 0, 0.25, 1.0);
    public static final StatusEffect WEAKEN = new StatusEffect("Weaken", 2, 0, 0.0, 0.5);

    public static final StatusEffect[] ALL = {POISON, PARALYSIS, WEAKEN};

    private StatusEffect(String name, int index, int damageDivisor,
                         double skipChance, double atkMultiplier) {
        this.name = name;
        this.index = index;
        this.damageDivisor = damageDivisor;
        this.skipChance = skipChance;
        this.atkMultiplier = atkMultiplier;
    }

    // finds the status with the name written in the moves file
    public static StatusEffect fromName(String name) {
        for (int i = 0; i < ALL.length; i++) {
            if (ALL[i].name.equalsIgnoreCase(name)) {
                return ALL[i];
            }
        }
        throw new IllegalArgumentException("Unknown status effect: " + name);
    }

    public String getName() { return name; }

    public int getIndex() { return index; }

    public int getDamageDivisor() { return damageDivisor; }

    public double getSkipChance() { return skipChance; }

    public double getAtkMultiplier() { return atkMultiplier; }
    }



}
