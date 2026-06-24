package sistemamaquinascasino;

import sistemamaquinascasino.services.JackpotService;
import sistemamaquinascasino.services.JuegoService;
import sistemamaquinascasino.services.JugadorService;

import javax.swing.SwingUtilities;
import java.util.List;

/**
 * Punto de entrada del sistema.
 *
 * En el primer arranque da de ALTA los cuatro juegos en la base mediante
 * JuegoService (tres slots con jackpot progresivo y un clasico sin jackpot).
 * En los arranques siguientes solo los LEE desde la base con getActivos().
 *
 * Los juegos se tratan de forma polimorfica como Juego: la vista invoca
 * jugar() sobre cada uno sin conocer su tipo concreto. El pozo compartido
 * (JackpotVivo) es transitorio, por eso se inyecta en memoria a los slots
 * despues de leerlos o crearlos.
 */
public class SistemaMaquinasCasino {

    public static void main(String[] args) {

        JuegoService juegoService = new JuegoService();
        JackpotService jackpotService = new JackpotService();
        JugadorService jugadorService = new JugadorService();

        // 1. Recuperar (o crear) el estado del pozo en SQLite (semilla 5000)
        Jackpot estado = jackpotService.crearSiNoExiste(5000.0);

        // 2. Pozo VIVO en memoria, inicializado con el valor guardado en la BD
        JackpotVivo jackpot = new JackpotVivo(
            estado.getValorSemilla(),
            estado.getValorActual()
        );

        // 3. Asegurar un jugador para el historial de premios
        Jugador jugador = jugadorService.findById(1);
        if (jugador == null) {
            jugador = jugadorService.create("Jugador", 1000.0);
        }

        // 4. ALTA o LECTURA de los juegos
        //    Si la base no tiene juegos activos, los damos de alta una vez;
        //    si ya existen, simplemente se leen.
        List<Juego> juegos = juegoService.getActivos();
        if (juegos.isEmpty()) {
            juegoService.create(new SlotJackpotProgresivo(
                "Mines", "Playtech", "Casino Central", 10, 1000, 0.02, 0.05));
            juegoService.create(new SlotJackpotProgresivo(
                "Mega Vault", "Gamomat", "Casino Central", 10, 1000, 0.02, 0.05));
            juegoService.create(new SlotJackpotProgresivo(
                "Stellar Thunder", "Stormcraft Studios", "Casino Central", 10, 1000, 0.02, 0.05));
            juegoService.create(new Clasico(
                "Clasico 777", "NeoGames", "Casino Central", 10, 1000));

            juegos = juegoService.getActivos(); // releer ya con su id asignado
        }

        // 5. Inyectar el pozo compartido (transitorio) a cada slot progresivo.
        //    El instanceof distingue el tipo concreto: otra muestra de polimorfismo.
        for (Juego juego : juegos) {
            if (juego instanceof SlotJackpotProgresivo slot) {
                slot.setJackpot(jackpot);
            }
        }

        final List<Juego> juegosFinal = juegos;
        final Jugador jugadorFinal = jugador;

        // 6. GUI + hilo en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            VistaCasino vista = new VistaCasino(
                juegosFinal, jackpot, jackpotService, estado.getId(), jugadorFinal);
            vista.setVisible(true);

            // Hilo AlimentadorPozo: hace crecer el pozo y lo refresca cada 1 s
            AlimentadorPozo alimentador =
                new AlimentadorPozo(jackpot, vista::actualizarPozo, 1.0);
            Thread hilo = new Thread(alimentador, "hilo-alimentador-pozo");
            hilo.setDaemon(true);
            hilo.start();
        });
    }
}
