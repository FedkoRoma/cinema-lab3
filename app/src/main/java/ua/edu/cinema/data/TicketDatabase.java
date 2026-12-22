package ua.edu.cinema.data;
import android.content.Context;
import android.database.sqlite.*;
import ua.edu.cinema.model.Ticket;

public final class TicketDatabase extends SQLiteOpenHelper {
    public static final String NAME="cinema.db";
    public static final int VERSION=1;
    public static final String CREATE_SQL="CREATE TABLE tickets ("
            +"id INTEGER PRIMARY KEY AUTOINCREMENT, movie TEXT NOT NULL, cinema TEXT NOT NULL, "
            +"show_time TEXT NOT NULL, hall TEXT NOT NULL, seat INTEGER NOT NULL CHECK(seat BETWEEN 1 AND 500), "
            +"customer TEXT NOT NULL, price_cents INTEGER NOT NULL CHECK(price_cents BETWEEN 0 AND 99999999), "
            +"session_key TEXT NOT NULL, UNIQUE(session_key,seat))";
    public TicketDatabase(Context context){super(context.getApplicationContext(),NAME,null,VERSION);}
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_SQL);
        db.insertOrThrow("tickets",null,TicketDao.values(new Ticket(0,"Інтерстеллар","Прем’єра","2027-01-10T18:00","Велика зала",12,"Олена Коваль",18000)));
        db.insertOrThrow("tickets",null,TicketDao.values(new Ticket(0,"Інтерстеллар","Прем’єра","2027-01-10T18:00","Велика зала",13,"Андрій Шевченко",18000)));
        db.insertOrThrow("tickets",null,TicketDao.values(new Ticket(0,"Мавка","Прем’єра","2027-01-10T16:00","Мала зала",5,"Марія Бондар",12000)));
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) {
        // Не видаляємо користувацькі дані. Для наступної версії слід додати міграцію.
        throw new SQLiteException("Потрібна міграція бази даних з версії "+oldVersion+" до "+newVersion);
    }
}
