package sistemamaquinascasino;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

/**
 * Tragamoneda con jackpot progresivo. Hereda de Juego y ademas realiza la
 * interfaz AportaJackpot, porque a diferencia de un juego Clasico SI aporta
 * al pozo compartido y puede ganarlo.
 *
 * Reglas de jugar():
 *   - Siempre aporta un porcentaje de la apuesta al pozo (gane o no).
 *   - Con probabilidad probJackpot, la jugada gana el JACKPOT: el pozo se
 *     entrega completo y se reinicia a la semilla.
 *   - Si no toca el jackpot, hay premio comun si los tres rodillos coinciden.
 *
 * El pozo compartido (JackpotVivo) se inyecta en memoria y es @Transient:
 * NO se persiste como parte de la entidad. Las tres tragamonedas referencian
 * la MISMA instancia para que el jackpot sea realmente compartido.
 */
@Entity
@DiscriminatorValue("SLOT")
public class SlotJackpotProgresivo extends Juego implements AportaJackpot {

    /** Probabilidad (0..1) de que una jugada gane el jackpot. */
    private double probJackpot;

    /** Porcentaje de cada apuesta que se deriva al pozo (ej. 0.05 = 5%). */
    private double porcentajeAporte;

    /** Pozo compartido en memoria. No es columna de la BD. */
    @Transient
    private JackpotVivo jackpot;

    /** Constructor vacio requerido por Hibernate. */
    public SlotJackpotProgresivo() {
    }

    /** Constructor con los datos del juego mas los parametros del slot. */
    public SlotJackpotProgresivo(String nombre, String proveedor, String casino,
                                 double apuestaMin, double apuestaMax,
                                 double probJackpot, double porcentajeAporte) {
        super(nombre, proveedor, casino, apuestaMin, apuestaMax);
        this.probJackpot = probJackpot;
        this.porcentajeAporte = porcentajeAporte;
    }

    /**
     * Aporta al pozo, luego sortea el jackpot segun probJackpot. Si toca,
     * entrega el pozo completo; si no, evalua un premio comun por rodillos.
     */
    @Override
    public ResultadoJugada jugar(double apuesta) throws ApuestaInvalidaException {
        validarApuesta(apuesta);
        // Aporte al pozo compartido (ocurre siempre, gane o no la jugada)
        aportarJackpot(apuesta * porcentajeAporte);
        // Sorteo del jackpot segun su probabilidad
        if (random.nextDouble() < probJackpot) {
            double premio = jackpot.premiar();
            // Tres simbolos de jackpot para mostrar visualmente el premio mayor
            return new ResultadoJugada(true, premio, true,
                    SIMBOLO_JACKPOT, SIMBOLO_JACKPOT, SIMBOLO_JACKPOT);
        }

        // Premio comun: tres rodillos iguales
        String r1 = girarRodillo();
        String r2 = girarRodillo();
        String r3 = girarRodillo();
        if (r1.equals(r2) && r2.equals(r3)) {
            return new ResultadoJugada(true, apuesta * 3, false, r1, r2, r3);
        }

        return new ResultadoJugada(false, 0, false, r1, r2, r3);
    }

    /** Deriva el monto indicado al pozo compartido. */
    @Override
    public void aportarJackpot(double monto) {
        if (jackpot != null) {
            jackpot.incrementar(monto);
        }
    }

    public double getProbJackpot() {
        return probJackpot;
    }
    public void setProbJackpot(double probJackpot) {
        this.probJackpot = probJackpot;
    }

    public double getPorcentajeAporte() {
        return porcentajeAporte;
    }
    public void setPorcentajeAporte(double porcentajeAporte) {
        this.porcentajeAporte = porcentajeAporte;
    }

    public JackpotVivo getJackpot() {
        return jackpot;
    }
    public void setJackpot(JackpotVivo jackpot) {
        this.jackpot = jackpot;
    }
}
