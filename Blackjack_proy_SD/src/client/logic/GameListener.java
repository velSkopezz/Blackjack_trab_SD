package client.logic;

import java.util.List;

import common.PlayerInfo;
import common.RoundResult;
import common.TableInfo;

// algún día quiero hacerle interfaz gráfica

/**
 * Contrato para las interfaces del jugador.
 */
public interface GameListener {

	/**
	 * Muestra un mensaje de bienvenida al juego.
	 * 
	 * @param me	jugador
	 */
    void onWelcome(PlayerInfo me);

    /**
     * Muestra las mesas disponibles.
     * 
     * @param tables
     */
    void onTableList(List<TableInfo> tables);

    /**
     * Muestra un mensaje de bienvenida a la mesa.
     * 
     * @param table
     */
    void onJoined(TableInfo table);

    /**
     * Muestra un mensaje indicando que la mesa está abierta a apuestas.
     * 
     * @param seconds	tiempo para apostar
     */
    void onBettingOpen(int seconds);

    /**
     * Muestra un mensaje indicando que es el turno del jugador.
     * 
     * @param playerName
     */
    void onTurn(String playerName);

    /**
     * Muestra el estado de la mesa.
     * 
     * @param players
     */
    void onState(List<PlayerInfo> players);

    /**
     * Muestra los resultados al finalizar una ronda.
     * 
     * @param result
     */
    void onRoundResult(RoundResult result);

    /**
     * Muestra un mensaje de información.
     * 
     * @param text	información
     */
    void onInfo(String text);

    /**
     * Muestra un mensaje de error.
     * 
     * @param text	error
     */
    void onError(String text);

    /**
     * Muestra por pantalla información en la desconexión.
     */
    void onDisconnected();
}
