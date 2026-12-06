package com.example.carlog.controllers;

import com.example.carlog.observer.ChangeSubject;
import com.example.carlog.observer.SseObserver;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

/** Server-Sent Events: the web page is notified every time the tree changes. */
@RestController
public class EventsController {
    private final ChangeSubject changeSubject;

    public EventsController(ChangeSubject changeSubject) {
        this.changeSubject = changeSubject;
    }

    @GetMapping("/events")
    public ResponseBodyEmitter events() {
        final SseEmitter emitter = new SseEmitter(0L);
        changeSubject.attach(new SseObserver(emitter));
        try {
            // first message => the browser knows right away that it is connected
            emitter.send(SseEmitter.event().comment("connected"));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
        return emitter;
    }
}
