package com.example.carlog.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDate;

/** An intervention on a system: "Schimb ulei", "Placute fata" etc. */
@Entity
public class Intervention extends Node {
    private LocalDate performedOn;

    @Enumerated(EnumType.STRING)
    private InterventionType kind;

    protected Intervention() {
    }

    public Intervention(String title, LocalDate performedOn, InterventionType kind) {
        super(title);
        this.performedOn = performedOn;
        this.kind = kind;
    }

    public LocalDate getPerformedOn() {
        return performedOn;
    }

    public void setPerformedOn(LocalDate performedOn) {
        this.performedOn = performedOn;
    }

    public InterventionType getKind() {
        return kind;
    }

    public void setKind(InterventionType kind) {
        this.kind = kind;
    }

    @Override
    protected boolean canContain(Element element) {
        // only leaves (Note, Photo, Part, Mileage) can be added to an intervention
        return !(element instanceof Node);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        acceptChildren(visitor);
    }
}
