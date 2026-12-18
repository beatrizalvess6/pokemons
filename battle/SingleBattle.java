package battle;
import external_memory.Storage;
import pokemon.Pokemon;
import static moves.StatusEffect.applyPoisonDamage;
import static moves.StatusEffect.isParalysed;

public abstract class SingleBattle extends Battle{
    private String last_message; // message that should be shown on the battle screen
    private Pokemon userPok; // pokemon the user will play as
    private Pokemon enemyPok; // pokemon played by the computer
    private Pokemon fastPok; // pokemon that goes first
    private Pokemon slowPok; // pokemon that goes second

    public SingleBattle(){
        super();
        this.last_message = ""; // when the battle starts there is no message
    }

    public abstract void pickPokemon();

    public void setUserPok(Pokemon userPok) {
        this.userPok = userPok;
    }

    public void setEnemyPok(Pokemon enemyPok){
        this.enemyPok = enemyPok;
    }

    public void startBattle(){
        this.last_message = "";
        clearPokemon(this.userPok);
        clearPokemon(this.enemyPok);
        battleRounds();
    }

    public void clearPokemon(Pokemon pok){
        pok.resetHP();
        pok.setPoisonRounds(0);
        pok.setParalysisRounds(0);
        pok.setWeakenRounds(0);
    }

    public void battleRounds(){
        super.nextRound();
        if (userPok.getSpd()>enemyPok.getSpd()){
            fastPok = userPok;
            slowPok = enemyPok;
        }
        else{
            fastPok = enemyPok;
            slowPok = userPok;
        };
        playTurn(fastPok);
        if(!isOver()) { // continue game if it is not over
            playTurn(slowPok);
            if (!isOver()) { // continue game if it is not over
                battleRounds();
            }
        }
        endBattle();
    }

    public void playTurn(Pokemon player){
        if (!isParalysed(player)) {
            //if(player==getUserPok()){
            //user picks move
            //else computer picks random move
            // set last message
        }
        // refresh battle screen
        if(isOver()){ return;}
        if(player.getPoisonRounds()>0){
            applyPoisonDamage(player);
        }
        player.decrementRounds();
        // refresh battle screen
    }

    public boolean isOver(){
        if(enemyPok.getHP()==0){
            // victory
            super.toggleFinish(); // battle is over
            super.toggleWin(); // user pokemon won
        }
        else if(userPok.getHP()==0){
            // loss
            super.toggleFinish(); // battle is over
            // win stays false
        }
        return super.isFinish();
    }

    public Pokemon getWinner(){
        // only makes sense if battle is over
        if(super.isWin()){ // user is the winner
            return userPok;
        }
        else return enemyPok; // user lost
    }

    public String endBattle(){
        if(super.isWin()){
            // aumentar dinheiro no banco se o user ganhou
            Storage.updateBalance(super.calculateMoney());
            userPok.updateXP(super.calculateXP());
            userPok.checkLevelUp();
        }
        return String.format("%s\n" + "The winner is %s.", getLast_message(), getWinner().getName());
    }

    public String getLast_message() {
        return last_message;
    }

    public Pokemon getUserPok() {
        return userPok;
    }

    public Pokemon getEnemyPok() {
        return enemyPok;
    }

    public String enemyMove(Pokemon player){
        // computer picks a random move
        // return last message
        return "";
    }
}