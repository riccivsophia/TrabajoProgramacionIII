package sistemamaquinascasino;

/**
 * Contrato que solo cumplen los juegos que aportan al pozo progresivo.
 *
 * Un juego Clasico NO implementa esta interfaz, porque no aporta al jackpot.
 * Solo SlotJackpotProgresivo la realiza. Esto aplica el principio de
 * segregacion de interfaces: ningun juego se ve obligado a implementar un
 * comportamiento que no le corresponde.
 */
public interface AportaJackpot {

    void aportarJackpot(double monto);
}
