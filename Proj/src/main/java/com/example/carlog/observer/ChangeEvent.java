package com.example.carlog.observer;

/** What changed in the tree: "added"/"deleted", the element type, its id and the car it belongs to. */
public record ChangeEvent(String action, String elementType, Long elementId, Long carId) {
}
