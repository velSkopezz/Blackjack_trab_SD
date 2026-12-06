package client.domain;

import java.io.IOException;
import java.io.ObjectInputStream;

import client.GameClient;
import common.Message;

/**
 * Hilo para leer del servidor.
 */
public class ServerReader implements Runnable {
    private final ObjectInputStream in;
    private final GameClient client;

    public ServerReader(ObjectInputStream in, GameClient client) {
        this.in = in;
        this.client = client;
    }

    /**
     * El hilo lee todo el tiempo y se lo pasa al GameClient.
     */
    @Override
    public void run() {
        try {
            while (true) {
            	// Se aprovecha que los métodos read son bloqueantes para poder meterlos en un while true sin quemar núcleos. 
                Message message = (Message) in.readObject();
                client.handle(message);
            }
        } catch (IOException | ClassNotFoundException e) {
            client.connectionLost();
        }
    }
}
