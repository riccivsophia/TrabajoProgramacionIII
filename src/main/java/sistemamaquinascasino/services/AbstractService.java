package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import sistemamaquinascasino.HibernateUtil;


public abstract class AbstractService {

    private final SessionFactory sessionFactory;

    public AbstractService() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    protected Session getSession() {
        return this.sessionFactory.getCurrentSession();
    }
}
