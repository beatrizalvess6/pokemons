package battle;

public abstract class SingleBattle extends Battle{
    private String last_message; // message that should be shown on the battle screen
    private Pokemon user_pok; // pokemon the user will play as
    private Pokemon enemy_pok; // pokemon played by the computer

    SingleBattle(Pokemon user_pok, Pokemon enemy_pok){
        super();
        this.last_message = ""; // when the battle starts there is no message
        this.user_pok = user_pok;
        this.enemy_pok = enemy_pok;
    }

    public abstract void pickPokemon();

    public void startBattle(){
        this.last_message = "";
        clearPokemon(this.user_pok);
        clearPokemon(this.enemy_pok);
    }

    public void clearPokemon(Pokemon pok){
        pok.HP = pok.maxHP;
        pok.poisonRounds = 0;
        pok.paralysisRounds = 0;
        pok.weakenRounds = 0;
    }

}
