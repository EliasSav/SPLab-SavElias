package com.example.carlog.model;

public interface Visitor {
    void visit(Car car);
    void visit(CarSystem system);
    void visit(Intervention intervention);
    void visit(Note note);
    void visit(Photo photo);
    void visit(Part part);
    void visit(Mileage mileage);
}
