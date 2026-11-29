package common;

import java.io.Serializable;

/**
 * Información de la mesa. Presentable al jugador para cuando busque mesa.
 */
public final class TableInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int players;
    private final int maxPlayers;

    public TableInfo(int id, int players, int maxPlayers) {
        this.id = id;
        this.players = players;
        this.maxPlayers = maxPlayers;
    }

    public int getId() {
        return id;
    }

    public int getPlayers() {
        return players;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    @Override
    public String toString() {
        return "Mesa " + id + ": " + players + "/" + maxPlayers;
    }
}
