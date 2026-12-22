package com.example.carlog.unit;

import com.example.carlog.commands.AddCarCommand;
import com.example.carlog.commands.AddChildCommand;
import com.example.carlog.model.*;
import com.example.carlog.persistence.CarRepository;
import com.example.carlog.persistence.ElementRepository;
import com.example.carlog.services.NotFoundException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the Command pattern. The repositories are replaced by Mockito mocks,
 * so the commands are tested alone, without Spring and without a database.
 */
class CommandsTest {

    private final CarRepository cars = mock(CarRepository.class);
    private final ElementRepository elements = mock(ElementRepository.class);

    @Test
    void addCarCommandSavesTheCar() {
        Car car = new Car("Dacia", "B-01-AAA", 2015);
        when(cars.save(car)).thenReturn(car);

        Car result = new AddCarCommand(cars, car).execute();

        assertSame(car, result);
        verify(cars).save(car);
    }

    @Test
    void addChildCommandAddsTheChildToTheParent() {
        CarSystem motor = new CarSystem("Motor");
        Intervention revizie = new Intervention("Revizie", LocalDate.of(2026, 3, 10), InterventionType.SERVICE);
        when(elements.findById(1L)).thenReturn(Optional.of(motor));

        new AddChildCommand(elements, 1L, revizie).execute();

        assertSame(revizie, motor.get(0));
        assertSame(motor, revizie.getParent());
        verify(elements).flush();
    }

    @Test
    void addChildCommandFailsWhenTheParentDoesNotExist() {
        when(elements.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> new AddChildCommand(elements, 99L, new Note("x")).execute());
        verify(elements, never()).flush();
    }
}
