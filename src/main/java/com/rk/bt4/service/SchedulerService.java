package com.rk.bt4.service;

import com.rk.bt4.config.HibernateUtils;
import com.rk.bt4.entity.Product;
import com.rk.bt4.entity.Reservation;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;
import java.util.List;

public class SchedulerService {

    public void releaseExpiredReservations() {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            List<Reservation> list = session.createQuery("FROM Reservation WHERE status='PENDING' AND expiredAt <= :now", Reservation.class).setParameter("now", LocalDateTime.now()).list();

            for (Reservation r : list) {
                Product product = session.get(Product.class, r.getProductId());

                if (product != null) {
                    product.setStock(product.getStock() + r.getQuantity());
                    session.update(product);
                }

                r.setStatus("EXPIRED");
                session.update(r);
            }

            tx.commit();
            System.out.println("Release expired reservations successfully!");

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            System.out.println("Error scheduler: " + e.getMessage());

        } finally {
            session.close();
        }
    }
}