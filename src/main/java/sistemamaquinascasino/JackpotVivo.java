package sistemamaquinascasino;

import java.time.LocalDateTime;

/**
 * Pozo compartido que corre EN MEMORIA.
 * Sus metodos son synchronized porque el hilo AlimentadorPozo lo lee
 * mientras la GUI lo modifica: hay acceso concurrente real.
 *
 * No es una entidad JPA. Su valor se persiste mediante JackpotService.
 */
public class JackpotVivo {

    private double valorActual;
    private final double valorSemilla;
    private LocalDateTime fechaUltimoPremio;

    public JackpotVivo(double valorSemilla, double valorInicial) {
        this.valorSemilla = valorSemilla;
        this.valorActual = valorInicial;
    }

    /** Suma monto al pozo. Lo llama el slot al recibir una apuesta. */
    public synchronized void incrementar(double monto) {
        this.valorActual += monto;
    }

    /** Entrega el pozo completo y lo reinicia a la semilla. */
    public synchronized double premiar() {
        double premio = this.valorActual;
        this.valorActual = this.valorSemilla;
        this.fechaUltimoPremio = LocalDateTime.now();
        return premio;
    }

    public synchronized double getValor() {
        return this.valorActual;
    }

    public double getValorSemilla() {
        return this.valorSemilla;
    }
}
