package Exceptions;


public class ObjectDoesNotExistException extends Exception {
    public ObjectDoesNotExistException(String message) {
        super(message);
    }
}