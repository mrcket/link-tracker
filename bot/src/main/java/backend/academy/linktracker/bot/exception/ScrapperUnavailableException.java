package backend.academy.linktracker.bot.exception;

public class ScrapperUnavailableException extends RuntimeException {
    public ScrapperUnavailableException(String message) {
        super(message);
    }
}
