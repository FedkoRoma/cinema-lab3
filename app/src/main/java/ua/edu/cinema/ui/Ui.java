package ua.edu.cinema.ui;
import android.app.Activity;
import android.view.*;
import java.util.Locale;

final class Ui {
    private Ui(){}
    static void insets(Activity activity,View root) {
        // Також враховує системні панелі в Android 15 з edge-to-edge.
        root.setOnApplyWindowInsetsListener((view,insets)->{
            view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });root.requestApplyInsets();
    }
    static String money(long cents){return String.format(Locale.ROOT,"%d,%02d грн",cents/100,cents%100);}
    static boolean alive(Activity activity){return !activity.isFinishing()&&!activity.isDestroyed();}
}
