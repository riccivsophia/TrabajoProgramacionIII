package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sistemamaquinascasino.HibernateUtil;
import sistemamaquinascasino.Juego;

import java.util.List;

/**
 * Servicio de persistencia de los juegos del casino.
 * Sigue el estilo de la catedra: create / findById / getAll / delete / update
 * sobre getCurrentSession(), mas operaciones propias del dominio
 * (getActivos y bajaLogica para el ABM con baja logica).
 */
public class JuegoService extends AbstractService {

    public <T extends Juego> T create(T juego) {
        Session session = HibernateUtil.getSessionFactory().openSession();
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
        Session session = HibernateUtil.getSessionFactory().openSession();
        return session.find(Juego.class, id);
    }

    public List<Juego> getAll() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        String hql = "FROM Juego";
        return session.createQuery(hql, Juego.class).getResultList();
    }

    public List<Juego> getActivos() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        String hql = "FROM Juego WHERE activo = true";
        return session.createQuery(hql, Juego.class).getResultList();
    }

    public void delete(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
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

    /** Baja logica: marca el juego como inactivo sin borrarlo, para preservar el historial. */
    public void bajaLogica(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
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
        Session session = HibernateUtil.getSessionFactory().openSession();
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
        } finally {
            session.close();
        }
    }
}
