package com.example.carlog.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;

/**
 * Component from the Composite pattern.
 * Every node of the tree (Car, CarSystem, Intervention) and every leaf
 * (Note, Photo, Part, Mileage) is an Element.
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonPropertyOrder({"id", "name"})
public abstract class Element {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Transient
    protected Element parent;

    public Long getId() {
        return id;
    }

    @JsonIgnore
    public Element getParent() {
        return parent;
    }

    public void setParent(Element parent) {
        this.parent = parent;
    }

    public abstract void accept(Visitor visitor);

    // leaves cannot have children => default implementation throws
    public void add(Element element) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " cannot contain other elements");
    }

    public void remove(Element element) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " cannot contain other elements");
    }

    public Element get(int index) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " cannot contain other elements");
    }
}
