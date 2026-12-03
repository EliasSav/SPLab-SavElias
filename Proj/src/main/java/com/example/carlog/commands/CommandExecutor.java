package com.example.carlog.commands;

public interface CommandExecutor {
    <T> T execute(Command<T> command);
}
