package com.example.carlog.controllers;

import com.example.carlog.commands.AddChildCommand;
import com.example.carlog.commands.CommandExecutor;
import com.example.carlog.commands.DeleteElementCommand;
import com.example.carlog.dto.ElementRequest;
import com.example.carlog.model.Element;
import com.example.carlog.observer.ChangeEvent;
import com.example.carlog.observer.ChangeSubject;
import com.example.carlog.persistence.ElementRepository;
import com.example.carlog.services.CarService;
import com.example.carlog.services.ElementFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class ElementsController {
    private final ElementRepository repo;
    private final ElementFactory factory;
    private final CarService carService;
    private final ChangeSubject changes;
    private final CommandExecutor executor;

    public ElementsController(ElementRepository repo,
                              ElementFactory factory,
                              CarService carService,
                              ChangeSubject changes,
                              CommandExecutor executor) {
        this.repo = repo;
        this.factory = factory;
        this.carService = carService;
        this.changes = changes;
        this.executor = executor;
    }

    // <add> Car -> CarSystem
    @PostMapping("/cars/{carId}/systems")
    public ResponseEntity<Element> addSystem(@PathVariable Long carId, @RequestBody ElementRequest request) {
        return addChild(carId, request.withType("system"));
    }

    // <add> CarSystem -> Intervention
    @PostMapping("/systems/{systemId}/interventions")
    public ResponseEntity<Element> addIntervention(@PathVariable Long systemId, @RequestBody ElementRequest request) {
        return addChild(systemId, request.withType("intervention"));
    }

    // <add> Intervention -> Note / Photo / Part / Mileage (the "type" field from the body decides)
    @PostMapping("/interventions/{interventionId}/elements")
    public ResponseEntity<Element> addLeaf(@PathVariable Long interventionId, @RequestBody ElementRequest request) {
        return addChild(interventionId, request);
    }

    // <view> any node of the tree, with its children
    @GetMapping("/elements/{id}")
    public Element getById(@PathVariable Long id) {
        return carService.findElement(id);
    }

    // delete any element (and everything under it)
    @DeleteMapping("/elements/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Long carId = carService.findCarIdOf(id);
        executor.execute(new DeleteElementCommand(repo, id));
        changes.publish(new ChangeEvent("deleted", "Element", id, carId));
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<Element> addChild(Long parentId, ElementRequest request) {
        Element child = executor.execute(new AddChildCommand(repo, parentId, factory.create(request)));
        changes.publish(new ChangeEvent("added", child.getClass().getSimpleName(), child.getId(),
                carService.findCarIdOf(child.getId())));
        return ResponseEntity.created(URI.create("/elements/" + child.getId())).body(child);
    }
}
