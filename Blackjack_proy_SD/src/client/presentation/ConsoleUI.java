package client.presentation;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import client.GameClient;
import client.logic.GameListener;
import client.service.Countdown;
import common.Command;
import common.Constants;
import common.PlayerInfo;
import common.Result;
import common.RoundResult;
import common.TableInfo;

/**
 * Interfaz de texto
 */
public class ConsoleUI implements GameListener {
	private final String HELPFILE_PATH = "/common/cmdhelp.txt";
	
    private final Scanner scanner = new Scanner(System.in);
    private GameClient client;
    private Countdown countdown;
    private List<PlayerInfo> lastState = new ArrayList<>();
    private volatile boolean connected;

    public static void main(String[] args) {
        new ConsoleUI().run();
    }

    private void run() {
        System.out.print("Servidor (Enter para localhost): ");
        String host = scanner.nextLine().trim();
        if (host.isEmpty()) {
            host = "localhost";
        }
        System.out.print("Tu nombre: ");
        String name = scanner.nextLine().trim();

        client = new GameClient(this, name);
        try {
            client.connect(host, Constants.PORT);
        } catch (IOException e) {
            System.out.println("No se ha podido conectar: " + e.getMessage());
            return;
        }
        connected = true;
        System.out.println("Escribe help para ver los comandos.");

        while (connected) {
            String line = scanner.nextLine().trim();
            if (!connected) {
                break;
            }
            if (!line.isEmpty()) {
                handleLine(line);
            }
        }
    }

    /**
     * Realiza la operación adecuada a partir de los comandos escritos desde la
     * interfaz textual.
     * 
     * @param line	escrito desde la interfaz de usuario
     */
    private void handleLine(String line) {
        String[] words = line.split("\\s+");
        try {
            if (words[0].equalsIgnoreCase("help")) {
                showHelp();
                return;
            }
            if (words[0].equalsIgnoreCase("quit")) {
                client.close();
                return;
            }
            Command command = Command.parse(words[0]);
            if (command == null) {
                System.out.println("Comando desconocido. Escribe help.");
                return;
            }
            switch (command) {
                case LIST:
                    client.list();
                    break;
                case JOIN:
                    client.join(Integer.parseInt(words[1]));
                    break;
                case BET:
                    client.bet(Integer.parseInt(words[1]));
                    break;
                case HIT:
                    client.hit();
                    break;
                case STAND:
                    client.stand();
                    break;
                case SEND:
                    client.send(words[1], Integer.parseInt(words[2]));
                    break;
                case LEAVE:
                    client.leave();
                    break;
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Uso incorrecto.");
        } catch (IOException e) {
            System.out.println("No se ha podido enviar: " + e.getMessage());
        }
    }

    /**
     * Imprime por pantalla el archivo que contiene las 
     */
    private void showHelp() {
        try (BufferedReader reader = new BufferedReader(new FileReader(HELPFILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("No se ha podido leer el archivo de ayuda.");
        }
        System.out.println("help (esta ayuda)");
        System.out.println("quit (salir)");
    }

    /**
     * Detiene la cuenta atrás. Esta cuenta atrás se utiliza para momentos de 
     * apuestas,
     */
    private void stopCountdown() {
        if (countdown != null) {
            countdown.stop();
        }
    }

    /**
     * Indica si el nombre del jugador corresponde a la propia instancia.
     * 
     * @param name	jugador
     * @return {@code true} si es el nombre de la propia instancia; {@code false} de lo contrario
     */
    private boolean isMe(String name) {
        return name.equals(client.getPlayer().getName());
    }

    // Avisos del cliente /////////////////////////////////////////////////////

    @Override
    public void onWelcome(PlayerInfo me) {
        System.out.println("Conectado como " + me.getName() + ". Saldo: " + me.getBalance());
    }

    @Override
    public void onTableList(List<TableInfo> tables) {
        System.out.println("Mesas disponibles:");
        for (TableInfo table : tables) {
            System.out.println("  " + table);
        }
        System.out.println("Únete con JOIN <id>.");
    }

    @Override
    public void onJoined(TableInfo table) {
        System.out.println("Te has sentado en la mesa " + table.getId() + ". Si hay una partida en curso, espera a que termine.");
    }

    @Override
    public void onBettingOpen(int seconds) {
        System.out.println("Apuestas abiertas: quedan " + seconds + " segundos. Usa BET <cantidad> (saldo: "
                + client.getPlayer().getBalance() + ").");
        stopCountdown();
        countdown = new Countdown(seconds);
        new Thread(countdown, "countdown").start();
    }

    @Override
    public void onTurn(String playerName) {
        System.out.println("--- Mesa ---");
        for (PlayerInfo p : lastState) {
            System.out.println("  " + p.getName() + ": " + p.getHand());
        }
        if (isMe(playerName)) {
            System.out.println("Tu turno: [HIT] para pedir carta o [STAND] para plantarte.");
        } else {
            System.out.println("Turno de " + playerName + ". Espera...");
        }
    }

    @Override
    public void onState(List<PlayerInfo> players) {
        stopCountdown();
        lastState = players;
        for (int i = 0; i < players.size(); i++) {
            PlayerInfo p = players.get(i);
            if (isMe(p.getName())) {
                System.out.println("Tus cartas: " + p.getHand() + "  | saldo: " + p.getBalance());
            } else if (i == players.size() - 1) {
                System.out.println("Crupier: " + p.getHand());
            }
        }
    }

    @Override
    public void onRoundResult(RoundResult result) {
        System.out.println("--- Resultado de la ronda ---");
        System.out.println("Crupier: " + result.getDealerHand());
        for (Result r : result.getResults()) {
            String change = (r.getAmount() > 0 ? "+" : "") + r.getAmount();
            System.out.println("  " + r.getPlayerName() + ": " + describe(r.getOutcome()) + " (" + change + ")");
        }
    }

    // recordar que toString devuelve la relación
    /**
     * Devuelve el nombre del resultado de la partida.
     * 
     * @param outcome	resultado
     * @return String con el resultado
     */
    private String describe(RoundResult.Outcome outcome) {
        switch (outcome) {
            case BLACKJACK:
                return "Blackjack";
            case WIN:
                return "gana";
            case PUSH:
                return "empata";
            default:
                return "pierde";
        }
    }

    @Override
    public void onInfo(String text) {
        System.out.println("[»] " + text);
    }

    @Override
    public void onError(String text) {
        System.out.println("[!] " + text);
    }

    @Override
    public void onDisconnected() {
        connected = false;
        stopCountdown();
        System.out.println("Conexión cerrada. Pulsa Enter para salir.");
    }
}
