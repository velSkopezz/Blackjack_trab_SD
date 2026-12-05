package common;

import java.io.Serializable;

// Hago esto teniendo en cuenta que la serialización es poco segura

/**
 * Mensajes del servidor al cliente.
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Tipos de mensaje del servidor al cliente.
     * 
     * WELCOME: PlayerInfo con el saldo inicial
     * TABLE_LIST: ArrayList<TableInfo>
     * JOINED: TableInfo de la mesa a la que te has unido
     * BETTING_OPEN: Integer con los segundos para apostar
     * TURN: String con el nombre del jugador que decide
     * STATE: ArrayList<PlayerInfo> (el crupier va el último)
     * ROUND_RESULT: RoundResult
     * INFO / ERROR: String
     */
    public enum Event {
        WELCOME,
        TABLE_LIST,
        JOINED,
        BETTING_OPEN,
        TURN,
        STATE,
        ROUND_RESULT,
        INFO, ERROR;

    	private final int code = 100 + this.ordinal();
    	
        public int getCode() { return this.code; }
    }

    private final Event event;
    private final Serializable payload;

    /**
     * Encapsula en un mensaje el tipo de evento y su contenido.
     * 
     * @param event		desencadenante
     * @param payload	carga útil del mensaje
     */
    public Message(Event event, Serializable payload) {
        this.event = event;
        this.payload = payload;	// String implementa Serializable, también se puede enviar texto
    }

    public Message(Event event) {
        this(event, null);
    }

    public Event getEvent() {
        return event;
    }

    public Serializable getPayload() {
        return payload;
    }
}
