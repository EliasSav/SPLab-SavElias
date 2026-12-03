package com.example.carlog.model;

import jakarta.persistence.Entity;

/** Root of the tree: Car -> CarSystem -> Intervention -> [Note, Photo, Part, Mileage] */
@Entity
public class Car extends Node {
    public static final int DEFAULT_SERVICE_INTERVAL_KM = 10000;

    private String plate;
    private Integer modelYear;
    private Integer serviceIntervalKm = DEFAULT_SERVICE_INTERVAL_KM;

    protected Car() {
    }

    public Car(String name, String plate, Integer modelYear) {
        super(name);
        this.plate = plate;
        this.modelYear = modelYear;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public Integer getModelYear() {
        return modelYear;
    }

    public void setModelYear(Integer modelYear) {
        this.modelYear = modelYear;
    }

    public Integer getServiceIntervalKm() {
        return serviceIntervalKm;
    }

    public void setServiceIntervalKm(Integer serviceIntervalKm) {
        this.serviceIntervalKm = serviceIntervalKm;
    }

    public void addSystem(CarSystem system) {
        add(system);
    }

    @Override
    protected boolean canContain(Element element) {
        return element instanceof CarSystem;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        acceptChildren(visitor);
    }
}
