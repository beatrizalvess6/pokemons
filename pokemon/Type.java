package pokemon;

import moves.DamageMove;

public abstract class Type {

    private final String name;
    // each Pokemon type will have a different list of the types of moves it can learn
    private final String[] validMoveTypes;

    protected Type(String name, String[] validMoveTypes) {
        this.name = name;
        this.validMoveTypes = validMoveTypes;
    }

    public String getName() {
        return name;
    }

    public String[] getValidMoveTypes() {
        return validMoveTypes;
    }

    public static Type[] allTypes() {
        return new Type[] {
                new Fire(), new Water(), new Ground(),
                new Grass(), new Rock()
        };
    }

    public boolean canHave(DamageMove move) {
        for (String moveType : validMoveTypes) {
            if (moveType.equalsIgnoreCase(move.getType())) {
                return true;
            }
        }return false;
    }
}
