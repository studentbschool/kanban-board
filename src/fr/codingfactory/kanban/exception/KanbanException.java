package fr.codingfactory.kanban.exception;

public class KanbanException extends RuntimeException {
    public KanbanException(String message) {
        super(message);
    }

    public KanbanException(String message, Throwable cause) {
        super(message, cause);
    }
}
