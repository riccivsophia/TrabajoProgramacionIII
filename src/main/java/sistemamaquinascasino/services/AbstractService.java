package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import sistemamaquinascasino.HibernateUtil;

/**
 * Clase base de todos los servicios de persistencia.
 * Mantiene la SessionFactory y expone la sesion ligada al hilo actual
 * (getCurrentSession), siguiendo el mismo patron usado en la catedra.
 */
public abstract class AbstractService {

    private final SessionFactory sessionFactory;

    public AbstractService() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    protected Session getSession() {
        return this.sessionFactory.getCurrentSession();
    }
}
