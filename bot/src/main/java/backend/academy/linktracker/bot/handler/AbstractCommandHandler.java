package backend.academy.linktracker.bot.handler;

import lombok.Getter;

@Getter
public abstract class AbstractCommandHandler implements CommandHandler {

    protected final String command;
    protected final String description;

    protected AbstractCommandHandler(String command, String description) {
        this.command = command;
        this.description = description;
    }
}
