package com.example.carlog.model;

import jakarta.persistence.Entity;

/** Leaf: a replaced part with quantity and unit price (lei). */
@Entity
public class Part extends Element {
    private String partName;
    private Integer quantity;
    private Double unitPrice;

    protected Part() {
    }

    public Part(String partName, Integer quantity, Double unitPrice) {
        this.partName = partName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getPartName() {
        return partName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public double getCost() {
        return quantity * unitPrice;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
