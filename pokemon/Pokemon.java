package pokemon;

import external_memory.Storage;
import moves.Fallback;
import moves.Move;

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
    int poisonRounds;
    int paralysisRounds;
    int weakenRounds;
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
        this.poisonRounds = poisonRounds;
        this.paralysisRounds = paralysisRounds;
        this.weakenRounds = weakenRounds;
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

    public String[] getStatus() {
        // not used, i think
        // but in case it is needed to check the active status effects later
        // maybe so it appears the icons on the screen, of the ones that are active
        return Status;
    }

    public int getPoisonRounds() {
        return poisonRounds;
    }

    public int getParalysisRounds() {
        return paralysisRounds;
    }

    public int getWeakenRounds() {
        return weakenRounds;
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

    public void setPoisonRounds(int poisonRounds) {
        this.poisonRounds = poisonRounds;
    }

    public void setParalysisRounds(int paralysisRounds) {
        this.paralysisRounds = paralysisRounds;
    }

    public void setWeakenRounds(int weakenRounds) {
        this.weakenRounds = weakenRounds;
    }

    public void decrementRounds(){
        this.poisonRounds = Math.max(0, this.poisonRounds-1);
        this.paralysisRounds = Math.max(0, this.paralysisRounds -1);
        this.weakenRounds = Math.max(0, this.weakenRounds - 1);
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
                this.Status, this.poisonRounds, this.paralysisRounds, this.weakenRounds,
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
