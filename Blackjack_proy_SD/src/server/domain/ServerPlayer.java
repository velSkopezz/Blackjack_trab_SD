
package server.domain;
 
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
 
import common.Command;
import common.Constants;
import common.Hand;
import common.Message;
import common.Player;
import common.PlayerInfo;
 
/**
 * Jugador desde el punto de vista del servidor. Incluye métodos para 
 * comunicarse con el Socket.
 */
public class ServerPlayer implements Player, AutoCloseable {
    private final int id;
    private final String chosenName;
    private final String name;
    private final Socket socket;
    private final ObjectOutputStream out;
    // lock para usar en bloques synchronized
    private final Object sendLock = new Object();
 
    private int balance = Constants.INITIAL_BALANCE;
    private int bet;
    private final Hand hand = new Hand();
    private State state = State.WAITING;
    private volatile Table table;
 
    private final int BLOCKINGQUEUE_SIZE = 256;
    private final BlockingQueue<Integer> bets = new ArrayBlockingQueue<>(BLOCKINGQUEUE_SIZE);
    private final BlockingQueue<Command> actions = new ArrayBlockingQueue<>(BLOCKINGQUEUE_SIZE);
 
    /**
     * Crea el nombre efectivo del servidor.
     * 
     * El nombre efectivo del servidor es la unión del nombre anteriormente 
     * filtrado con un identificador temporal asociado.
     * 
     * @param id			identificado temporal
     * @param chosenName	nombre proporcionado por el usuario
     * @param socket		conexión con el usuario
     * @throws IOException
     */
    public ServerPlayer(int id, String chosenName, Socket socket) throws IOException {
        this.id = id;
        this.chosenName = chosenName;
        this.name = chosenName + "[" + id + "]";
        this.socket = socket;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
    }
 
    public int getId() {
        return id;
    }
 
    /**
     * Proporciona el nombre efectivo que permite identificar al jugador.
     * 
     * @return nombre efectivo
     */
    @Override
    public String getName() {
        return name;
    }
 
    /**
     * Proporciona el nombre del jugador.
     * 
     * Este nombre no puede identificar a los jugadores puesto que puede
     * puede repetirse en la misma mesa.
     * 
     * @return nombre
     */
    public String getChosenName() {
        return chosenName;
    }
 
    @Override
    public synchronized int getBalance() {
        return balance;
    }
 
    /**
     * Añade dinero al jugador.
     * 
     * @param amount
     */
    public synchronized void add(int amount) {
        balance += amount;
    }
 
    /**
     * Resta el dinero del jugador.
     * 
     * @param amount
     * @return {true} si puede quitarlo; {false} de lo contrario
     */
    public synchronized boolean take(int amount) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        return true;
    }
 
    public int getBet() {
        return bet;
    }
 
    public void setBet(int bet) {
        this.bet = bet;
    }
 
    @Override
    public Hand getHand() {
        return hand;
    }
 
    @Override
    public State getState() {
        return state;
    }
 
    public void setState(State state) {
        this.state = state;
    }
 
    public Table getTable() {
        return table;
    }
 
    public void setTable(Table table) {
        this.table = table;
    }
 
    public BlockingQueue<Integer> getBets() {
        return bets;
    }
 
    public BlockingQueue<Command> getActions() {
        return actions;
    }
 
    public PlayerInfo toInfo() {
        return new PlayerInfo(name, getBalance(), bet, hand, state);
    }
 
    /**
     * Envía un mensaje al cliente de forma segura.
     * 
     * @param message
     */
    public void send(Message message) {
        synchronized (sendLock) {
            try {
                out.writeObject(message); // !
                out.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
 
    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}