package com.example.carlog.unit;

import com.example.carlog.observer.ChangeEvent;
import com.example.carlog.observer.ChangeSubject;
import com.example.carlog.observer.Observer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the Observer pattern: the subject that announces every change of the tree. */
class ChangeSubjectTest {

    private final ChangeSubject subject = new ChangeSubject();
    private final ChangeEvent added = new ChangeEvent("added", "Part", 7L, 1L);
    private final ChangeEvent deleted = new ChangeEvent("deleted", "Element", 7L, 1L);

    @Test
    void everyAttachedObserverIsNotified() {
        List<ChangeEvent> first = new ArrayList<>();
        List<ChangeEvent> second = new ArrayList<>();
        subject.attach(first::add);
        subject.attach(second::add);

        subject.publish(added);

        assertEquals(List.of(added), first);
        assertEquals(List.of(added), second);
    }

    @Test
    void detachedObserverIsNoLongerNotified() {
        List<ChangeEvent> received = new ArrayList<>();
        Observer<ChangeEvent> observer = received::add;
        subject.attach(observer);
        subject.publish(added);

        subject.detach(observer);
        subject.publish(deleted);

        assertEquals(List.of(added), received);
    }
}
