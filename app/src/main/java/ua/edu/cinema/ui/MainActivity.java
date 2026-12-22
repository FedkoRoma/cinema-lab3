package ua.edu.cinema.ui;
import android.app.*;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;
import java.util.List;
import ua.edu.cinema.*;
import ua.edu.cinema.model.Ticket;

public final class MainActivity extends Activity implements TicketAdapter.Actions {
    private TicketAdapter adapter;private TextView stats,message;
    private CinemaApplication app;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);setContentView(R.layout.activity_main);Ui.insets(this,findViewById(R.id.root));
        app=(CinemaApplication)getApplication();stats=findViewById(R.id.stats);message=findViewById(R.id.message);
        adapter=new TicketAdapter(this,this);((ListView)findViewById(R.id.ticket_list)).setAdapter(adapter);
        findViewById(R.id.create_ticket).setOnClickListener(v->startActivity(new Intent(this,TicketActivity.class)));
        message.setOnClickListener(v->refresh());
    }
    @Override protected void onResume(){super.onResume();refresh();}
    private void refresh() {
        app.getWorker().execute(()->{
            try {
                List<Ticket> data=app.getDao().findAll();long sum=0;for(Ticket t:data)sum+=t.getPriceCents();final long total=sum;
                runOnUiThread(()->{if(!Ui.alive(this))return;adapter.replace(data);stats.setText("Квитків: "+data.size()+"   ·   "+Ui.money(total));
                    message.setText(R.string.empty);message.setVisibility(data.isEmpty()?View.VISIBLE:View.GONE);});
            } catch(RuntimeException e){Log.e("Cinema","Читання квитків",e);runOnUiThread(()->{if(!Ui.alive(this))return;
                message.setText("Не вдалося завантажити квитки. Торкніться, щоб повторити.");message.setVisibility(View.VISIBLE);});}
        });
    }
    @Override public void open(Ticket ticket,boolean edit) {
        startActivity(new Intent(this,TicketActivity.class).putExtra(TicketActivity.EXTRA_ID,ticket.getId())
                .putExtra(TicketActivity.EXTRA_MODE,edit?TicketActivity.EDIT:TicketActivity.VIEW));
    }
    @Override public void delete(Ticket ticket) {
        new AlertDialog.Builder(this).setTitle("Видалити квиток?").setMessage(ticket.getMovie()+" · місце "+ticket.getSeat()+"\nМісце знову стане доступним.")
                .setNegativeButton("Скасувати",null).setPositiveButton("Видалити",(dialog,which)->app.getWorker().execute(()->{
                    try {app.getDao().delete(ticket.getId());runOnUiThread(()->{if(!Ui.alive(this))return;Toast.makeText(this,"Квиток видалено",Toast.LENGTH_SHORT).show();refresh();});}
                    catch(RuntimeException e){Log.e("Cinema","Видалення квитка",e);runOnUiThread(()->{if(Ui.alive(this))Toast.makeText(this,"Не вдалося видалити квиток. Оновіть список.",Toast.LENGTH_LONG).show();});}
                })).show();
    }
}
