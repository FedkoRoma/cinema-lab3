package ua.edu.cinema;
import android.app.*;
import android.content.Intent;
import android.view.View;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import ua.edu.cinema.ui.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
@LooperMode(LooperMode.Mode.PAUSED)
@SQLiteMode(SQLiteMode.Mode.LEGACY)
public class TicketActivityTest {
    CinemaApplication app;
    @Before public void setup(){app=(CinemaApplication)RuntimeEnvironment.getApplication();app.deleteDatabase(ua.edu.cinema.data.TicketDatabase.NAME);app.getDao().findAll();}
    @After public void cleanup() throws Exception {drain();app.onTerminate();app.deleteDatabase(ua.edu.cinema.data.TicketDatabase.NAME);}
    private void drain() throws Exception {for(int i=0;i<3;i++){app.getWorker().submit(()->{}).get(10,TimeUnit.SECONDS);ShadowLooper.runUiThreadTasksIncludingDelayedTasks();}}
    private ActivityController<TicketActivity> form(String mode,long id){Intent intent=new Intent(app,TicketActivity.class).putExtra(TicketActivity.EXTRA_MODE,mode).putExtra(TicketActivity.EXTRA_ID,id);return Robolectric.buildActivity(TicketActivity.class,intent).setup();}
    private void field(Activity a,int id,String text){((EditText)a.findViewById(id)).setText(text);}
    @Test public void listLoadsAndOpensCreate() throws Exception {
        try(ActivityController<MainActivity> c=Robolectric.buildActivity(MainActivity.class).setup()){
            drain();assertEquals(3,((ListView)c.get().findViewById(R.id.ticket_list)).getAdapter().getCount());
            c.get().findViewById(R.id.create_ticket).performClick();Intent next=Shadows.shadowOf(c.get()).getNextStartedActivity();assertEquals(TicketActivity.class.getName(),next.getComponent().getClassName());
        }
    }
    @Test public void viewModeIsReadOnlyAndCanSwitchToEdit() throws Exception {
        try(ActivityController<TicketActivity> c=form(TicketActivity.VIEW,1)){
            drain();assertFalse(c.get().findViewById(R.id.movie).isEnabled());assertEquals(View.GONE,c.get().findViewById(R.id.save_ticket).getVisibility());
            assertEquals("Інтерстеллар",((EditText)c.get().findViewById(R.id.movie)).getText().toString());c.get().findViewById(R.id.edit_ticket).performClick();assertTrue(c.get().findViewById(R.id.movie).isEnabled());
        }
    }
    @Test public void createsFromForm() throws Exception {
        try(ActivityController<TicketActivity> c=form(TicketActivity.CREATE,0)){
            field(c.get(),R.id.movie,"Дюна");field(c.get(),R.id.customer,"Новий покупець");c.get().findViewById(R.id.save_ticket).performClick();drain();
            assertEquals(4,app.getDao().findAll().size());assertTrue(c.get().isFinishing());
        }
    }
    @Test public void invalidFormShowsFriendlyMessage(){
        try(ActivityController<TicketActivity> c=form(TicketActivity.CREATE,0)){
            c.get().findViewById(R.id.save_ticket).performClick();TextView error=c.get().findViewById(R.id.validation_error);
            assertEquals(View.VISIBLE,error.getVisibility());assertTrue(error.getText().toString().contains("фільму"));
        }
    }
    @Test public void rotationPreservesDraft(){
        try(ActivityController<TicketActivity> c=form(TicketActivity.CREATE,0)){
            field(c.get(),R.id.movie,"Незбережена назва");field(c.get(),R.id.customer,"Олена");c.recreate();
            assertEquals("Незбережена назва",((EditText)c.get().findViewById(R.id.movie)).getText().toString());assertEquals("Олена",((EditText)c.get().findViewById(R.id.customer)).getText().toString());
        }
    }
    @Test public void updatesFromForm() throws Exception {
        try(ActivityController<TicketActivity> c=form(TicketActivity.EDIT,1)){
            drain();field(c.get(),R.id.seat,"15");field(c.get(),R.id.customer,"Змінений покупець");c.get().findViewById(R.id.save_ticket).performClick();drain();
            assertEquals(15,app.getDao().get(1).getSeat());assertEquals("Змінений покупець",app.getDao().get(1).getCustomer());assertEquals(3,app.getDao().findAll().size());
        }
    }
    @Test public void deleteRequiresConfirmationAndCanBeCancelled() throws Exception {
        try(ActivityController<MainActivity> c=Robolectric.buildActivity(MainActivity.class).setup()){
            drain();ListView list=c.get().findViewById(R.id.ticket_list);View row=list.getAdapter().getView(0,null,list);
            row.findViewById(R.id.action_delete).performClick();AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();drain();assertEquals(3,app.getDao().findAll().size());
            row.findViewById(R.id.action_delete).performClick();dialog=ShadowAlertDialog.getLatestAlertDialog();dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();drain();assertEquals(2,app.getDao().findAll().size());
        }
    }
}

