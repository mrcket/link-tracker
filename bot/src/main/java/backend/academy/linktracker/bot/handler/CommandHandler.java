package backend.academy.linktracker.bot.handler;

public interface CommandHandler {

    boolean supports(String command);

    String handle(Long chatId, String args);
}
