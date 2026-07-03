package sistemamaquinascasino;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "jackpot")
public class Jackpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private double valorActual;
    private double valorSemilla;
    private LocalDateTime fechaUltimoPremio;

    @ManyToOne
    private Juego juegoGanador;

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public double getValorActual() {
        return valorActual;
    }
    public void setValorActual(double valorActual) {
        this.valorActual = valorActual;
    }

    public double getValorSemilla() {
        return valorSemilla;
    }
    public void setValorSemilla(double valorSemilla) {
        this.valorSemilla = valorSemilla;
    }

    public LocalDateTime getFechaUltimoPremio() {
        return fechaUltimoPremio;
    }
    public void setFechaUltimoPremio(LocalDateTime f) {
        this.fechaUltimoPremio = f;
    }

    public Juego getJuegoGanador() {
        return juegoGanador;
    }
    public void setJuegoGanador(Juego juegoGanador) {
        this.juegoGanador = juegoGanador;
    }
}
