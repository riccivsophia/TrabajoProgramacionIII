package sistemamaquinascasino;

public class ResultadoJugada {

    private final boolean gano;
    private final double montoGanado;
    private final boolean tocoJackpot;
    private final String rodillo1;
    private final String rodillo2;
    private final String rodillo3;

    public ResultadoJugada(boolean gano, double montoGanado, boolean tocoJackpot, String rodillo1, String rodillo2, String rodillo3) {
        this.gano = gano;
        this.montoGanado = montoGanado;
        this.tocoJackpot = tocoJackpot;
        this.rodillo1 = rodillo1;
        this.rodillo2 = rodillo2;
        this.rodillo3 = rodillo3;
    }

    public boolean isGano(){
        return gano;
    }
    public double getMontoGanado(){
        return montoGanado;
    }
    public boolean isTocoJackpot(){
        return tocoJackpot;
    }
    public String getRodillo1(){
        return rodillo1;
    }
    public String getRodillo2(){
        return rodillo2;
    }
    public String getRodillo3(){
        return rodillo3;
    }

    public String mostrarRodillos(){
        return "[ " + rodillo1 + " ]  [ " + rodillo2 + " ]  [ " + rodillo3 + " ]";
    }
}
