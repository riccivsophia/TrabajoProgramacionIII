package sistemamaquinascasino;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 Juego clasico SIN jackpot progresivo. Hereda de Juego e implementa jugar()
 con su propia logica: gira tres rodillos y, si los tres coinciden, paga la
 apuesta multiplicada por tres. NO aporta al pozo ni puede ganarlo, por eso
 NO implementa la interfaz AportaJackpot.

 Funciona igual que un slot a la hora de jugar (misma firma, mismo tipo de
 retorno) pero con un comportamiento distinto: esa es la demostracion del

 polimorfismo frente a SlotJackpotProgresivo.
 */
@Entity
@DiscriminatorValue("CLASICO") // definir el valor específico
public class Clasico extends Juego {


    public Clasico() {
    }

    public Clasico(String nombre, String proveedor, String casino,
                   double apuestaMin, double apuestaMax) {
        super(nombre, proveedor, casino, apuestaMin, apuestaMax);
    }

     //Tres rodillos iguales pagan apuesta x3. No hay tratamiento especial de Jackpot

    @Override
    public ResultadoJugada jugar(double apuesta) throws ApuestaInvalidaException {
        validarApuesta(apuesta);

        String r1 = girarRodillo();
        String r2 = girarRodillo();
        String r3 = girarRodillo();

        if (r1.equals(r2) && r2.equals(r3)) {
            return new ResultadoJugada(true, apuesta * 3, false, r1, r2, r3);
        }
        return new ResultadoJugada(false, 0, false, r1, r2, r3);
    }
}
