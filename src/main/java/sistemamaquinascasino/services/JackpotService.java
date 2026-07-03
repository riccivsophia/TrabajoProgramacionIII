package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sistemamaquinascasino.Jackpot;
import sistemamaquinascasino.Juego;

import java.time.LocalDateTime;
import java.util.List;

public class JackpotService extends AbstractService {


    public Jackpot crearSiNoExiste(double valorSemilla) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();

            List<Jackpot> lista = session.createQuery("FROM Jackpot", Jackpot.class)
                                         .setMaxResults(1)
                                         .getResultList();
            Jackpot pozo;
            if (!lista.isEmpty()) {
                pozo = lista.get(0);
            } else {
                pozo = new Jackpot();
                pozo.setValorSemilla(valorSemilla);
                pozo.setValorActual(valorSemilla);
                session.persist(pozo);
            }

            transaction.commit();
            return pozo;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    // Guarda el valor actual del pozo. Se llama tras cada jugada.
    public void guardarValor(int id, double valorActual) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Jackpot pozo = session.getReference(Jackpot.class, id);
            pozo.setValorActual(valorActual);
            session.merge(pozo);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    // Registra el pago del jackpot, guarda quien lo gano y lo reinicia a la semilla.
    public void premiarYReiniciar(int id, Juego juegoGanador) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Jackpot pozo = session.getReference(Jackpot.class, id);
            pozo.setValorActual(pozo.getValorSemilla());
            pozo.setFechaUltimoPremio(LocalDateTime.now());
            // Reasociar el juego ganador a la sesion actual por su id
            if (juegoGanador != null) {
                pozo.setJuegoGanador(session.getReference(Juego.class, juegoGanador.getId()));
            }
            session.merge(pozo);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }
}
