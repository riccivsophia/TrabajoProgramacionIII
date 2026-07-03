package sistemamaquinascasino;

import sistemamaquinascasino.services.JackpotService;
import sistemamaquinascasino.services.PremioService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/*
 Interfaz grafica del casino. Muestra el pozo compartido creciendo en tiempo
 real (alimentado por el hilo AlimentadorPozo) y un panel por cada juego.

 Trabaja con una coleccion polimorfica de Juego: para cada juego invoca
 juego.jugar(apuesta) sin saber si es un slot progresivo o un clasico. Cada
 tipo resuelve su propia logica (polimorfismo). Solo cuando un resultado toca
 el jackpot se consulta el tipo concreto para registrar al ganador.
 */
public class VistaCasino extends JFrame {

    private final JackpotVivo jackpot;
    private final JackpotService jackpotService;
    private final PremioService premioService = new PremioService();
    private final int jackpotId;
    private final Jugador jugador;

    private final JLabel lblPozo  = new JLabel();
    private final JLabel lblSaldo = new JLabel();
    private double saldo;

    private final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));

    public VistaCasino(List<Juego> juegos,
                       JackpotVivo jackpot,
                       JackpotService jackpotService,
                       int jackpotId,
                       Jugador jugador) {
        this.jackpot = jackpot;
        this.jackpotService = jackpotService;
        this.jackpotId = jackpotId;
        this.jugador = jugador;
        this.saldo = jugador.getSaldo();

        setTitle("Casino Virtual - Jackpot Progresivo Compartido");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // -- Pozo (norte) --
        JPanel header = new JPanel(new GridLayout(2, 1));
        JLabel titulo = new JLabel("*  POZO PROGRESIVO COMPARTIDO  *", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 14f));
        lblPozo.setHorizontalAlignment(SwingConstants.CENTER);
        lblPozo.setFont(lblPozo.getFont().deriveFont(Font.BOLD, 34f));
        lblPozo.setForeground(new Color(70, 130, 180));
        header.add(titulo);
        header.add(lblPozo);
        add(header, BorderLayout.NORTH);

        // -- Juegos (centro) --
        JPanel panelJuegos = new JPanel(new GridLayout(1, juegos.size(), 12, 12));
        panelJuegos.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        for (Juego juego : juegos) {
            panelJuegos.add(crearPanel(juego));
        }
        add(panelJuegos, BorderLayout.CENTER);

        // -- Saldo + botones (sur) --
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 6));
        lblSaldo.setFont(lblSaldo.getFont().deriveFont(Font.BOLD, 13f));

        JButton btnCargar = new JButton("+ Anadir saldo");
        btnCargar.addActionListener(e -> anadirSaldo());

        JButton btnRetirar = new JButton("- Retirar saldo");
        btnRetirar.addActionListener(e -> retirarSaldo());

        sur.add(lblSaldo);
        sur.add(btnCargar);
        sur.add(btnRetirar);
        add(sur, BorderLayout.SOUTH);

        actualizarPozo(jackpot.getValor());
        refrescarSaldo();
    }

    // -- Panel de un juego --
    private JPanel crearPanel(Juego juego) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        boolean esProgresivo = juego instanceof SlotJackpotProgresivo;
        String etiqueta = juego.getNombre() + (esProgresivo ? "  (progresivo)" : "  (clasico)");
        p.setBorder(new TitledBorder(etiqueta));

        JLabel lblRodillos = new JLabel("[ ? ]  [ ? ]  [ ? ]");
        lblRodillos.setAlignmentX(CENTER_ALIGNMENT);
        lblRodillos.setFont(new Font("Monospaced", Font.BOLD, 18));

        String hint = esProgresivo
                ? "3 iguales = premio  |  3 J = JACKPOT"
                : "3 iguales = premio  |  sin jackpot";
        JLabel lblHint = new JLabel(hint);
        lblHint.setAlignmentX(CENTER_ALIGNMENT);
        lblHint.setFont(lblHint.getFont().deriveFont(Font.ITALIC, 11f));
        lblHint.setForeground(Color.GRAY);

        JTextField txtApuesta = new JTextField("100");
        txtApuesta.setMaximumSize(new Dimension(120, 28));
        txtApuesta.setAlignmentX(CENTER_ALIGNMENT);
        txtApuesta.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnJugar = new JButton("JUGAR");
        btnJugar.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblResultado = new JLabel(" ");
        lblResultado.setAlignmentX(CENTER_ALIGNMENT);

        btnJugar.addActionListener(e ->
                procesarJugada(juego, txtApuesta, lblRodillos, lblResultado));

        p.add(Box.createVerticalStrut(8));
        p.add(lblRodillos);
        p.add(Box.createVerticalStrut(4));
        p.add(lblHint);
        p.add(Box.createVerticalStrut(8));
        p.add(new JLabel("  Apuesta:"));
        p.add(txtApuesta);
        p.add(Box.createVerticalStrut(6));
        p.add(btnJugar);
        p.add(Box.createVerticalStrut(6));
        p.add(lblResultado);
        return p;
    }

    // -- Logica de una jugada (polimorfica: no distingue el tipo de juego) --
    private void procesarJugada(Juego juego,
                                JTextField txtApuesta,
                                JLabel lblRodillos,
                                JLabel lblResultado) {
        double apuesta;
        try {
            apuesta = Double.parseDouble(txtApuesta.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingresa un numero valido.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (apuesta > saldo) {
            JOptionPane.showMessageDialog(this,
                    "Saldo insuficiente.", "Sin saldo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Foto del saldo antes de tocarlo: permite revertir la jugada completa
        // (apuesta y, si lo hubo, premio) si cualquier paso falla.
        double saldoAntes = saldo;
        saldo -= apuesta;

        try {
            // Llamada polimorfica: cada juego resuelve su propia logica
            ResultadoJugada r = juego.jugar(apuesta);
            lblRodillos.setText(r.mostrarRodillos());

            // Guardar el valor del pozo (solo cambia si jugo un progresivo)
            jackpotService.guardarValor(jackpotId, jackpot.getValor());

            if (r.isTocoJackpot()) {
                saldo += r.getMontoGanado();
                lblResultado.setForeground(new Color(0xB8, 0x86, 0x0B));
                lblResultado.setText("* JACKPOT *");
                jackpotService.premiarYReiniciar(jackpotId, juego);
                premioService.create(juego, jugador, r.getMontoGanado());
                JOptionPane.showMessageDialog(this,
                        "JACKPOT en " + juego.getNombre() + "!\nGanaste " + fmt.format(r.getMontoGanado()),
                        "Premio mayor", JOptionPane.INFORMATION_MESSAGE);

            } else if (r.isGano()) {
                saldo += r.getMontoGanado();
                lblResultado.setForeground(new Color(0, 128, 0));
                lblResultado.setText("Ganaste " + fmt.format(r.getMontoGanado()));
                premioService.create(juego, jugador, r.getMontoGanado());

            } else {
                lblResultado.setForeground(Color.RED);
                lblResultado.setText("Sin premio");
            }

        } catch (ApuestaInvalidaException ex) {
            // Apuesta fuera de los limites del juego: se revierte el descuento.
            saldo = saldoAntes;
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Apuesta invalida", JOptionPane.WARNING_MESSAGE);

        } catch (RuntimeException ex) {
            // Fallo de persistencia (Hibernate ya hizo rollback y re-lanzo):
            // se revierte la jugada completa para no dejar el saldo inconsistente.
            saldo = saldoAntes;
            lblResultado.setForeground(Color.RED);
            lblResultado.setText("Error");
            JOptionPane.showMessageDialog(this,
                    "No se pudo completar la jugada por un error de base de datos.\n"
                            + "La jugada se cancelo y se devolvio la apuesta.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Persistir el saldo del jugador tras la jugada
        guardarSaldoJugador();
        actualizarPozo(jackpot.getValor());
        refrescarSaldo();
    }

    private void anadirSaldo() {
        String input = JOptionPane.showInputDialog(this,
                "Cuanto saldo queres anadir?", "Anadir saldo", JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;
        try {
            double monto = Double.parseDouble(input.trim());
            if (monto <= 0 || monto > 1000000) {
                JOptionPane.showMessageDialog(this,
                        "El monto debe ser mayor a cero. y Menor a un Millon", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saldo += monto;
            guardarSaldoJugador();
            refrescarSaldo();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingresa un numero valido.", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void retirarSaldo() {
        String input = JOptionPane.showInputDialog(this,
                "Cuanto saldo queres retirar?", "Retirar saldo", JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;
        try {
            double monto = Double.parseDouble(input.trim());
            if (monto <= 0 || monto >= saldo) {
                JOptionPane.showMessageDialog(this,
                        "El monto debe ser mayor a cero y menor a su saldo.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saldo -= monto;
            guardarSaldoJugador();
            refrescarSaldo();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingresa un numero valido.", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Guarda el saldo actual del jugador en la BD.
    private void guardarSaldoJugador() {
        try {
            if (saldo != jugador.getSaldo()) {
                jugador.setSaldo(saldo);
                new sistemamaquinascasino.services.JugadorService()
                        .actualizarSaldo(jugador.getId(), saldo);
            }
        } catch (Exception e) {
            // Si falla la persistencia del saldo, no se interrumpe el juego
            System.err.println("No se pudo guardar el saldo: " + e.getMessage());
        }
    }

    // Lo llama AlimentadorPozo via invokeLater cada segundo.
    public void actualizarPozo(double valor) {
        lblPozo.setText(fmt.format(valor));
    }

    private void refrescarSaldo() {
        lblSaldo.setText("Saldo: " + fmt.format(saldo));
    }
}
