package battle;
import external_memory.Storage;
import menu.StartScreen;
import moves.Move;
import pokemon.Pokemon;
import moves.StatusEffect;

public abstract class SingleBattle extends Battle{
    private String last_message; // message that should be shown on the battle screen
    private Pokemon userPok; // pokemon the user will play as
    private Pokemon enemyPok; // pokemon played by the computer
    private Pokemon fastPok; // pokemon that goes first
    private Pokemon slowPok; // pokemon that goes second
    private BattleScreen screen;

    public SingleBattle(){
        super();
        this.last_message = ""; // when the battle starts there is no message
    }

    public abstract void pickPokemon(StartScreen screen);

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
        screen = new BattleScreen(this);
        new Thread(this::battleRounds, "battle").start();
    }

    public void clearPokemon(Pokemon pok){
        pok.resetHP();
        pok.loadMoves();
        pok.setPoisonRounds(0);
        pok.setParalysisRounds(0);
        pok.setWeakenRounds(0);
    }

    public void battleRounds(){
        if(userPok.getSpd()>enemyPok.getSpd()){
            fastPok=userPok;
            slowPok=enemyPok;
        }
        else{
            fastPok=enemyPok;
            slowPok=userPok;
        }
        while(!isOver()){
            super.nextRound();
            playTurn(fastPok);
            if(!isOver()){ // game can end mid round
                playTurn(slowPok);
            }
        }
        screen.showResult(endBattle());
    }

    public void playTurn(Pokemon player){
        this.last_message="";
        Pokemon target = enemyPok;
        if(player==enemyPok){
            target = userPok;
        }
        if (!StatusEffect.isParalysed(player)) {
            if(player==userPok){
                Move m = screen.askMove();
                int move = Storage.findMoveIndex(m.getName());
                last_message=player.applyMove(move, target);
            }
            else {
                last_message = enemyMove(player);
            }
        }
        // refresh battle screen
        screen.refresh();
        screen.pause(1500); // 1.5 seconds
        if(isOver()) return;
        if(player.getPoisonRounds()>0)
            StatusEffect.applyPoisonDamage(player);
        player.decrementRounds();
        screen.refresh();
    }

    public boolean isOver(){
        if(!super.isFinish()){
            if(enemyPok.getHP()<=0){
                // victory
                super.toggleFinish(); // battle is over
                super.toggleWin(); // user pokemon won
            }
            else if(userPok.getHP()<=0){
                // loss
                super.toggleFinish(); // battle is over
                // win stays false
            }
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