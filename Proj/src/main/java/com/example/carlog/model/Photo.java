package com.example.carlog.model;

import jakarta.persistence.Entity;

/** Leaf: a picture (old part, invoice) stored as an URL. */
@Entity
public class Photo extends Element {
    private String url;
    private String caption;

    protected Photo() {
    }

    public Photo(String url, String caption) {
        this.url = url;
        this.caption = caption;
    }

    public String getUrl() {
        return url;
    }

    public String getCaption() {
        return caption;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
