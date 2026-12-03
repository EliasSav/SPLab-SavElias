package com.example.carlog.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite from the Composite pattern: an element that has children.
 * Car, CarSystem and Intervention extend this class.
 */
@Entity
public abstract class Node extends Element {
    private String name;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "parent_id")
    @OrderColumn(name = "position")
    private List<Element> children = new ArrayList<>();

    protected Node() {
    }

    protected Node(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Element> getChildren() {
        return children;
    }

    /** Each level of the tree decides what kind of children it accepts. */
    protected abstract boolean canContain(Element element);

    @Override
    public void add(Element element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null");
        }
        if (!canContain(element)) {
            throw new IllegalArgumentException(getClass().getSimpleName() + " cannot contain "
                    + element.getClass().getSimpleName());
        }
        if (element.getParent() != null) {
            throw new IllegalStateException("Element already added to another node!");
        }
        element.setParent(this);
        children.add(element);
    }

    @Override
    public void remove(Element element) {
        if (children.remove(element)) {
            element.setParent(null);
        }
    }

    @Override
    public Element get(int index) {
        return children.get(index);
    }

    protected void acceptChildren(Visitor visitor) {
        for (Element child : children) {
            child.accept(visitor);
        }
    }
}
