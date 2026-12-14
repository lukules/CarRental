package org.carrental;

import java.time.*;
import java.util.Map;

public class Main {
    public static void main(String[] args) {

        Fleet fleet = new Fleet(Map.of(CarType.SEDAN, 1));
        ReservationService service = new ReservationService(fleet, Clock.systemUTC(), ZoneId.of("Europe/Warsaw"));

        ZonedDateTime start = ZonedDateTime.now(ZoneId.of("Europe/Warsaw")).plusDays(1);
        System.out.println(service.reserve(CarType.SEDAN, start, 3));
        System.out.println(service.reserve(CarType.SEDAN, start.plusDays(1), 2));
        System.out.println(service.reserve(CarType.SEDAN, start.plusDays(3), 1));
        System.out.println(service.reserve(CarType.VAN, start, 1));
    }
}