package com.example.carlog.model;

import jakarta.persistence.Entity;

/** Leaf: the odometer value (km) when the intervention was done. */
@Entity
public class Mileage extends Element {
    private Integer km;

    protected Mileage() {
    }

    public Mileage(Integer km) {
        this.km = km;
    }

    public Integer getKm() {
        return km;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
