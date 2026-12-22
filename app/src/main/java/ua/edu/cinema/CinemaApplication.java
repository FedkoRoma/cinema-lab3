package ua.edu.cinema;
import android.app.Application;
import java.util.concurrent.*;
import ua.edu.cinema.data.*;

/** Один DAO і один робочий потік на весь процес; БД не блокує інтерфейс. */
public final class CinemaApplication extends Application {
    private TicketDatabase database;
    private TicketDao dao;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    @Override public void onCreate(){super.onCreate();database=new TicketDatabase(this);dao=new TicketDao(database);}
    public TicketDao getDao(){return dao;}
    public ExecutorService getWorker(){return worker;}
    @Override public void onTerminate(){worker.shutdown();database.close();super.onTerminate();}
}
