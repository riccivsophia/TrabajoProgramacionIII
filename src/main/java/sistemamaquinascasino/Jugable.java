package sistemamaquinascasino;

public interface Jugable {
    ResultadoJugada jugar(double apuesta) throws ApuestaInvalidaException;
}
