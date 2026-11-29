package server;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import common.Constants;
import common.Message;
import common.TableInfo;

public class Table implements Runnable {
    private final int id;
    private final Vector<ServerPlayer> players = new Vector<>();

    public Table(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public TableInfo getInfo() {
        return new TableInfo(id, players.size(), Constants.MAX_PLAYERS_PER_TABLE);
    }

    /**
     * Asigna el jugador a la mesa. Un jugador no puede asignarse si la mesa
     * está llena.
     * 
     * @param player
     * @return {true} si se logra asignar; {false} de lo contrario
     */
    public boolean join(ServerPlayer player) {
        synchronized (players) {
            if (players.size() >= Constants.MAX_PLAYERS_PER_TABLE) {
                return false;
            }
            players.add(player);
            player.setTable(this);
            player.send(new Message(Message.Event.JOINED, getInfo()));
            broadcast(new Message(Message.Event.INFO, player.getName() + " se ha sentado en la mesa."));
            return true;
        }
    }
    
    /**
     * Saca al jugador de la mesa.
     * 
     * @param player
     */
    public void leave(ServerPlayer player) {
        synchronized (players) {
            if (players.remove(player)) {
                player.setTable(null);
                broadcast(new Message(Message.Event.INFO, player.getName() + " ha salido de la mesa."));
            }
        }
    }

    /**
     * Envía un mensaje a todos los jugadores de la mesa.
     * 
     * @param message	contenido a transmitir
     */
    public void broadcast(Message message) {
        synchronized (players) {
            for (ServerPlayer p : players) {
                p.send(message);
            }
        }
    }

    /**
     * Transfiere dinero de un jugador a otro jugador en la misma mesa.
     * 
     * El método trata de resolver el nombre del jugador receptor. Si no logra
     * encontrar la identidad por detectar múltiples identidades asociadas al 
     * nombre, se pide al emisor de la transferencia mayor especificidad.  
     * 
     * @param from		jugador que envía el dinero
     * @param toName	jugador que recibe el dinero
     * @param amount	dinero de la transferencia
     */
    public void transfer(ServerPlayer from, String toName, int amount) {
        List<ServerPlayer> matches = find(toName);
        if (matches.size() > 1) {
            error(from, "Hay varios jugadores con ese nombre. Utiliza el nombre con su identificador entre corchetes.");
            return;
        }
        ServerPlayer to = matches.isEmpty() ? null : matches.get(0);
        if (to == null || to == from) {
            error(from, "No se ha encontrado el jugador en la mesa.");
            return;
        }
        if (amount <= 0) {
            error(from, "La cantidad debe ser mayor que cero.");
            return;
        }

        // Se bloquea siempre primero el de id menor para evitar bloqueos.
        ServerPlayer first = from.getId() < to.getId() ? from : to;
        ServerPlayer second = (first == from) ? to : from;
        boolean done;
        synchronized (first) {
            synchronized (second) {
                done = from.getBalance() >= amount;
                if (done) {
                    from.add(-amount);
                    to.add(amount);
                }
            }
        }

        if (done) {
            from.send(new Message(Message.Event.INFO, "Has enviado " + amount + " a " + to.getName() + "."));
            to.send(new Message(Message.Event.INFO, from.getName() + " te ha enviado " + amount + "."));
        } else {
            error(from, "No tienes saldo suficiente.");
        }
    }

    /**
     * Busca el jugador con el nombre proporcionado.
     * 
     * Si no hubiese jugadores con el nombre completo con identificador, se 
     * incluyen en la búsqueda los nombres sin identificador.
     * 
     * En la mayoría de ocasiones deovlverá una lista de uno o ningún elemento.
     * 
     * @param name	del jugador
     * @return lista con los jugadores con el nombre
     */
    private List<ServerPlayer> find(String name) {
        List<ServerPlayer> found = new ArrayList<>();
        synchronized (players) {
            for (ServerPlayer p : players) {
                if (p.getName().equalsIgnoreCase(name)) {
                    found.add(p);
                    return found;
                }
            }
            for (ServerPlayer p : players) {
                if (p.getChosenName().equalsIgnoreCase(name)) {
                    found.add(p);
                }
            }
        }
        return found;
    }

    /**
     * Envía un mensaje de error. 
     * 
     * @param player	receptor
     * @param text		estado / frase de razón
     */
    private void error(ServerPlayer player, String text) {
        player.send(new Message(Message.Event.ERROR, text));
    }

    @Override
    public void run() {
        // TODO: bucle de la partida (apuestas, reparto, turnos y pagos).
    }
}
