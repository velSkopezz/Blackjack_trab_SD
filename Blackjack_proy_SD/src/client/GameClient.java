package client;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.PrintStream;
import java.io.Serializable;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;

import client.domain.ClientPlayer;
import client.domain.ServerReader;
import client.files.HistoryXml;
import client.logic.GameListener;
import common.Command;
import common.Message;
import common.PlayerInfo;
import common.Result;
import common.RoundResult;
import common.TableInfo;

public class GameClient implements AutoCloseable {
    private final GameListener listener;
    private final ClientPlayer me;
    private final HistoryXml history = new HistoryXml();

    private Socket socket;
    private DataOutputStream dos;  	// para subir datos
    private PrintStream ps;			// para subir texto

    private volatile TableInfo currentTable;
    private volatile String tableTime;

    public GameClient(GameListener listener, String name) {
        this.listener = listener;
        this.me = new ClientPlayer(name);
    }

    public ClientPlayer getPlayer() {
        return me;
    }

    /**
     * Crea una conexión con el servidor.
     * 
     * Para ello, primero crea la conexión con el socket, luego envía y el 
     * nombre y, finalmente, se crea la conexión para obtener los datos.
     * 
     * @param host
     * @param port
     * @throws IOException
     */
    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        dos = new DataOutputStream(socket.getOutputStream());
        ps = new PrintStream(socket.getOutputStream(), true, "ISO-8859-1"); // autoflush para que no dejarme los flushes como en el examen

        ps.println(me.getName());

        ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
        new Thread(new ServerReader(ois, this)).start();
    }

    // Mensajes al servidor ///////////////////////////////////////////////////

    /**
     * Responde al mensaje de mostrar las mesas.
     * 
     * @throws IOException
     */
    public synchronized void list() throws IOException {
        dos.writeInt(Command.LIST.getCode());
    }

    /**
     * Responde al comando de unirse a una mesa.
     * 
     * @param tableId	mesa a sentarse
     * @throws IOException
     */
    public synchronized void join(int tableId) throws IOException {
        dos.writeInt(Command.JOIN.getCode());
        dos.writeInt(tableId);
    }

    /**
     * Responde al comando de apostar.
     * 
     * @param amount	apuesta
     * @throws IOException
     */
    public synchronized void bet(int amount) throws IOException {
        dos.writeInt(Command.BET.getCode());
        dos.writeInt(amount);
    }

    /**
     * Responde al comando de pedir.
     * 
     * @throws IOException
     */
    public synchronized void hit() throws IOException {
        dos.writeInt(Command.HIT.getCode());
    }

    /**
     * Responde al comando de plantarse.
     * 
     * @throws IOException
     */
    public synchronized void stand() throws IOException {
        dos.writeInt(Command.STAND.getCode());
    }

    /**
     * Responde al comando de envío de dinero.
     * 
     * @param playerName	receptor del dinero
     * @param amount		cantidad de dinero
     * @throws IOException
     */
    public synchronized void send(String playerName, int amount) throws IOException {
        dos.writeInt(Command.SEND.getCode());
        ps.println(playerName);
        dos.writeInt(amount);
    }

    /**
     * Responde al comando de salida.
     * 
     * @throws IOException
     */
    public synchronized void leave() throws IOException {
        currentTable = null;
        dos.writeInt(Command.LEAVE.getCode());
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Mensajes del servidor //////////////////////////////////////////////////

    /**
     * Hanlder para mensajes del servidor.
     * 
     * @param message
     */
    public void handle(Message message) {
        Serializable payload = message.getPayload();
        switch (message.getEvent()) {
            case WELCOME: {
                PlayerInfo info = (PlayerInfo) payload;
                me.update(info);
                listener.onWelcome(info);
                break;
            }
            case TABLE_LIST:
                listener.onTableList((List<TableInfo>) payload);
                break;
            case JOINED: {
                currentTable = (TableInfo) payload;
                tableTime = LocalDateTime.now().withNano(0).toString();
                listener.onJoined(currentTable);
                break;
            }
            case BETTING_OPEN:
                listener.onBettingOpen((Integer) payload);
                break;
            case TURN:
                listener.onTurn((String) payload);
                break;
            case STATE: {
                List<PlayerInfo> players = (List<PlayerInfo>) payload;
                for (PlayerInfo info : players) {
                    if (info.getName().equals(me.getName())) {
                        me.update(info);
                    }
                }
                listener.onState(players);
                break;
            }
            case ROUND_RESULT: {
                RoundResult result = (RoundResult) payload;
                saveMyResult(result);
                listener.onRoundResult(result);
                break;
            }
            case INFO:
                listener.onInfo((String) payload);
                break;
            case ERROR:
                listener.onError((String) payload);
                break;
        }
    }

    /**
     * Almacena en el XML los resultados.
     * 
     * @param result
     */
    private void saveMyResult(RoundResult result) {
        TableInfo table = currentTable;
        if (table == null) {
            return;
        }
        for (Result r : result.getResults()) {
            if (r.getPlayerName().equals(me.getName())) {
                history.addRound(String.valueOf(table.getId()), tableTime, r.getOutcome(), r.getAmount());
            }
        }
    }

    public void connectionLost() {
        listener.onDisconnected();
    }
}
