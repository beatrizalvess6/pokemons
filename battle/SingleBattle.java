package battle;
import external_memory.Storage;
import pokemon.Pokemon;

public abstract class SingleBattle extends Battle{
    private String last_message; // message that should be shown on the battle screen
    private Pokemon userPok; // pokemon the user will play as
    private Pokemon enemyPok; // pokemon played by the computer

    SingleBattle(Pokemon user_pok, Pokemon enemy_pok){
        super();
        this.last_message = ""; // when the battle starts there is no message
        this.userPok = user_pok;
        this.enemyPok = enemy_pok;
    }

    public abstract void pickPokemon();

    public void startBattle(){
        this.last_message = "";
        clearPokemon(this.userPok);
        clearPokemon(this.enemyPok);
    }

    public void clearPokemon(Pokemon pok){
        pok.HP = pok.maxHP;
        pok.poisonRounds = 0;
        pok.paralysisRounds = 0;
        pok.weakenRounds = 0;
    }

    public void battleRounds(){
        super.nextRound();
        if (userPok.Spd>enemyPok.Spd){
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

    }

    public boolean isOver(){
        if(enemyPok.HP==0){
            // victory
            super.toggleFinish(); // battle is over
            super.toggleWin(); // user pokemon won
        }
        else if(userPok.HP==0){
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

    public void endBattle(){
        if(super.isWin()){
            // aumentar dinheiro no banco
            Storage.updateBalance(super.calculateMoney());
        }
    }
}
