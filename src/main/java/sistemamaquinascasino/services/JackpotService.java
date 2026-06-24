package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sistemamaquinascasino.HibernateUtil;
import sistemamaquinascasino.Jackpot;
import sistemamaquinascasino.Juego;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de persistencia del pozo (Jackpot). Mantiene el valor del pozo en
 * la base para que sobreviva al reinicio de la aplicacion.
 *
 * Sigue el estilo de la catedra (getCurrentSession + beginTransaction).
 */
public class JackpotService extends AbstractService {

    /**
     * Si ya existe un pozo en la BD lo devuelve (con su valor guardado);
     * si no existe, lo crea con el valor semilla.
     */
    public Jackpot crearSiNoExiste(double valorSemilla) {
        Session session = HibernateUtil.getSessionFactory().openSession();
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
        } finally {
            session.close();
        }
    }

    /** Guarda el valor actual del pozo. Se llama tras cada jugada. */
    public void guardarValor(int id, double valorActual) {
        Session session = HibernateUtil.getSessionFactory().openSession();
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

    /** Registra el pago del jackpot, guarda quien lo gano y lo reinicia a la semilla. */
    public void premiarYReiniciar(int id, Juego juegoGanador) {
        Session session = HibernateUtil.getSessionFactory().openSession();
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
        } finally {
            session.close();
        }
    }
}
