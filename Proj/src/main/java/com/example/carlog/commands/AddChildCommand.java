package com.example.carlog.commands;

import com.example.carlog.model.Element;
import com.example.carlog.persistence.ElementRepository;
import com.example.carlog.services.NotFoundException;

/**
 * Adds a child to any node of the tree. Thanks to the Composite pattern the same
 * command works for Car -> CarSystem, CarSystem -> Intervention and Intervention -> leaf;
 * the parent itself checks (canContain) if the child is allowed.
 */
public class AddChildCommand implements Command<Element> {
    private final ElementRepository repo;
    private final Long parentId;
    private final Element child;

    public AddChildCommand(ElementRepository repo, Long parentId, Element child) {
        this.repo = repo;
        this.parentId = parentId;
        this.child = child;
    }

    @Override
    public Element execute() {
        Element parent = repo.findById(parentId)
                .orElseThrow(() -> new NotFoundException("Element", parentId));
        parent.add(child);
        repo.flush(); // the child is saved through cascade and gets its id
        return child;
    }
}
