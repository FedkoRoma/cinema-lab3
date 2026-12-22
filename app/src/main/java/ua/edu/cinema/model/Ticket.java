package ua.edu.cinema.model;
import java.util.Locale;
import java.util.Objects;

/** Єдина предметна сутність з вісьмома атрибутами. Гроші зберігаються у копійках. */
public final class Ticket {
    private final long id;
    private final String movie, cinema, showTime, hall, customer;
    private final int seat;
    private final long priceCents;
    public Ticket(long id,String movie,String cinema,String showTime,String hall,int seat,String customer,long priceCents) {
        this.id=id;this.movie=movie;this.cinema=cinema;this.showTime=showTime;this.hall=hall;
        this.seat=seat;this.customer=customer;this.priceCents=priceCents;
    }
    public long getId(){return id;} public String getMovie(){return movie;}
    public String getCinema(){return cinema;} public String getShowTime(){return showTime;}
    public String getHall(){return hall;} public int getSeat(){return seat;}
    public String getCustomer(){return customer;} public long getPriceCents(){return priceCents;}
    public Ticket withId(long value){return new Ticket(value,movie,cinema,showTime,hall,seat,customer,priceCents);}
    /** Довжина префікса усуває неоднозначність розділювачів у назвах. */
    public String sessionKey(){return key(cinema)+key(movie)+key(showTime)+key(hall);}
    private String key(String text){String v=text.trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);return v.length()+":"+v;}
    @Override public boolean equals(Object other){return other instanceof Ticket && id==((Ticket)other).id;}
    @Override public int hashCode(){return Objects.hash(id);}
}
