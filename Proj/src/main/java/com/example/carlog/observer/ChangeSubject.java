package com.example.carlog.observer;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ChangeSubject implements Subject<ChangeEvent> {
    private final List<Observer<ChangeEvent>> observers = new CopyOnWriteArrayList<>();

    @Override
    public void attach(Observer<ChangeEvent> observer) {
        observers.add(observer);
    }

    @Override
    public void detach(Observer<ChangeEvent> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(ChangeEvent event) {
        for (Observer<ChangeEvent> observer : observers) {
            try {
                observer.update(event);
            } catch (RuntimeException e) {
                detach(observer); // client disconnected
            }
        }
    }

    // changes the state of the subject => notifies observers
    public void publish(ChangeEvent event) {
        notifyObservers(event);
    }
}
