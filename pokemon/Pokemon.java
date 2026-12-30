package pokemon;

import external_memory.Storage;
import moves.Fallback;
import moves.Move;
import moves.StatusEffect;

public class Pokemon {

    String name;
    String type;
    int level;
    int XP;
    int HP;
    int maxHP;
    int HPGrowth;
    int Atk;
    int AtkGrowth;
    int Def;
    int DefGrowth;
    int Spd;
    int SpdGrowth;
    String[] Status;
    int[] statusRounds = new int[StatusEffect.ALL.length];
    int[] movesIdx;
    Move[] moves;
    Fallback fallback;


    public Pokemon(String name, int level, int XP, int HP, int maxHP, int HPGrowth,
                   int atk, int atkGrowth, int def, int defGrowth, int spd,
                   int spdGrowth, String[] status, int poisonRounds, int paralysisRounds,
                   int weakenRounds, int[] movesIdx, String type) {
        this.name = name;
        this.level = level;
        this.XP = XP;
        this.HP = HP;
        this.maxHP = maxHP;
        this.HPGrowth = HPGrowth;
        Atk = atk;
        AtkGrowth = atkGrowth;
        Def = def;
        DefGrowth = defGrowth;
        Spd = spd;
        SpdGrowth = spdGrowth;
        Status = status;
        statusRounds[StatusEffect.POISON.getIndex()] = poisonRounds;
        statusRounds[StatusEffect.PARALYSIS.getIndex()] = paralysisRounds;
        statusRounds[StatusEffect.WEAKEN.getIndex()] = weakenRounds;
        this.type = type;
        this.movesIdx = movesIdx;
        this.moves = new Move[movesIdx.length];
        this.fallback = new Fallback();
        loadMoves();
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getXP() {
        return XP;
    }

    public int getMaxHP() {
        // max HP changes with level and growth
        return maxHP + HPGrowth*level;
    }

    public int getHP() {
        // this is the current HP
        return HP;
    }

    public int getAtk() {
        return Atk + AtkGrowth*level;
    }

    public int getDef() {
        return Def + DefGrowth*level;
    }

    public int getSpd() {
        return Spd + SpdGrowth*level;
    }

    public int getStatusRounds(StatusEffect effect) {
        return statusRounds[effect.getIndex()];
    }

    public int getPoisonRounds() {
        return getStatusRounds(StatusEffect.POISON);
    }

    public int getParalysisRounds() {
        return getStatusRounds(StatusEffect.PARALYSIS);
    }

    public int getWeakenRounds() {
        return getStatusRounds(StatusEffect.WEAKEN);
    }

    public void setHP(int HP) {
        this.HP = HP;
    }

    public int[] getMovesIdx() {
        return movesIdx;
    }

    public Move[] getMoves(){ return moves;}

    public String getTypeName() {
        return type;
    }

    public static Type getType(String typeName){
        // used for getting valid move types this type of pokemon get learn
        if (typeName == null) return null;
        switch (typeName.trim().toLowerCase()) {
            case "fire":   return new Fire();
            case "water":  return new Water();
            case "grass":  return new Grass();
            case "ground": return new Ground();
            case "rock":   return new Rock();
            default:       return null;
        }
    }

    public void applyStatus(StatusEffect effect) {
        statusRounds[effect.getIndex()] = 3; // applying it again resets to 3
    }

    public void clearStatuses() {
        // clear all statuses at the start of a battle
        for (int i = 0; i < statusRounds.length; i++) {
            statusRounds[i] = 0;
        }
    }

    public void decrementRounds() {
        // all statuses lose 1 round
        for (int i = 0; i < statusRounds.length; i++) {
            statusRounds[i] = Math.max(0, statusRounds[i] - 1);
        }
    }

    public boolean skipsAction() {
        for (StatusEffect effect : StatusEffect.ALL) {
            // only paralysis gives a chance to skip
            if (getStatusRounds(effect) > 0 && Math.random() < effect.getSkipChance()) {
                return true;
            }
        }
        return false;
    }

    // applies the damage of the active statuses, returns "" if there is none
    public String takeStatusDamage() {
        String message = "";
        for (StatusEffect effect : StatusEffect.ALL) {
            if (getStatusRounds(effect) > 0 && effect.getDamageDivisor() > 0) {
                int damage = Math.max(1, getMaxHP() / effect.getDamageDivisor());
                HP = Math.max(0, HP - damage);
                message = name + " lost " + damage + " HP from "
                        + effect.getName().toLowerCase() + ".";
            }
        }
        return message;
    }

    public double getStatusAtkMultiplier() {
        // pokemon can have multiple weaken moves applied
        double multiplier = 1.0;
        for (StatusEffect effect : StatusEffect.ALL) {
            if (getStatusRounds(effect) > 0) {
                multiplier = multiplier * effect.getAtkMultiplier();
            }
        }
        return multiplier;
    }

    public void resetHP() {
        // to use at  the start of each battle, so HP starts at max
        this.HP = getMaxHP();
    }

    public void levelUp() {
        this.level += 1;
    }

    public void updateXP(int XP) {
        this.XP = this.XP+XP;
        checkLevelUp();
        Storage.savePokemon(this);
    }

    public void checkLevelUp(){
        while (this.XP >= 100 && this.level < 20) { // can level up multiple times
            levelUp();
            this.XP -= 100;
        }
        if(this.level==20) this.XP=0; // if the level is maxed out, XP is set to 0
    }

    public boolean checkFallback() {
        for (int i = 0; i < moves.length; i++) {
            if (getMoveObject(i).hasPP()) {
                return false; // at least one move still has PP
            }
        }
        return true; // every move is at 0 PP
    }

    public Move getFallback(){ return fallback;}

    public void loadMoves(){
        // initialize the pokemon's moves
        for (int i=0; i<movesIdx.length; i++){
            moves[i] = Storage.getMove(movesIdx[i]);
        }
    }

    public Move getMoveObject(int position){
        return moves[position];
    }

    public int findMoveIndex(String name) {
        for (int i = 0; i < moves.length; i++) {
            if (moves[i].getName() != null && moves[i].getName().equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1; // pokemon doesnt have this move
    }

    public String applyMove(int position, Pokemon target){
        return getMoveObject(position).apply(this, target);
    }

    public Pokemon copy(){
        return new Pokemon(this.name, this.level, this.XP, this.HP, this.maxHP, this.HPGrowth,
                this.Atk, this.AtkGrowth, this.Def, this.DefGrowth, this.Spd, this.SpdGrowth,
                this.Status, getPoisonRounds(), getParalysisRounds(), getWeakenRounds(),
                this.movesIdx, this.type);
    }

    public void addMove(int moveIndex) {
        int n = movesIdx.length;

        // new arrays with one extra position
        int[] newMovesIdx = new int[n + 1];
        Move[] newMoves = new Move[n + 1];

        // copy the moves it already knows
        for (int i = 0; i < n; i++) {
            newMovesIdx[i] = movesIdx[i];
            newMoves[i] = moves[i];
        }

        // put the new move in the last position
        newMovesIdx[n] = moveIndex;
        newMoves[n] = Storage.getMove(moveIndex);

        movesIdx = newMovesIdx;
        moves = newMoves;
    }
}
