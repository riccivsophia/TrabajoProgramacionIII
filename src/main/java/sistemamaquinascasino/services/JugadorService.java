package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sistemamaquinascasino.HibernateUtil;
import sistemamaquinascasino.Jugador;

import java.util.List;

/**
 * Servicio de persistencia de los jugadores.
 * Estilo de la catedra: create / findById / getAll / update sobre getCurrentSession().
 */
public class JugadorService extends AbstractService {

    public Jugador create(String nombre, double saldoInicial) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Jugador j = new Jugador();
            j.setNombre(nombre);
            j.setSaldo(saldoInicial);
            session.persist(j);
            transaction.commit();
            return j;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public Jugador create(Jugador jugador) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.persist(jugador);
            transaction.commit();
            return jugador;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public Jugador findById(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        return session.find(Jugador.class, id);
    }

    public List<Jugador> getAll() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        String hql = "FROM Jugador";
        return session.createQuery(hql, Jugador.class).getResultList();
    }

    /** Fija el saldo del jugador en un valor absoluto. */
    public void actualizarSaldo(int id, double nuevoSaldo) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Jugador j = session.getReference(Jugador.class, id);
            if (j != null) {
                j.setSaldo(nuevoSaldo);
                session.merge(j);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        } finally {
            session.close();
        }
    }
}
