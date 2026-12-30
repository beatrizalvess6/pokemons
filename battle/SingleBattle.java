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
    }

    public void clearPokemon(Pokemon pok){
        // make sure the pokemon is ready for a new battle
        pok.resetHP(); // full HP
        pok.loadMoves(); // moves have full PPs
        // set status rounds all to 0
        pok.clearStatuses();
    }

    public void battleRound(Move userMove){
        // a full round, both pokemons act once, the faster one first
        super.nextRound();

        boolean userFirst = userPok.getSpd()>enemyPok.getSpd(); // true if user is faster
        if(userPok.getSpd()==enemyPok.getSpd()){ // speed tie = random every turn
            userFirst = randomPok(userPok, enemyPok) == userPok;
        }
        Pokemon first = userFirst ? userPok : enemyPok;
        Pokemon second = userFirst ? enemyPok : userPok;

        turn(first, userMove);
        if(!isOver() && !screen.isClosed()){ // battle can end mid round
            turn(second, userMove);
        }

        if(screen.isClosed()) return; // user closed the window
        if(isOver()){
            screen.showResult(endBattle());
        }else screen.enableMoves(); // wait for the next click
    }

    private void turn(Pokemon player, Move userMove){
        // usermove is only used if the player is the user
        this.last_message="";
        Pokemon target=enemyPok; // define who is the target
        if(player==enemyPok) target = userPok;

        Move used = null; // last used move
        if(!player.skipsAction()){
            if(player==userPok){
                used = userMove;
                last_message = userMove.apply(player, target);
            }else{ // enemy picks random move
                last_message= enemyMove(player);
                used = lastEnemyMove;
            }
        }else{ // player is paralyzed
            last_message = player.getName() + " is paralysed. Turn skipped.";
        }
        // move animation
        if(used!=null) used.showEffect(screen, player==userPok);

        // refresh screen
        screen.refresh();
        screen.pause(2000); // 2 seconds tp read
        if(isOver() || screen.isClosed()) return;
        String statusMessage = player.takeStatusDamage();
        if(!statusMessage.isEmpty()){
            last_message = statusMessage;
        }
        player.decrementRounds(); // all statuses get 1 less round
        screen.refresh();
        screen.pause(2000);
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

        if (usable.isEmpty()) {  // no PP left in any move = fallback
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