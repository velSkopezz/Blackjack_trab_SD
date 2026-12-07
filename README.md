# Mesas de Blackjack

El programa realiza acciones de acuerdo con ciertas constantes. Estas constantes se encuentran en una clase específica (`common/Constants.jar`).

El servidor tiene disponibles una serie de mesas para jugar al Blackjack de hasta 7 jugadores. Cuando hay algún jugador sentado en la mesa, esta espera cierto tiempo y luego obtiene, si existiera, la apuesta de los jugadores. En cuyo caso, se inicia una partida de Blackjack. 
\
Para mantener la coherencia de la sala, aunque el Blackjack sea un juego de todos contra el *croupier*, se les obliga a los jugadores a esperar puesto que el *croupier* toma de último las cartas y éste se trata internamente como un jugador más.

Respecto a los jugadores, tienen la opción de unirse a cualquiera de las mesas disponibles y, dentro de ellas, a apostar y jugar así como la oportunidad de mandar dinero a otros jugadores. Para visualizar los comandos que le permiten hacerlo, puede utilizar el comando `help` en la interfaz textual que le mostrará por pantalla el archivo que contiene la información de los comandos (`data/cmdhelp.txt`). No se puede doblar ni dividir.

## Sobre el proyecto

Es un proyecto para la asignatura Sistemas Distribuidos.

El proyecto sólo tiene interfaz en línea.

## Lanzamiento

No he proporcionado binarios para lanzar el proyecto. Para probarlo utiliza tu compilador:

- Servidor: `server/Server.jar`
- Cliente: `client/presentation/ConsoleUI.jar`

## Ideas futuras

Respecto a posibles ampliaciones en el futuro por interés personal:

- Interfaz gráfica
    
    La parte del cliente fue específicamente planeada para poder crear una interfaz gráfica fácilmente cuando tuviera tiempo.
  
- Opción para doblar y dividir

    Esta opción existe en el Blackjack original pero no está disponible en este programa.
  
- Comandos para comunicación entre clientes

    El sistema de mensajes (`common/Message.jar`, `ServerPlayer.send(String)` y `Table.broadcast(String)` principalmente) es bastante robusto y debería tomar muy poco tiempo crear los comandos `say` y `msg`.
