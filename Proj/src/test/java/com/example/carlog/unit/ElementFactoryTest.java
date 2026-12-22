package com.example.carlog.unit;

import com.example.carlog.dto.ElementRequest;
import com.example.carlog.model.*;
import com.example.carlog.services.ElementFactory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the Factory that builds the elements of the tree from a request. */
class ElementFactoryTest {

    private final ElementFactory factory = new ElementFactory();

    private ElementRequest system(String name) {
        return new ElementRequest("system", name, null, null, null, null, null, null, null, null, null);
    }

    private ElementRequest intervention(String name) {
        return new ElementRequest("intervention", name, null, null, null, null, null, null, null, null, null);
    }

    private ElementRequest part(String partName, Double unitPrice) {
        return new ElementRequest("part", null, null, null, null, null, null, partName, null, unitPrice, null);
    }

    private ElementRequest mileage(Integer km) {
        return new ElementRequest("mileage", null, null, null, null, null, null, null, null, null, km);
    }

    @Test
    void createsTheRightTypeOfElement() {
        assertTrue(factory.create(system("Motor")) instanceof CarSystem);
        assertTrue(factory.create(intervention("Revizie")) instanceof Intervention);
        assertTrue(factory.create(part("Ulei", 45.0)) instanceof Part);
        assertTrue(factory.create(mileage(120000)) instanceof Mileage);
    }

    @Test
    void missingValuesGetDefaults() {
        Intervention intervention = (Intervention) factory.create(intervention("Reparatie"));
        Part part = (Part) factory.create(part("Bec", 15.0));

        assertEquals(LocalDate.now(), intervention.getPerformedOn());
        assertEquals(InterventionType.REPAIR, intervention.getKind());
        assertEquals(1, (int) part.getQuantity());
    }

    @Test
    void requiredFieldsAreChecked() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(system("   ")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(part(null, 10.0)));
        assertThrows(IllegalArgumentException.class, () -> factory.create(system("Motor").withType("engine")));
    }

    @Test
    void numbersMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(part("Ulei", -5.0)));

        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> factory.create(mileage(-1)));
        assertEquals("Field 'km' must be a positive number", error.getMessage());
    }
}
