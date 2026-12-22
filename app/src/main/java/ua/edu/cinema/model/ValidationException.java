package ua.edu.cinema.model;
public final class ValidationException extends RuntimeException {
    private final String field;
    public ValidationException(String field,String message){super(message);this.field=field;}
    public String getField(){return field;}
}
