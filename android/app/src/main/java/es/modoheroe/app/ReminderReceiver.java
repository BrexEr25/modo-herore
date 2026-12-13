package es.modoheroe.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import org.json.JSONObject;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        String id = i.getStringExtra("id");
        if (id == null) id = "";
        if (id.equals("midnight")) { Widgets.updateAll(c); Reminders.schedule(c); return; }
        JSONObject s = Store.load(c);
        // si ya cumpliste hoy, no avisamos de la racha
        if (id.startsWith("streak:") && id.endsWith(Store.day(0)) && Store.activeToday(s)) { Widgets.updateAll(c); return; }
        Notif.show(c, i.getStringExtra("ti"), i.getStringExtra("b"), id.startsWith("streak") ? "streak" : id, id.startsWith("streak") ? "siguiente" : "siguiente");
        Widgets.updateAll(c);
    }
}
