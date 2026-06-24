package sistemamaquinascasino;

/**
 * Contrato de comportamiento de todo juego del casino.
 * Define la unica operacion comun: jugar una apuesta y devolver el resultado.
 *
 * La clase abstracta Juego la realiza (implements) y obliga a cada subclase
 * concreta (Clasico, SlotJackpotProgresivo) a definir su propia logica de jugar.
 * Esto es lo que habilita el polimorfismo: el sistema trata a todos los juegos
 * como Jugable sin conocer su tipo concreto.
 */
public interface Jugable {

    ResultadoJugada jugar(double apuesta) throws ApuestaInvalidaException;
}
