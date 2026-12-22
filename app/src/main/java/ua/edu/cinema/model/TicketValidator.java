package ua.edu.cinema.model;
import java.math.*;
import java.time.*;
import java.time.format.*;

/** Чиста Java-логіка перевірки форми, незалежна від Android та SQLite. */
public final class TicketValidator {
    public static final DateTimeFormatter INPUT_TIME=DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);
    public Ticket validate(long id,String movie,String cinema,String time,String hall,String seat,String customer,String price) {
        movie=text("movie",movie,160,"Вкажіть назву фільму (до 160 символів)");
        cinema=text("cinema",cinema,120,"Вкажіть кінотеатр (до 120 символів)");
        hall=text("hall",hall,60,"Вкажіть залу (до 60 символів)");
        customer=text("customer",customer,100,"Вкажіть покупця (до 100 символів)");
        String normalizedTime;
        try {normalizedTime=LocalDateTime.parse(time==null?"":time.trim(),INPUT_TIME).toString();}
        catch(DateTimeException e){throw new ValidationException("show_time","Дата й час мають бути коректними: 2027-01-10 18:00");}
        int seatNumber;
        try {seatNumber=Integer.parseInt(seat==null?"":seat.trim());}
        catch(NumberFormatException e){throw new ValidationException("seat","Номер місця має бути цілим числом від 1 до 500");}
        if(seatNumber<1 || seatNumber>500)throw new ValidationException("seat","Номер місця має бути від 1 до 500");
        long cents;
        try {
            String value=price==null?"":price.trim().replace(',','.');
            if(!value.matches("[0-9]+([.][0-9]{1,2})?"))throw new NumberFormatException();
            BigDecimal amount=new BigDecimal(value);
            if(amount.compareTo(new BigDecimal("999999.99"))>0)throw new NumberFormatException();
            cents=amount.movePointRight(2).longValueExact();
        }catch(ArithmeticException | NumberFormatException e){throw new ValidationException("price","Ціна: від 0 до 999999.99 грн, не більше двох знаків після крапки");}
        return new Ticket(id,movie,cinema,normalizedTime,hall,seatNumber,customer,cents);
    }
    private String text(String field,String value,int max,String message) {
        if(value==null || value.trim().isEmpty() || value.trim().length()>max)throw new ValidationException(field,message);
        if(value.chars().anyMatch(Character::isISOControl))throw new ValidationException(field,"Поле містить недопустимі символи");
        return value.trim().replaceAll("\\s+"," ");
    }
}
