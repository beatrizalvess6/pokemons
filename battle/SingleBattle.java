package battle;
import external_memory.Storage;
import menu.StartScreen;
import moves.*;
import pokemon.Pokemon;

public abstract class SingleBattle extends Battle{
    // extension of battle, 1v1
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
        pickPokemon(start); // pokemons that will fight are chosen
        if (userPok==null||enemyPok==null) return; // user closed the pokemon picker without choosing
        this.last_message = "";
        clearPokemon(this.userPok);
        clearPokemon(this.enemyPok);
        start.getFrame().setVisible(false);
        screen = new BattleScreen(this, start::show); // show() shows the menu again and refreshes the balance
        new Thread(this::battleRounds, "battle").start();
    }

    public void clearPokemon(Pokemon pok){
        // make sure the pokemon is ready for a new battle
        pok.resetHP(); // full HP
        pok.loadMoves(); // moves have full PPs
        // set status rounds all to 0
        pok.setPoisonRounds(0);
        pok.setParalysisRounds(0);
        pok.setWeakenRounds(0);
    }

    public void battleRounds(){
        // this method calls a whole battle, increases round battle every 2 turns, at the end shows the results
        screen.pause(1000);
        boolean sameSPD = false; // do the pokemons have the same speed

        // faster pokemon starts
        if(userPok.getSpd()>enemyPok.getSpd()){ // user is faster
            fastPok=userPok;
            slowPok=enemyPok;
        }
        else{ // enemy is faster
            fastPok=enemyPok;
            slowPok=userPok;
        }
        if(userPok.getSpd()==enemyPok.getSpd()){ // they have the same speed
            sameSPD = true;
        }
        while(!isOver() && !screen.isClosed()){
            super.nextRound();
            if(sameSPD){ // randomly set the pokemon that will start the round
                fastPok = randomPok(userPok, enemyPok);
                if(fastPok==userPok) slowPok=enemyPok;
                else slowPok = userPok;
            }
            playTurn(fastPok);
            if(!isOver() && !screen.isClosed()){ // game can end mid round
                playTurn(slowPok);
            }
        }
        if (screen.isClosed()) return; // if the user closes the window mid battle
        screen.showResult(endBattle());
    }

    public void playTurn(Pokemon player){
        // a single turn, either of the user pokemon or the enemy pokemon
        this.last_message="";
        Pokemon target = enemyPok;
        if(player==enemyPok){
            target = userPok;
        }
        Move used = null; // last move used
        if (!StatusEffect.isParalysed(player)) {
            if(player==userPok){ // user picks move
                Move m = screen.askMove();
                used = m;
                if (m.getName().equals("Fallback"))
                    last_message = m.apply(player, target);
                else{
                    int move = player.findMoveIndex(m.getName());
                    last_message=player.applyMove(move, target);
                }
            }
            else { // enemy picks move
                last_message = enemyMove(player);
                used = lastEnemyMove;
            }
        }
        else{ // pokemon is paralyzed
            last_message = player.getName() + " is paralysed. Turn skipped.";
        }
        // move animation
        if(used!=null) used.showEffect(screen, player == userPok);

        // refresh battle screen
        screen.refresh();
        screen.pause(2000); // 2 seconds
        if(isOver()) return;
        if(player.getPoisonRounds()>0) { // apply poison effect
            last_message = StatusEffect.applyPoisonDamage(player);
        }
        player.decrementRounds(); // all statuses get 1 less round left
        screen.refresh();
        screen.pause(2500);
    }

    public boolean isOver(){
        // check if the battle is over
        if(!super.isFinish()){
            if(enemyPok.getHP()<=0){ // enemy is dead
                // victory
                super.toggleFinish(); // battle is over
                super.toggleWin(); // user pokemon won
            }
            else if(userPok.getHP()<=0){ // user pokemon is dead
                // loss
                super.toggleFinish(); // battle is over
                // win stays false
            }
        }
        return super.isFinish();
    }

    public Pokemon getWinner(){
        // only makes sense if battle is over, return the winner
        if(super.isWin()){ // user is the winner
            return userPok;
        }
        else return enemyPok; // user lost
    }

    public String endBattle(){
        // shows results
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
        java.util.List<Integer> usable = new java.util.ArrayList<>();
        for (int i = 0; i < player.getMovesIdx().length; i++) {
            if (player.getMoveObject(i).getCurrentPP() > 0) usable.add(i); // put into an array all usable moves
        }

        if (usable.isEmpty()) {  // no PP left in any move -> fallback
            lastEnemyMove = player.getFallback();
            last_message = lastEnemyMove.apply(player, userPok);
            return last_message;
        }

        int rand = usable.get((int) (Math.random() * usable.size())); // pick random number from the length of the usable array
        lastEnemyMove = player.getMoveObject(rand);
        last_message = player.applyMove(rand, userPok);
        return last_message;
    }

    public Pokemon randomPok(Pokemon pok1, Pokemon pok2){
        // picks a random pokemon from the two, to decide who attacks who first in each round
        if(Math.random()<0.5) return pok1;
        return pok2;
    }
}