package ua.edu.cinema;
import org.junit.Test;
import static org.junit.Assert.*;
import ua.edu.cinema.model.*;

public class TicketValidatorTest {
    private Ticket validate(String movie,String cinema,String time,String hall,String seat,String customer,String price){
        return new TicketValidator().validate(0,movie,cinema,time,hall,seat,customer,price);
    }
    private Ticket valid(String seat,String price){return validate("Фільм","Кінотеатр","2027-01-10 18:00","Зала",seat,"Олена",price);}
    @Test public void trimsAndNormalizesInput(){Ticket t=validate(" Фільм  про космос "," Кінотеатр ","2027-01-10 18:00","Зала","1"," Олена ","180.50");assertEquals("Фільм про космос",t.getMovie());assertEquals("Олена",t.getCustomer());assertEquals("2027-01-10T18:00",t.getShowTime());assertEquals(18050,t.getPriceCents());}
    @Test public void acceptsCommaPrice(){assertEquals(12345,valid("1","123,45").getPriceCents());}
    @Test public void exactKopiyka(){assertEquals(1,valid("1","0.01").getPriceCents());}
    @Test public void freeTicketAllowed(){assertEquals(0,valid("1","0").getPriceCents());}
    @Test public void acceptsBoundarySeatAndPrice(){assertEquals(500,valid("500","999999.99").getSeat());}
    @Test public void emptyMovieRejected(){assertThrows(ValidationException.class,()->validate(" ","Кіно","2027-01-10 18:00","Зала","1","Олена","10"));}
    @Test public void emptyCinemaRejected(){assertThrows(ValidationException.class,()->validate("Фільм","","2027-01-10 18:00","Зала","1","Олена","10"));}
    @Test public void emptyHallRejected(){assertThrows(ValidationException.class,()->validate("Фільм","Кіно","2027-01-10 18:00","","1","Олена","10"));}
    @Test public void emptyCustomerRejected(){assertThrows(ValidationException.class,()->validate("Фільм","Кіно","2027-01-10 18:00","Зала","1"," ","10"));}
    @Test public void longTextRejected(){assertThrows(ValidationException.class,()->validate("A".repeat(161),"Кіно","2027-01-10 18:00","Зала","1","Олена","10"));}
    @Test public void controlCharactersRejected(){assertThrows(ValidationException.class,()->validate("Фільм\nІнший","Кіно","2027-01-10 18:00","Зала","1","Олена","10"));}
    @Test public void impossibleDateRejected(){assertThrows(ValidationException.class,()->validate("Фільм","Кіно","2027-02-30 18:00","Зала","1","Олена","10"));}
    @Test public void invalidTimeRejected(){assertThrows(ValidationException.class,()->validate("Фільм","Кіно","2027-01-10 25:00","Зала","1","Олена","10"));}
    @Test public void wrongDateFormatRejected(){assertThrows(ValidationException.class,()->validate("Фільм","Кіно","10.01.2027 18:00","Зала","1","Олена","10"));}
    @Test public void nonIntegerSeatRejected(){assertThrows(ValidationException.class,()->valid("1.5","10"));}
    @Test public void zeroSeatRejected(){assertThrows(ValidationException.class,()->valid("0","10"));}
    @Test public void seatOutsideRangeRejected(){assertThrows(ValidationException.class,()->valid("501","10"));}
    @Test public void negativePriceRejected(){assertThrows(ValidationException.class,()->valid("1","-1"));}
    @Test public void excessivePrecisionRejected(){assertThrows(ValidationException.class,()->valid("1","1.001"));}
    @Test public void tooLargePriceRejected(){assertThrows(ValidationException.class,()->valid("1","1000000"));}
    @Test public void scientificNotationRejected(){assertThrows(ValidationException.class,()->valid("1","1e2"));}
    @Test public void normalizedSessionKey(){Ticket a=valid("1","10");Ticket b=validate("ФІЛЬМ","КІНОТЕАТР","2027-01-10 18:00","ЗАЛА","2","Іван","20");assertEquals(a.sessionKey(),b.sessionKey());}
    @Test public void sessionKeyHasUnambiguousSeparators(){Ticket a=validate("b:c","a","2027-01-10 18:00","Зала","1","A","10");Ticket b=validate("c","a:b","2027-01-10 18:00","Зала","1","A","10");assertNotEquals(a.sessionKey(),b.sessionKey());}
}
