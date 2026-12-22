package ua.edu.cinema.ui;
import android.content.Context;
import android.view.*;
import android.widget.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import ua.edu.cinema.R;
import ua.edu.cinema.model.Ticket;

final class TicketAdapter extends BaseAdapter {
    interface Actions {void open(Ticket ticket,boolean edit);void delete(Ticket ticket);}
    private final Context context;private final Actions actions;
    private List<Ticket> tickets=new ArrayList<>();
    TicketAdapter(Context context,Actions actions){this.context=context;this.actions=actions;}
    void replace(List<Ticket> data){tickets=new ArrayList<>(data);notifyDataSetChanged();}
    @Override public int getCount(){return tickets.size();}
    @Override public Ticket getItem(int position){return tickets.get(position);}
    @Override public long getItemId(int position){return getItem(position).getId();}
    @Override public boolean hasStableIds(){return true;}
    @Override public View getView(int position,View convertView,ViewGroup parent) {
        View row=convertView==null?LayoutInflater.from(context).inflate(R.layout.item_ticket,parent,false):convertView;
        Ticket t=getItem(position);
        set(row,R.id.ticket_number,"КВИТОК #"+t.getId());set(row,R.id.ticket_movie,t.getMovie());
        set(row,R.id.ticket_time,LocalDateTime.parse(t.getShowTime()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy · HH:mm")));
        set(row,R.id.ticket_place,t.getCinema()+" · "+t.getHall()+" · Місце "+t.getSeat());
        set(row,R.id.ticket_customer,t.getCustomer());set(row,R.id.ticket_price,Ui.money(t.getPriceCents()));
        row.findViewById(R.id.action_view).setOnClickListener(v->actions.open(t,false));
        row.findViewById(R.id.action_edit).setOnClickListener(v->actions.open(t,true));
        row.findViewById(R.id.action_delete).setOnClickListener(v->actions.delete(t));return row;
    }
    private void set(View row,int id,String value){((TextView)row.findViewById(id)).setText(value);}
}
