package com.example.carlog.model;

import jakarta.persistence.Entity;

/** Leaf: free text ("service Popescu, garantie 6 luni"). */
@Entity
public class Note extends Element {
    private String text;

    protected Note() {
    }

    public Note(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
