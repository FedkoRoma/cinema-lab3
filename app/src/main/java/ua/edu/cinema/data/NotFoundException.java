package ua.edu.cinema.data;
public final class NotFoundException extends RuntimeException {
    public NotFoundException(){super("Квиток не знайдено. Поверніться до списку.");}
}
