package com.rk.bt4.service;

import com.rk.bt4.config.HibernateUtils;
import com.rk.bt4.entity.Product;
import com.rk.bt4.entity.Reservation;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;

public class ReservationService {

    public void reserveProduct(Long productId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Product product = session.get(Product.class, productId);

            if (product == null) {
                throw new Exception("Product not found!");
            }

            if (product.getStock() < quantity) {
                throw new Exception("Not enough stock!");
            }

            product.setStock(product.getStock() - quantity);
            session.update(product);

            Reservation reservation = new Reservation(productId, quantity, "PENDING", LocalDateTime.now().plusMinutes(15));
            session.persist(reservation);

            tx.commit();
            System.out.println("Reserve successful! Reservation ID: " + reservation.getId());

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }

            System.out.println("Error: " + e.getMessage());

        } finally {
            session.close();
        }
    }
}