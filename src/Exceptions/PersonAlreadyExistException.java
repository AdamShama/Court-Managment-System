package Exceptions;

public class PersonAlreadyExistException extends NumberFormatException {
    public PersonAlreadyExistException(String firstName, String lastName) {
        super(firstName + " " + lastName + " already exists in the system, will not be added again.");
    }
}
