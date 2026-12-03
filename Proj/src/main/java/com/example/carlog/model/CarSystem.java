package com.example.carlog.model;

import jakarta.persistence.Entity;

/** A system of the car: Motor, Frane, Suspensie, Electrice etc. */
@Entity
public class CarSystem extends Node {

    protected CarSystem() {
    }

    public CarSystem(String name) {
        super(name);
    }

    public void addIntervention(Intervention intervention) {
        add(intervention);
    }

    @Override
    protected boolean canContain(Element element) {
        return element instanceof Intervention;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        acceptChildren(visitor);
    }
}
