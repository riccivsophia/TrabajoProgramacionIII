package sistemamaquinascasino;

import jakarta.persistence.*;
import java.util.Random;

/**
 * Clase abstracta que reune los atributos y el comportamiento comun de todos
 * los juegos del casino. Es una entidad JPA persistida con estrategia de tabla
 * unica (SINGLE_TABLE): Clasico y SlotJackpotProgresivo se guardan en la misma
 * tabla "juego", diferenciados por la columna discriminadora "tipo".
 *
 * Realiza la interfaz Jugable y declara jugar() como ABSTRACTO, obligando a
 * cada subclase a definir su propia logica. Ese metodo abstracto, redefinido
 * en cada subclase, es el nucleo del polimorfismo del sistema.
 */
@Entity
@Table(name = "juego")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING)
public abstract class Juego implements Jugable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nombre;
    private String proveedor;
    private String casino;
    private double apuestaMin;
    private double apuestaMax;
    private boolean activo = true;

    /** Simbolo que se muestra en el rodillo cuando una jugada gana. */
    public static final String SIMBOLO_JACKPOT = "J";

    /** Simbolos posibles de cada rodillo, compartidos por todos los juegos. */
    protected static final String[] SIMBOLOS = {"7", "*", "$", "B", "K", "A", SIMBOLO_JACKPOT};

    /** Generador de azar disponible para la logica de jugar de cada subclase. */
    @Transient
    protected final Random random = new Random();

    /** Constructor vacio requerido por Hibernate para reconstruir la entidad. */
    protected Juego() {
    }

    /** Constructor con los atributos comunes a todos los juegos. */
    protected Juego(String nombre, String proveedor, String casino,
                    double apuestaMin, double apuestaMax) {
        this.nombre = nombre;
        this.proveedor = proveedor;
        this.casino = casino;
        this.apuestaMin = apuestaMin;
        this.apuestaMax = apuestaMax;
    }

    /**
     * Logica de la jugada. Cada subclase la implementa a su manera:
     * Clasico paga premios comunes sin tocar el pozo; SlotJackpotProgresivo
     * ademas aporta al pozo y puede entregar el jackpot.
     */
    @Override
    public abstract ResultadoJugada jugar(double apuesta) throws ApuestaInvalidaException;

    /** Valida que la apuesta este dentro de los limites del juego. */
    protected void validarApuesta(double apuesta) throws ApuestaInvalidaException {
        if (apuesta < apuestaMin || apuesta > apuestaMax) {
            throw new ApuestaInvalidaException(
                "La apuesta debe estar entre $" + apuestaMin + " y $" + apuestaMax);
        }
    }

    /** Gira un rodillo y devuelve un simbolo al azar. */
    protected String girarRodillo() {
        return SIMBOLOS[random.nextInt(SIMBOLOS.length)];
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public String getCasino() { return casino; }
    public void setCasino(String casino) { this.casino = casino; }

    public double getApuestaMin() { return apuestaMin; }
    public void setApuestaMin(double apuestaMin) { this.apuestaMin = apuestaMin; }

    public double getApuestaMax() { return apuestaMax; }
    public void setApuestaMax(double apuestaMax) { this.apuestaMax = apuestaMax; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "[" + id + "] " + nombre + " (" + proveedor + ")";
    }
}
