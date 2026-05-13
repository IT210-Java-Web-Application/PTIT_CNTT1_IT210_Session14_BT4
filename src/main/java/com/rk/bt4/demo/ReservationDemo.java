package com.rk.bt4.demo;

import com.rk.bt4.service.ReservationService;
import com.rk.bt4.service.SchedulerService;

public class ReservationDemo {
    public static void run() {
        ReservationService service = new ReservationService();

        SchedulerService scheduler = new SchedulerService();

        service.reserveProduct(1L, 2);

        scheduler.releaseExpiredReservations();
    }
}
