package sistemamaquinascasino;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

@Entity
@DiscriminatorValue("SLOT")
public class SlotJackpotProgresivo extends Juego implements AportaJackpot {

    // Probabilidad (0..1) de que una jugada gane el jackpot.
    private double probJackpot;

    // Porcentaje de cada apuesta que se deriva al pozo (ej. 0.05 = 5%).
    private double porcentajeAporte;

    /** Pozo compartido en memoria. No es columna de la BD. */
    @Transient
    private JackpotVivo jackpot;

    public SlotJackpotProgresivo() {
    }

    public SlotJackpotProgresivo(String nombre, String proveedor, String casino, double apuestaMin, double apuestaMax, double probJackpot, double porcentajeAporte) {
        super(nombre, proveedor, casino, apuestaMin, apuestaMax);
        this.probJackpot = probJackpot;
        this.porcentajeAporte = porcentajeAporte;
    }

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
