package sistemamaquinascasino;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "jugador")
public class Jugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nombre;
    private double saldo;

    @OneToMany(mappedBy = "jugador")
    private List<Premio> premios;

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getSaldo() {
        return saldo;
    }
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public List<Premio> getPremios() {
        return premios;
    }
    public void setPremios(List<Premio> premios) {
        this.premios = premios;
    }
}
