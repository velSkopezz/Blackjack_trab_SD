package server;
 
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
 
import common.Constants;
import server.domain.Table;
import server.services.ClientHandler;

public class Server {
    public static void main(String[] args) throws IOException {
        ExecutorService pool = Executors.newCachedThreadPool();
        int nextId = 1;
    	
        Table[] tables = new Table[Constants.MAX_TABLES];
        for (int i = 0; i < tables.length; i++) {
            tables[i] = new Table(i + 1);
            new Thread(tables[i], "table-" + (i + 1)).start();
        }
 
        try (ServerSocket serverSocket = new ServerSocket(Constants.PORT)) {
            System.out.println("Servidor escuchando en el puerto " + Constants.PORT);
            while (true) {
                Socket socket = serverSocket.accept();
                pool.execute(new ClientHandler(nextId++, socket, tables));
            }
        }
    }
}