package com.example.carlog.config;

import com.example.carlog.model.*;
import com.example.carlog.persistence.CarRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Adds a demo car the first time the application starts (empty database). */
@Component
public class DataSeeder implements CommandLineRunner {
    private final CarRepository carRepository;

    public DataSeeder(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    public void run(String... args) {
        if (carRepository.count() > 0) {
            return;
        }

        Car logan = new Car("Dacia Logan", "B-123-ABC", 2015);

        CarSystem motor = new CarSystem("Motor");
        logan.addSystem(motor);

        Intervention revizie = new Intervention("Revizie: ulei + filtre", LocalDate.of(2026, 3, 10),
                InterventionType.SERVICE);
        motor.addIntervention(revizie);
        revizie.add(new Part("Ulei 5W30 (litri)", 4, 45.0));
        revizie.add(new Part("Filtru ulei", 1, 60.0));
        revizie.add(new Part("Filtru aer", 1, 75.0));
        revizie.add(new Mileage(120000));
        revizie.add(new Note("Service Auto Popescu, garantie 6 luni"));

        Intervention distributie = new Intervention("Schimb kit distributie", LocalDate.of(2026, 8, 2),
                InterventionType.REPAIR);
        motor.addIntervention(distributie);
        distributie.add(new Part("Kit distributie + pompa apa", 1, 850.0));
        distributie.add(new Mileage(128500));

        CarSystem frane = new CarSystem("Frane");
        logan.addSystem(frane);

        Intervention placute = new Intervention("Placute frana fata", LocalDate.of(2026, 6, 15),
                InterventionType.REPAIR);
        frane.addIntervention(placute);
        placute.add(new Part("Set placute fata", 1, 220.0));
        placute.add(new Mileage(125300));
        placute.add(new Photo("/img/placute-vechi.svg", "Placutele vechi"));

        CarSystem electrice = new CarSystem("Electrice");
        logan.addSystem(electrice);

        Intervention baterie = new Intervention("Baterie noua", LocalDate.of(2026, 10, 1),
                InterventionType.REPAIR);
        electrice.addIntervention(baterie);
        baterie.add(new Part("Baterie 70Ah", 1, 480.0));
        baterie.add(new Mileage(131200));

        carRepository.save(logan);
    }
}
