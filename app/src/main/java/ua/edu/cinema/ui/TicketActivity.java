package ua.edu.cinema.ui;
import android.app.*;
import android.os.Bundle;
import android.text.*;
import android.util.Log;
import android.view.View;
import android.widget.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import ua.edu.cinema.*;
import ua.edu.cinema.data.NotFoundException;
import ua.edu.cinema.model.*;

/** Один екран у трьох режимах: створення, перегляд, редагування. */
public final class TicketActivity extends Activity {
    public static final String EXTRA_ID="ticket_id",EXTRA_MODE="mode",VIEW="view",EDIT="edit",CREATE="create";
    private final int[] fieldIds={R.id.movie,R.id.cinema,R.id.show_time,R.id.hall,R.id.customer,R.id.seat,R.id.price};
    private final String[] fieldNames={"movie","cinema","show_time","hall","customer","seat","price"};
    private final EditText[] fields=new EditText[7];
    private long ticketId;private String mode;private boolean ready,busy,dirty,binding;
    private CinemaApplication app;private TextView error;
    private Future<Ticket> pendingSave;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);setContentView(R.layout.activity_ticket);Ui.insets(this,findViewById(R.id.root));
        app=(CinemaApplication)getApplication();error=findViewById(R.id.validation_error);
        ticketId=state==null?getIntent().getLongExtra(EXTRA_ID,0):state.getLong("id");
        mode=state==null?getIntent().getStringExtra(EXTRA_MODE):state.getString("mode");
        if(ticketId==0)mode=CREATE;else if(!EDIT.equals(mode)&&!VIEW.equals(mode))mode=VIEW;
        for(int i=0;i<fields.length;i++){
            fields[i]=findViewById(fieldIds[i]);fields[i].addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence s,int start,int count,int after){}
                public void onTextChanged(CharSequence s,int start,int before,int count){if(!binding&&ready&&!VIEW.equals(mode))dirty=true;}
                public void afterTextChanged(Editable s){}
            });
        }
        findViewById(R.id.back).setOnClickListener(v->onBackPressed());
        findViewById(R.id.save_ticket).setOnClickListener(v->save());
        findViewById(R.id.edit_ticket).setOnClickListener(v->{mode=EDIT;applyMode();});
        findViewById(R.id.choose_time).setOnClickListener(v->pickTime());
        if(state!=null&&state.getBoolean("ready")) {
            bindDraft(state.getStringArrayList("draft"));ready=true;dirty=state.getBoolean("dirty");applyMode();
            String savedError=state.getString("error","");if(!savedError.isEmpty()){error.setText(savedError);error.setVisibility(View.VISIBLE);}
        } else if(ticketId==0) {
            LocalDateTime time=LocalDateTime.now().plusDays(1).withHour(18).withMinute(0);
            bindDraft(new ArrayList<>(Arrays.asList("","Прем’єра",time.format(TicketValidator.INPUT_TIME),"Велика зала","","1","180.00")));
            ready=true;applyMode();
        } else {applyMode();load();}
        Object retained=getLastNonConfigurationInstance();
        if(retained instanceof Future<?>) {
            @SuppressWarnings("unchecked") Future<Ticket> operation=(Future<Ticket>)retained;
            pendingSave=operation;busy=true;applyMode();observeSave(operation);
        }
    }
    private void load() {
        app.getWorker().execute(()->{
            try {Ticket t=app.getDao().get(ticketId);runOnUiThread(()->{if(!Ui.alive(this))return;
                bindDraft(new ArrayList<>(Arrays.asList(t.getMovie(),t.getCinema(),LocalDateTime.parse(t.getShowTime()).format(TicketValidator.INPUT_TIME),
                        t.getHall(),t.getCustomer(),Integer.toString(t.getSeat()),String.format(Locale.ROOT,"%d.%02d",t.getPriceCents()/100,t.getPriceCents()%100))));
                ready=true;dirty=false;applyMode();});
            }catch(RuntimeException e){Log.e("Cinema","Завантаження квитка",e);runOnUiThread(()->{if(!Ui.alive(this))return;Toast.makeText(this,"Квиток не знайдено або недоступний",Toast.LENGTH_LONG).show();finish();});}
        });
    }
    private void applyMode() {
        ((TextView)findViewById(R.id.screen_title)).setText(CREATE.equals(mode)?"Новий квиток":(VIEW.equals(mode)?"Квиток #":"Редагування #")+ticketId);
        boolean enabled=ready&&!busy&&!VIEW.equals(mode);for(EditText field:fields)field.setEnabled(enabled);
        findViewById(R.id.choose_time).setVisibility(VIEW.equals(mode)?View.GONE:View.VISIBLE);
        findViewById(R.id.choose_time).setEnabled(enabled);
        findViewById(R.id.save_ticket).setVisibility(VIEW.equals(mode)?View.GONE:View.VISIBLE);
        findViewById(R.id.save_ticket).setEnabled(enabled);
        findViewById(R.id.edit_ticket).setVisibility(VIEW.equals(mode)?View.VISIBLE:View.GONE);
        findViewById(R.id.edit_ticket).setEnabled(ready&&!busy);
    }
    private ArrayList<String> draft(){ArrayList<String> result=new ArrayList<>();for(EditText field:fields)result.add(field.getText().toString());return result;}
    private void bindDraft(ArrayList<String> data){binding=true;for(int i=0;i<fields.length;i++)fields[i].setText(data.get(i));binding=false;}
    private void save() {
        if(!ready||busy||VIEW.equals(mode))return;
        for(EditText field:fields)field.setError(null);error.setVisibility(View.GONE);
        ArrayList<String> data=draft();final Ticket t;
        try {t=new TicketValidator().validate(ticketId,data.get(0),data.get(1),data.get(2),data.get(3),data.get(5),data.get(4),data.get(6));}
        catch(ValidationException e){showError(e);return;}
        busy=true;applyMode();
        pendingSave=app.getWorker().submit(()->app.getDao().save(t));observeSave(pendingSave);
    }
    private void observeSave(Future<Ticket> operation) {
        app.getWorker().execute(()->{
            try {operation.get();runOnUiThread(()->{if(!Ui.alive(this))return;pendingSave=null;dirty=false;Toast.makeText(this,"Квиток збережено",Toast.LENGTH_SHORT).show();finish();});}
            catch(InterruptedException e){Thread.currentThread().interrupt();}
            catch(ExecutionException e){Throwable cause=e.getCause();Log.e("Cinema","Збереження квитка",cause);runOnUiThread(()->{
                if(!Ui.alive(this))return;pendingSave=null;busy=false;applyMode();
                if(cause instanceof ValidationException)showError((ValidationException)cause);
                else {error.setText(cause instanceof NotFoundException?cause.getMessage():"Не вдалося зберегти квиток. Спробуйте ще раз.");error.setVisibility(View.VISIBLE);}
            });}
        });
    }
    @Override public Object onRetainNonConfigurationInstance(){return pendingSave;}
    private void showError(ValidationException e) {
        error.setText(e.getMessage());error.setVisibility(View.VISIBLE);
        for(int i=0;i<fieldNames.length;i++)if(fieldNames[i].equals(e.getField())){fields[i].setError(e.getMessage());fields[i].requestFocus();break;}
    }
    private void pickTime() {
        if(!ready||busy||VIEW.equals(mode))return;
        LocalDateTime initial;
        try{initial=LocalDateTime.parse(fields[2].getText().toString(),TicketValidator.INPUT_TIME);}catch(RuntimeException e){initial=LocalDateTime.now();}
        final LocalDateTime selected=initial;
        new DatePickerDialog(this,(picker,year,month,day)->new TimePickerDialog(this,(clock,hour,minute)->{
            fields[2].setText(LocalDateTime.of(year,month+1,day,hour,minute).format(TicketValidator.INPUT_TIME));
        },selected.getHour(),selected.getMinute(),true).show(),initial.getYear(),initial.getMonthValue()-1,initial.getDayOfMonth()).show();
    }
    @Override public void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);out.putLong("id",ticketId);out.putString("mode",mode);out.putBoolean("ready",ready);
        out.putBoolean("dirty",dirty);out.putStringArrayList("draft",draft());out.putString("error",error.getVisibility()==View.VISIBLE?error.getText().toString():"");
    }
    @Override public void onBackPressed() {
        if(busy)return;
        if(dirty&&!VIEW.equals(mode))new AlertDialog.Builder(this).setTitle("Відкинути зміни?").setMessage("Незбережені дані буде втрачено.")
                .setNegativeButton("Залишитися",null).setPositiveButton("Відкинути",(d,w)->finish()).show();
        else super.onBackPressed();
    }
}
