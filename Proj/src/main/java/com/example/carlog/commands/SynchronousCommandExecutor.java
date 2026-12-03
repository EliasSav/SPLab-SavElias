package com.example.carlog.commands;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Runs every command in a database transaction. */
@Component
public class SynchronousCommandExecutor implements CommandExecutor {

    @Override
    @Transactional
    public <T> T execute(Command<T> command) {
        return command.execute();
    }
}
