package ua.edu.cinema.data;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;
import ua.edu.cinema.model.*;

/** Усі виклики виконуються у фоновому потоці CinemaApplication. */
public final class TicketDao {
    private final TicketDatabase helper;
    public TicketDao(TicketDatabase helper){this.helper=helper;}
    public List<Ticket> findAll() {
        List<Ticket> result=new ArrayList<>();
        try(Cursor c=helper.getReadableDatabase().query("tickets",null,null,null,null,null,"show_time ASC, id DESC")) {
            while(c.moveToNext())result.add(map(c));
        }return result;
    }
    public Ticket get(long id) {
        try(Cursor c=helper.getReadableDatabase().query("tickets",null,"id=?",new String[]{Long.toString(id)},null,null,null)) {
            if(!c.moveToFirst())throw new NotFoundException();return map(c);
        }
    }
    public Ticket save(Ticket t) {
        SQLiteDatabase db=helper.getWritableDatabase();
        try {
            if(t.getId()==0)return t.withId(db.insertOrThrow("tickets",null,values(t)));
            int changed=db.update("tickets",values(t),"id=?",new String[]{Long.toString(t.getId())});
            if(changed==0)throw new NotFoundException();return t;
        }catch(SQLiteConstraintException e){throw new ValidationException("seat","Це місце вже зайняте для цього фільму, зали, кінотеатру та часу");}
    }
    public void delete(long id) {
        if(helper.getWritableDatabase().delete("tickets","id=?",new String[]{Long.toString(id)})==0)throw new NotFoundException();
    }
    static ContentValues values(Ticket t) {
        ContentValues v=new ContentValues();v.put("movie",t.getMovie());v.put("cinema",t.getCinema());v.put("show_time",t.getShowTime());
        v.put("hall",t.getHall());v.put("seat",t.getSeat());v.put("customer",t.getCustomer());
        v.put("price_cents",t.getPriceCents());v.put("session_key",t.sessionKey());return v;
    }
    private Ticket map(Cursor c) {
        return new Ticket(c.getLong(c.getColumnIndexOrThrow("id")),text(c,"movie"),text(c,"cinema"),text(c,"show_time"),text(c,"hall"),
                c.getInt(c.getColumnIndexOrThrow("seat")),text(c,"customer"),c.getLong(c.getColumnIndexOrThrow("price_cents")));
    }
    private String text(Cursor c,String name){return c.getString(c.getColumnIndexOrThrow(name));}
}
