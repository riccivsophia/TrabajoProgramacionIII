package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sistemamaquinascasino.Juego;

import java.util.List;


public class JuegoService extends AbstractService {

    public <T extends Juego> T create(T juego) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.persist(juego);
            transaction.commit();
            return juego;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public Juego findById(int id) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Juego juego = session.find(Juego.class, id);
            transaction.commit();
            return juego;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public List<Juego> getAll() {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            List<Juego> juegos = session.createQuery("FROM Juego", Juego.class)
                                        .getResultList();
            transaction.commit();
            return juegos;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public List<Juego> getActivos() {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            List<Juego> juegos = session.createQuery(
                    "FROM Juego WHERE activo = true", Juego.class)
                    .getResultList();
            transaction.commit();
            return juegos;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public void delete(int id) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Juego juego = session.getReference(Juego.class, id);
            session.remove(juego);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    //
    public void bajaLogica(int id) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Juego juego = session.getReference(Juego.class, id);
            if (juego != null) {
                juego.setActivo(false);
                session.merge(juego);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public void update(int id, String nombre, Double apuestaMin, Double apuestaMax) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Juego juego = session.getReference(Juego.class, id);
            if (juego != null) {
                if (nombre != null)     juego.setNombre(nombre);
                if (apuestaMin != null) juego.setApuestaMin(apuestaMin);
                if (apuestaMax != null) juego.setApuestaMax(apuestaMax);
                session.merge(juego);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }
}
