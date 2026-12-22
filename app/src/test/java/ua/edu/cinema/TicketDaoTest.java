package ua.edu.cinema;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
import ua.edu.cinema.data.*;
import ua.edu.cinema.model.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
@SQLiteMode(SQLiteMode.Mode.LEGACY)
public class TicketDaoTest {
    Context context;TicketDatabase database;TicketDao dao;
    @Before public void setup(){context=RuntimeEnvironment.getApplication();context.deleteDatabase(TicketDatabase.NAME);database=new TicketDatabase(context);dao=new TicketDao(database);}
    @After public void cleanup(){database.close();context.deleteDatabase(TicketDatabase.NAME);}
    private Ticket ticket(String movie,String seat){return new TicketValidator().validate(0,movie,"Прем’єра","2027-01-10 18:00","Велика зала",seat,"Тестовий покупець","150.25");}
    @Test public void seedContainsThreeTickets(){assertEquals(3,dao.findAll().size());assertEquals("Олена Коваль",dao.get(1).getCustomer());}
    @Test public void createsAndReadsAllFields(){Ticket t=dao.save(ticket("Дюна","1"));Ticket stored=dao.get(t.getId());assertEquals("Дюна",stored.getMovie());assertEquals("Прем’єра",stored.getCinema());assertEquals("2027-01-10T18:00",stored.getShowTime());assertEquals("Велика зала",stored.getHall());assertEquals(1,stored.getSeat());assertEquals("Тестовий покупець",stored.getCustomer());assertEquals(15025,stored.getPriceCents());}
    @Test public void updatesWithoutCreatingExtraRecord(){dao.save(ticket("Дюна","1").withId(1));assertEquals(3,dao.findAll().size());assertEquals("Дюна",dao.get(1).getMovie());}
    @Test public void deletesAndReleasesSeat(){dao.delete(1);assertThrows(NotFoundException.class,()->dao.get(1));dao.save(ticket("Інтерстеллар","12"));assertEquals(3,dao.findAll().size());}
    @Test public void duplicateSeatRejected(){assertThrows(ValidationException.class,()->dao.save(ticket("Інтерстеллар","12")));assertEquals(3,dao.findAll().size());}
    @Test public void duplicateIgnoresCase(){assertThrows(ValidationException.class,()->dao.save(ticket("ІНТЕРСТЕЛЛАР","12")));}
    @Test public void sameSeatOnAnotherShowAllowed(){dao.save(ticket("Дюна","12"));assertEquals(4,dao.findAll().size());}
    @Test public void failedUpdatePreservesOldData(){assertThrows(ValidationException.class,()->dao.save(ticket("Інтерстеллар","13").withId(1)));assertEquals(12,dao.get(1).getSeat());assertEquals("Олена Коваль",dao.get(1).getCustomer());}
    @Test public void filePersistsAfterReopening(){Ticket t=dao.save(ticket("Дюна","1"));database.close();database=new TicketDatabase(context);dao=new TicketDao(database);assertEquals("Дюна",dao.get(t.getId()).getMovie());assertEquals(4,dao.findAll().size());}
    @Test public void deletingAllDoesNotReseed(){for(Ticket t:dao.findAll())dao.delete(t.getId());database.close();database=new TicketDatabase(context);dao=new TicketDao(database);assertTrue(dao.findAll().isEmpty());}
    @Test public void missingRecordIsHandled(){assertThrows(NotFoundException.class,()->dao.get(999));assertThrows(NotFoundException.class,()->dao.delete(999));}
}
