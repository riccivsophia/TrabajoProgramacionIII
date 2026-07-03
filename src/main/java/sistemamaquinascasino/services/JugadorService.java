package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sistemamaquinascasino.Jugador;

import java.util.List;


public class JugadorService extends AbstractService {

    public Jugador create(String nombre, double saldoInicial) {
        Session session = getSession();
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
        Session session = getSession();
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
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Jugador jugador = session.find(Jugador.class, id);
            transaction.commit();
            return jugador;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public List<Jugador> getAll() {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            List<Jugador> jugadores = session.createQuery("FROM Jugador", Jugador.class)
                                             .getResultList();
            transaction.commit();
            return jugadores;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    // Fija el saldo del jugador en un valor absoluto.
    public void actualizarSaldo(int id, double nuevoSaldo) {
        Session session = getSession();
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
        }
    }
}
