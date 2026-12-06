package com.example.carlog.observer;

public interface Subject<T> {
    void attach(Observer<T> observer);

    void detach(Observer<T> observer);

    void notifyObservers(T value);
}
