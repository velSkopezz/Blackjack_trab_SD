package common;

/*
 * Catálogo disponible en cmdhelp.txt.
 */
public enum Command {
    LIST(1), JOIN(2), BET(3), HIT(4), STAND(5), SEND(6), LEAVE(7);

    private final int code;

    Command(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    /**
     * Proporciona el tipo de comando asociado al código.
     * 
     * @param code		comando
     * @return Command del código 
     */
    public static Command fromCode(int code) {
        for (Command c : values()) {
            if (c.code == code) {
                return c;
            }
        }
        throw new IllegalArgumentException("El código " + code + " no existe");
    }

    public static Command parse(String word) {
        for (Command c : values()) {
            if (c.name().equalsIgnoreCase(word)) {
                return c;
            }
        }
        return null;
    }
}
