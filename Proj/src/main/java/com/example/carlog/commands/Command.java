package com.example.carlog.commands;

public interface Command<T> {
    T execute();
}
