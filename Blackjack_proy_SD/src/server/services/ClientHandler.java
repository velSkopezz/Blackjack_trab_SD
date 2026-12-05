package server.services;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;

import common.Command;
import common.Message;
import common.TableInfo;
import server.domain.ServerPlayer;
import server.domain.Table;

/**
 * Servicio directo para clientes: recepción de comandos.
 */
public class ClientHandler implements Runnable {
    private final int id;
    private final Socket socket;
    private final Table[] tables;

    public ClientHandler(int id, Socket socket, Table[] tables) {
        this.id = id;
        this.socket = socket;
        this.tables = tables;
    }

    @Override
    public void run() {
        ServerPlayer player = null;
        try (DataInputStream in = new DataInputStream(socket.getInputStream())) {
        	// obtener nombre
            player = new ServerPlayer(id, cleanName(in.readLine()), socket);
            player.send(new Message(Message.Event.WELCOME, player.toInfo()));
            sendTableList(player);
            
            // recepción de comandos
            while (true) {
                Command command = Command.fromCode(in.readInt());
                handle(command, in, player);
            }
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        } finally {
            if (player != null) {
                Table table = player.getTable();
                if (table != null) {
                    table.leave(player);
                }
                player.close();
            }
        }
    }

    /**
     * Trata cada posible comando y delega comportamiento en la mesa si lo
     * requiere. 
     * 
     * @param command	a manejar
     * @param in		stream del jugador
     * @param player	emisor del comando
     * @throws IOException
     */
    private void handle(Command command, DataInputStream in, ServerPlayer player) throws IOException {
    	final String notInTable = "No estás en una mesa."; 
    	final String alreadyInTable = "Ya estás en una mesa.";
    	final String noTable = "La mesa ya no existe.";
    	final String fullTable = "La mesa está llena.";
        Table table = player.getTable();
        int amount;
        int tableId;
        String toName;
        switch (command) {
            case LIST:
                sendTableList(player);
                break;
            case JOIN:
            	tableId = in.readInt();
                if (table != null) {
                    error(player, alreadyInTable);
                } else if (tableId < 1 || tableId > tables.length) {
                    error(player, noTable);
                } else if (!tables[tableId - 1].join(player)) {
                    error(player, fullTable);
                }
                break;
            case BET:
                amount = in.readInt();
                if (table == null) {
                    error(player, notInTable);
                } else {
                    player.getBets().offer(amount);
                }
                break;
            case HIT:
            case STAND:
                if (table == null) {
                    error(player, notInTable);
                } else {
                    player.getActions().offer(command);
                }
                break;
            case SEND:
            	toName = in.readLine();
                amount = in.readInt();
                if (table == null) {
                    error(player, notInTable);
                } else {
                    table.transfer(player, toName, amount);
                }
                break;
            case LEAVE:
                if (table == null) {
                    error(player, notInTable);
                } else {
                    table.leave(player);
                    sendTableList(player);
                }
                break;
            default:
            	error(player, "Operación no implementada.");
        }
    }

    /**
     * Toma un nombre y lo formatea eliminando espacios en blanco y corchetes.
     * 
     * @param raw	nombre a formatear
     * @return nombre formateado
     */
    private static String cleanName(String raw) {
        String name = raw.replaceAll("[\\s\\[\\]]", ""); // espacios en blanco y corchetes
        if (name.length() > 16) {
            name = name.substring(0, 16);
        }
        return name.isEmpty() ? "Player" : name;
    }

    /**
     * Envía al jugador la información de las mesas disponibles.
     * 
     * @param player	receptor
     */
    private void sendTableList(ServerPlayer player) {
        ArrayList<TableInfo> list = new ArrayList<>();
        for (Table t : tables) {
            list.add(t.getInfo());
        }
        player.send(new Message(Message.Event.TABLE_LIST, list));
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
}
