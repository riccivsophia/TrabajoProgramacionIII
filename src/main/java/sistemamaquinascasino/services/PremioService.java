package sistemamaquinascasino.services;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sistemamaquinascasino.Juego;
import sistemamaquinascasino.Jugador;
import sistemamaquinascasino.Premio;

import java.time.LocalDateTime;
import java.util.List;

public class PremioService extends AbstractService {

    public Premio create(Juego juego, Jugador jugador, double monto) {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            // Reasociar las entidades a la sesion actual por su id, para evitar
            // problemas con instancias cargadas en otra sesion (detached).
            Juego juegoRef = session.getReference(Juego.class, juego.getId());
            Jugador jugadorRef = session.getReference(Jugador.class, jugador.getId());

            Premio premio = new Premio();
            premio.setJuego(juegoRef);
            premio.setJugador(jugadorRef);
            premio.setMonto(monto);
            premio.setFecha(LocalDateTime.now());
            session.persist(premio);
            transaction.commit();
            return premio;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    public List<Premio> getAll() {
        Session session = getSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            List<Premio> premios = session.createQuery(
                    "FROM Premio ORDER BY fecha DESC", Premio.class)
                    .getResultList();
            transaction.commit();
            return premios;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }
}
