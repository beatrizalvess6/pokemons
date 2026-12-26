package battle;

public abstract class Battle {
    private int round; // how many rounds in the battle are we
    private boolean finish; // has the battle ended
    private boolean win; // did the user's pokemon win the battle

    public Battle(){
        this.round = 0; // round becomes 1 when the battle starts
        this.finish = false; // battle cannot start and be finished
        this.win = false; // battle cannot start and have a winner
    }

    public int calculateXP(){
        /**
         * This method calculates the XP the user's pokemon will receive
         * if they win the battle, based on its length.
         * This amount is always at least 50, and increases 5XP
         * per round that was fought.
         */
        return this.round*20;//return 50+this.round*5;
    }

    public int calculateMoney(){
        /**
         * This method calculates the money that will be added to the bank
         * if the user's pokemon wins the battle, based on its length.
         * This amount is always at least 50, and increases 10
         * pokecoins per round that was fought
         */
        return 50+this.round*10;
    }

    public int getRound() {
        return round;
    }

    public void nextRound() {
        // increments round number
        this.round = round+1;
    }

    public boolean isFinish() {
        return finish;
    }

    public void toggleFinish() {
        // finish only ever needs to go from false to true (you can't undo a finished battle)
        this.finish = true;
    }

    public boolean isWin() {
        return win;
    }

    public void toggleWin() {
        // win only ever needs to go from false to true (you can't undo a win)
        this.win = true;
    }
}
