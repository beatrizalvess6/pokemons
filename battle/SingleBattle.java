package battle;
import external_memory.Storage;
import menu.StartScreen;
import moves.*;
import pokemon.Pokemon;

public abstract class SingleBattle extends Battle{
    private String last_message; // message that should be shown on the battle screen
    private Move lastEnemyMove;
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

    public void startBattle(StartScreen start){
        pickPokemon(start);
        if (userPok==null||enemyPok==null) return; // user closed the pokemon picker without choosing
        this.last_message = "";
        clearPokemon(this.userPok);
        clearPokemon(this.enemyPok);
        start.getFrame().setVisible(false);
        screen = new BattleScreen(this, start::show); // show() shows the menu again and refreshes the balance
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
        screen.pause(1000);
        if(userPok.getSpd()>enemyPok.getSpd()){
            fastPok=userPok;
            slowPok=enemyPok;
        }
        else{
            fastPok=enemyPok;
            slowPok=userPok;
        }
        while(!isOver() && !screen.isClosed()){
            super.nextRound();
            playTurn(fastPok);
            if(!isOver() && !screen.isClosed()){ // game can end mid round
                playTurn(slowPok);
            }
        }
        if (screen.isClosed()) return; // if the user closes the window mid battle
        screen.showResult(endBattle());
    }

    public void playTurn(Pokemon player){
        this.last_message="";
        Pokemon target = enemyPok;
        if(player==enemyPok){
            target = userPok;
        }
        Move used = null;
        if (!StatusEffect.isParalysed(player)) {
            if(player==userPok){
                Move m = screen.askMove();
                used = m;
                if (m.getName().equals("Fallback"))
                    last_message = m.apply(player, target);
                else{
                    int move = player.findMoveIndex(m.getName());
                    last_message=player.applyMove(move, target);
                }
            }
            else {
                last_message = enemyMove(player);
                used = lastEnemyMove;
            }
        }
        else{
            last_message = player.getName() + " is paralysed. Turn skipped.";
        }
        // animation
        if (used instanceof DamageMove || used instanceof Fallback || used instanceof StatusMove) {
            screen.playAttackEffect(player == userPok, used.getType());
        }
        if(used instanceof HealingMove){
            screen.playHealingEffect(player == userPok);
        }
        // refresh battle screen
        screen.refresh();
        screen.pause(2000); // 2 seconds
        if(isOver()) return;
        if(player.getPoisonRounds()>0) {
            last_message = StatusEffect.applyPoisonDamage(player);
        }
        player.decrementRounds();
        screen.refresh();
        screen.pause(2500);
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
        if(!super.isWin()){
            return String.format("%s\n" + "The winner is %s.", getLast_message(), getWinner().getName());
        }
            // aumentar dinheiro no banco se o user ganhou
            Storage.updateBalance(super.calculateMoney());
            userPok.updateXP(super.calculateXP());
            return String.format("%s\n" + "The winner is %s, added %d XP.\n+%d pokecoins to bank.",
                    getLast_message(), getWinner().getName(), super.calculateXP(), super.calculateMoney());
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
        if(player.checkFallback()){
            lastEnemyMove = player.getFallback();
            return player.getFallback().apply(player, userPok);
        }
        int rand;
        do{
            rand = (int) (Math.random() * player.getMovesIdx().length);
        }while(player.getMoveObject(rand).getCurrentPP()==0);

        lastEnemyMove = player.getMoveObject(rand);
        last_message=player.applyMove(rand, userPok);
        // return last message
        return last_message;
    }
}