package com.example.carlog.model;

public interface Visitor {
    void visit(Car car);
    void visit(CarSystem system);
    void visit(Intervention intervention);
}
