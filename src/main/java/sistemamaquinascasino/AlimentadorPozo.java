package sistemamaquinascasino;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;

/**
 * Hilo que hace crecer el pozo de forma automatica y refleja su valor en la
 * interfaz grafica en tiempo real. Implementa Runnable (no extiende Thread)
 * porque Java no admite herencia multiple de clases y se prefiere reservar la
 * herencia para el dominio: una clase puede adoptar el contrato Runnable
 * mediante implements aunque ya no pueda heredar de otra clase.
 *
 * Cada ciclo:
 *   1) incrementa el pozo en un monto base (jackpot progresivo "que sube solo"),
 *   2) lee el valor actualizado,
 *   3) delega el refresco visual al hilo de eventos de Swing con invokeLater.
 *
 * Corre en paralelo a las apuestas: mientras este hilo incrementa y lee el
 * pozo, la GUI puede estar llamando a incrementar() o premiar() sobre el mismo
 * objeto. Por eso esos metodos son synchronized en JackpotVivo: hay dos
 * escritores (este hilo y las apuestas) y un lector concurrentes.
 */
public class AlimentadorPozo implements Runnable {

    private final JackpotVivo jackpot;
    private final Consumer<Double> actualizarVista;
    private final double incrementoBase;
    private volatile boolean activo = true;

    public AlimentadorPozo(JackpotVivo jackpot, Consumer<Double> actualizarVista, double incrementoBase) {
        this.jackpot = jackpot;
        this.actualizarVista = actualizarVista;
        this.incrementoBase = incrementoBase;
    }

    @Override
    public void run() {
        while (activo) {
            try {
                // El pozo crece de forma automatica, independiente de las apuestas
                jackpot.incrementar(incrementoBase);
                double valor = jackpot.getValor();
                // Actualiza la etiqueta del pozo desde el hilo de eventos de Swing
                SwingUtilities.invokeLater(() -> actualizarVista.accept(valor));
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                activo = false;
            }
        }
    }

    public void detener() {
        this.activo = false;
    }
}
