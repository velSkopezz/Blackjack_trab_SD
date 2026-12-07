package server.domain;
 
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import common.Card;
import common.Command;
import common.Constants;
import common.Hand;
import common.Message;
import common.Player;
import common.PlayerInfo;
import common.Result;
import common.RoundResult;
import common.RoundResult.Outcome;
import common.TableInfo;
 
public class Table implements Runnable {
    private final int id;
    private final Vector<ServerPlayer> players = new Vector<>();
 
    private static final String DEALER_NAME = "Crupier";
    private static final long POLL_MS = 500; // revisa 2 veces por segundo
 
    private final ExecutorService pool = Executors.newCachedThreadPool();
 
    /// solo hilo de la mesa
    private final Hand dealerHand = new Hand();
    private Deck deck;
    private List<ServerPlayer> round = new ArrayList<>();
    private boolean dealerHidden;
    ///
 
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
 
        // se bloquea siempre primero el de id menor para evitar bloqueos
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
 
    ///////////////////////////////////////////////////////////////////////////
    
    @Override
    public void run() {
        try {
            while (true) { // sigue a pesar de los errores
                try {
                    while (players.isEmpty()) {
                        Thread.sleep(POLL_MS);
                    }
                    playRound();
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        } catch (InterruptedException e) {
        	e.printStackTrace();
            pool.shutdown();
        }
    }

    /**
     * Ronda completa, delega en otros módulos.
     * 
     * @throws InterruptedException
     */
    private void playRound() throws InterruptedException {
        deck = new Deck();
        dealerHand.clear();
        dealerHidden = true;

        round = collectBets(seatedPlayers());
        if (round.isEmpty()) {
            broadcast(new Message(Message.Event.INFO, "Nadie ha apostado. Nueva ronda."));
        } else {		
		    deal();
		    if (!dealerHand.isBlackjack()) {
		        for (ServerPlayer p : round) {
		            playTurn(p);
		        }
		        playDealer();
		    }
		    settle();
        }

        Thread.sleep(3000);
    }

    /**
     * Almacena los jugadores que se encuentran dentro de la ronda.
     * 
     * @return jugadores en la ronda.
     */
    private List<ServerPlayer> seatedPlayers() {
        synchronized (players) {
            return new ArrayList<>(players);
        }
    }

    /**
     * Obtiene las apuestas de los jugadores.
     * 
     * Se delega a un hilo aparte.
     * 
     * @param seated	jugadores sentados en la mesa
     * @return			jugadores que han apostado
     * @throws InterruptedException
     */
    private List<ServerPlayer> collectBets(List<ServerPlayer> seated) throws InterruptedException {
        long deadline = System.currentTimeMillis() + Constants.BET_TIMEOUT_SECONDS * 1000L;

        List<ServerPlayer> bettors = new LinkedList<>();
        List<Future<Integer>> futures = new LinkedList<>();
        List<ServerPlayer> waiters = new LinkedList<>();
        for (ServerPlayer p : seated) {
            p.getHand().clear();
            p.setBet(0);
            if (p.getBalance() < 1 && !waiters.contains(p)) {
                p.setState(Player.State.WAITING);
                p.send(new Message(Message.Event.INFO, "No tienes saldo que apostar."));
                waiters.add(p);
                continue;
            }
            p.getBets().clear(); // se descartan apuestas antiguas
            p.setState(Player.State.BETTING);
            p.send(new Message(Message.Event.BETTING_OPEN, Constants.BET_TIMEOUT_SECONDS));
            bettors.add(p);
            futures.add(pool.submit(new Callable<Integer>() {
                	private ServerPlayer player;
                	
                    @Override
                    public Integer call() throws InterruptedException {
                    	this.player = p;
                    	// por si se sale de la mesa
                        while (this.player.getTable() == Table.this) {
                            long left = deadline - System.currentTimeMillis();
                            if (left <= 0) {
                                return null;
                            }
                            Integer amount = player.getBets().poll(Math.min(left, POLL_MS), TimeUnit.MILLISECONDS);
                            if (amount == null) {
                                continue;
                            }
                            if (amount >= 1 && player.take(amount)) {
                                return amount;
                            }
                            error(player, "No puedes apostar esa cantidad. Tu saldo es " + player.getBalance() + ".");
                        }
                        return null;
                    }
                }));
        }

        List<ServerPlayer> playing = new ArrayList<>();
        for (int i = 0; i < bettors.size(); i++) {
            ServerPlayer p = bettors.get(i);
            Integer bet = getResult(futures.get(i));
            if (bet == null) {
                p.setState(Player.State.WAITING);
                p.send(new Message(Message.Event.INFO, "El tiempo para apostar ya ha terminado."));
            } else {
                p.setBet(bet);
                p.setState(Player.State.PLAYING);
                playing.add(p);
            }
        }
        return playing;
    }

    /**
     * Reparte las cartas.
     */
    private void deal() {
        for (int pass = 0; pass < 2; pass++) {
            for (ServerPlayer p : round) {
                p.getHand().add(deck.deal());
                sendState();
            }
            dealerHand.add(deck.deal());
            sendState();
        }

        for (ServerPlayer p : round) {
            if (p.getHand().isBlackjack()) {
                p.setState(Player.State.BLACKJACK);
            }
        }
        if (dealerHand.isBlackjack()) {
            dealerHidden = false;
            broadcast(new Message(Message.Event.INFO, "El crupier tiene Blackjack: la ronda termina."));
        }
        sendState();
    }

    /**
     * Turno de cada jugador. Si el jugador pasa el timeout sin tomar una 
     * decisión se planta automáticamente.
     * 
     * Delega en otro hilo.
     * 
     * @param p		jugador
     * @throws InterruptedException
     */
    private void playTurn(ServerPlayer p) throws InterruptedException {
        if (p.getState() != Player.State.PLAYING) return;	// tiene blackjack
        	
        broadcast(new Message(Message.Event.TURN, p.getName()));
        // cancelar lo enviado antes
        p.getActions().clear(); 

        while (p.getState() == Player.State.PLAYING) {
            Command action = getResult(pool.submit(new Callable<Command>() {
            	private ServerPlayer player;
            	
                @Override
                public Command call() throws InterruptedException {
                	this.player = p;
                    long deadline = System.currentTimeMillis() + Constants.TURN_TIMEOUT_SECONDS * 1000L;
                    while (player.getTable() == Table.this) {
                        long left = deadline - System.currentTimeMillis();
                        if (left <= 0) {
                            return null;
                        }
                        Command action = player.getActions().poll(Math.min(left, POLL_MS), TimeUnit.MILLISECONDS);
                        if (action != null) {
                            return action;
                        }
                    }
                    return null;
                }
            }));
            if (action == Command.HIT) {
                p.getHand().add(deck.deal());
                if (p.getHand().isBust()) {
                    p.setState(Player.State.BUST);
                } else if (p.getHand().getValue() == 21) {
                    p.setState(Player.State.STANDING);
                }
            } else {
                if (action == null) {
                    p.send(new Message(Message.Event.INFO, "Tiempo agotado."));
                }
                p.setState(Player.State.STANDING);
            }
            sendState();
        }
    }

    /**
     * Bucle del crupier.
     * 
     * @throws InterruptedException
     */
    private void playDealer() throws InterruptedException {
        dealerHidden = false;
        sendState();

        boolean someoneStanding = false;
        for (ServerPlayer p : round) {
            if (p.getState() == Player.State.STANDING) {
                someoneStanding = true;
            }
        }
        while (someoneStanding && dealerHand.getValue() < 17) {
            Thread.sleep(700);
            dealerHand.add(deck.deal());
            sendState();
        }
    }

    /**
     * Calcula los resultados e informa a toda la mesa.
     */
    private void settle() {
        dealerHidden = false;
        int dealerValue = dealerHand.getValue();

        List<Result> results = new ArrayList<>();
        for (ServerPlayer p : round) {
            Hand hand = p.getHand();
            Outcome outcome;
            if (hand.isBust()) {
                outcome = Outcome.LOSE;
            } else if (hand.isBlackjack()) {
                outcome = dealerHand.isBlackjack() ? Outcome.PUSH : Outcome.BLACKJACK;
            } else if (dealerHand.isBlackjack()) {
                outcome = Outcome.LOSE;
            } else if (dealerHand.isBust() || hand.getValue() > dealerValue) {
                outcome = Outcome.WIN;
            } else if (hand.getValue() == dealerValue) {
                outcome = Outcome.PUSH;
            } else {
                outcome = Outcome.LOSE;
            }

            int bet = p.getBet();
            int change = outcome.payout(bet);
            p.add(bet + change);
            results.add(new Result(p.getName(), outcome, change));
            p.setBet(0);
            p.setState(Player.State.WAITING);
        }

        broadcast(new Message(Message.Event.ROUND_RESULT, new RoundResult(dealerHand, results)));
        sendState();
    }

    /**
     * Informa a los jugadores del estado de la mesa.
     */
    private void sendState() {
        ArrayList<PlayerInfo> infos = new ArrayList<>();
        for (ServerPlayer p : round) {
            infos.add(p.toInfo());
        }
        infos.add(dealerInfo());
        broadcast(new Message(Message.Event.STATE, infos));
    }

    /**
     * Obtiene la información del crupier y dispone la información en un 
     * formato serializable.
     * 
     * @return información del crupier
     */
    private PlayerInfo dealerInfo() {
        Hand shown = new Hand();
        List<Card> cards = dealerHand.getCards();
        for (int i = 0; i < cards.size(); i++) {
            if (!dealerHidden || i == 0) {
                shown.add(cards.get(i));
            }
        }
        return new PlayerInfo(DEALER_NAME, 0, 0, shown, Player.State.PLAYING);
    }

    // Para no escribir tantas veces la excepción
    // Este método está hecho con IA. no creo que sea mucho problema puesto que
    // solo sirve para ahorrarme unas líneas de código.
    private <T> T getResult(Future<T> future) throws InterruptedException {
        try {
            return future.get();
        } catch (ExecutionException e) {
        	e.printStackTrace();
            return null;
        }
    }
}