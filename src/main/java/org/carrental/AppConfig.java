package org.carrental;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;
import java.util.Map;

@Configuration
public class AppConfig {

    @Bean
    public ReservationService reservationService() {
        System.out.println(">>>> CREATING A FLEET");
        Fleet fleet = new Fleet(Map.of(
                CarType.SEDAN, 2,
                CarType.SUV, 1
        ));

        return new ReservationService(fleet, Clock.systemUTC(), ZoneId.of("Europe/Warsaw"));
    }
}
