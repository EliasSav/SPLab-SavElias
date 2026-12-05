package com.example.carlog.commands;

import com.example.carlog.model.Car;
import com.example.carlog.model.Element;
import com.example.carlog.model.Node;
import com.example.carlog.persistence.ElementRepository;
import com.example.carlog.services.NotFoundException;

/** Deletes any element; its children are deleted too (cascade + orphanRemoval). */
public class DeleteElementCommand implements Command<Void> {
    private final ElementRepository repo;
    private final Long id;

    public DeleteElementCommand(ElementRepository repo, Long id) {
        this.repo = repo;
        this.id = id;
    }

    @Override
    public Void execute() {
        Element element = repo.findById(id).orElseThrow(() -> new NotFoundException("Element", id));
        if (element instanceof Car) {
            repo.delete(element);
            return null;
        }
        Node parent = repo.findParentOf(id).orElseThrow(() -> new NotFoundException("Parent of element", id));
        Element child = parent.getChildren().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Element", id));
        parent.remove(child);
        return null;
    }
}
