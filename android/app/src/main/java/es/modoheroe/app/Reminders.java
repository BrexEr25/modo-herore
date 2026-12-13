package es.modoheroe.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

/** Programa los avisos que envía la web (horas absolutas) y un refresco de widgets a medianoche. */
public class Reminders {
    static final int MAX = 60;

    static PendingIntent pi(Context c, int code, Intent i) {
        return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void at(Context c, long when, PendingIntent p) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
            else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
        }
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        int prev = Store.prefs(c).getInt("remCount", 0);
        for (int k = 0; k < prev; k++) am.cancel(pi(c, 100 + k, new Intent(c, ReminderReceiver.class)));
        JSONObject s = Store.load(c);
        JSONArray rem = s.optJSONArray("rem");
        int n = 0;
        long now = System.currentTimeMillis();
        if (rem != null) {
            for (int k = 0; k < rem.length() && n < MAX; k++) {
                JSONObject r = rem.optJSONObject(k);
                if (r == null || r.optLong("at") <= now) continue;
                Intent i = new Intent(c, ReminderReceiver.class);
                i.putExtra("id", r.optString("id"));
                i.putExtra("ti", r.optString("ti"));
                i.putExtra("b", r.optString("b"));
                at(c, r.optLong("at"), pi(c, 100 + n, i));
                n++;
            }
        }
        Store.prefs(c).edit().putInt("remCount", n).apply();
        // refresco de widgets justo después de medianoche
        Calendar k = Calendar.getInstance();
        k.add(Calendar.DAY_OF_YEAR, 1);
        k.set(Calendar.HOUR_OF_DAY, 0); k.set(Calendar.MINUTE, 1); k.set(Calendar.SECOND, 0);
        Intent m = new Intent(c, ReminderReceiver.class);
        m.putExtra("id", "midnight");
        AlarmManager a2 = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        a2.set(AlarmManager.RTC, k.getTimeInMillis(), pi(c, 99, m));
    }
}
