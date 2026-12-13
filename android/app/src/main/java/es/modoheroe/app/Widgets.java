package es.modoheroe.app;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

public class Widgets {
    static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (Class<?> k : new Class<?>[]{StreakWidget.class, NextWidget.class, QuickWidget.class}) {
            int[] ids = m.getAppWidgetIds(new ComponentName(c, k));
            if (ids.length == 0) continue;
            for (int id : ids) {
                RemoteViews v = k == StreakWidget.class ? streak(c) : k == NextWidget.class ? next(c) : quick(c);
                m.updateAppWidget(id, v);
            }
        }
    }

    static String statusLine(JSONObject s, int st) {
        if (s.length() == 0) return "Abre la app para empezar";
        if (Store.activeToday(s)) return "Hoy ya has cumplido";
        if (st > 0) return "¡Haz algo hoy o peligra!";
        return "Empieza tu racha hoy";
    }

    static RemoteViews streak(Context c) {
        JSONObject s = Store.load(c);
        int st = Store.streak(s);
        boolean done = Store.activeToday(s);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_streak);
        v.setTextViewText(R.id.w_num, String.valueOf(st));
        v.setTextViewText(R.id.w_lbl, st == 1 ? "día de racha" : "días de racha");
        v.setTextViewText(R.id.w_state, statusLine(s, st));
        v.setTextColor(R.id.w_state, done ? 0xFF1E8E5A : (st > 0 ? 0xFFE8432A : 0xFF6B5A4E));
        v.setImageViewResource(R.id.w_icon, done ? R.drawable.ic_flame : R.drawable.ic_flame_off);
        v.setOnClickPendingIntent(R.id.w_root, Notif.open(c, st > 0 && !done ? "siguiente" : "", 3001));
        return v;
    }

    /** Devuelve [nombre, hora, pendientes, hechas, total]. */
    static String[] nextTask(JSONObject s) {
        JSONArray l = Store.todayList(s);
        if (l == null) return null;
        String now = Store.nowHM();
        String name = null, time = "";
        int done = 0, total = l.length();
        String lateName = null, lateTime = "";
        for (int i = 0; i < l.length(); i++) {
            JSONObject a = l.optJSONObject(i);
            if (a == null) continue;
            if (a.optInt("d") == 1) { done++; continue; }
            String t = a.optString("t", "");
            if (t.isEmpty() || t.compareTo(now) >= 0) { if (name == null) { name = a.optString("n"); time = t; } }
            else { lateName = a.optString("n"); lateTime = t; }
        }
        if (name == null && lateName != null) { name = lateName; time = lateTime + " · con retraso"; }
        return new String[]{name, time, String.valueOf(total - done), String.valueOf(done), String.valueOf(total)};
    }

    static RemoteViews next(Context c) {
        JSONObject s = Store.load(c);
        int st = Store.streak(s);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_next);
        v.setTextViewText(R.id.w_num, String.valueOf(st));
        v.setImageViewResource(R.id.w_icon, Store.activeToday(s) ? R.drawable.ic_flame : R.drawable.ic_flame_off);
        if (s.length() == 0) {
            v.setTextViewText(R.id.w_lvl, "Modo Héroe");
            v.setTextViewText(R.id.w_task, "Abre la app para empezar tu aventura");
            v.setTextViewText(R.id.w_time, "");
            v.setTextViewText(R.id.w_count, "");
            v.setProgressBar(R.id.w_bar, 100, 0, false);
        } else {
            v.setTextViewText(R.id.w_lvl, "Nv " + s.optInt("level", 1) + " · " + s.optString("title", ""));
            v.setProgressBar(R.id.w_bar, 100, s.optInt("pct", 0), false);
            String[] n = nextTask(s);
            if (n == null) {
                v.setTextViewText(R.id.w_task, "Abre la app para ver tu plan de hoy");
                v.setTextViewText(R.id.w_time, "");
                v.setTextViewText(R.id.w_count, "");
            } else if (n[0] == null) {
                v.setTextViewText(R.id.w_task, n[4].equals("0") ? "Hoy no tienes nada fijo. ¿Una misión rápida?" : "¡Todo hecho hoy! Eres imparable");
                v.setTextViewText(R.id.w_time, "");
                v.setTextViewText(R.id.w_count, n[3] + "/" + n[4] + " hoy");
            } else {
                v.setTextViewText(R.id.w_task, n[0]);
                v.setTextViewText(R.id.w_time, n[1].isEmpty() ? "Cuando quieras hoy" : "A las " + n[1]);
                v.setTextViewText(R.id.w_count, n[3] + "/" + n[4] + " hoy");
            }
        }
        v.setViewVisibility(R.id.w_time, View.VISIBLE);
        v.setOnClickPendingIntent(R.id.w_root, Notif.open(c, "", 3101));
        v.setOnClickPendingIntent(R.id.w_go, Notif.open(c, "siguiente", 3102));
        v.setOnClickPendingIntent(R.id.w_scroll, Notif.open(c, "antiscroll", 3103));
        return v;
    }

    static RemoteViews quick(Context c) {
        JSONObject s = Store.load(c);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_quick);
        v.setTextViewText(R.id.w_num, String.valueOf(Store.streak(s)));
        v.setImageViewResource(R.id.w_icon, Store.activeToday(s) ? R.drawable.ic_flame : R.drawable.ic_flame_off);
        v.setOnClickPendingIntent(R.id.q_streak, Notif.open(c, "progreso", 3201));
        v.setOnClickPendingIntent(R.id.q_next, Notif.open(c, "siguiente", 3202));
        v.setOnClickPendingIntent(R.id.q_scroll, Notif.open(c, "antiscroll", 3203));
        v.setOnClickPendingIntent(R.id.q_coach, Notif.open(c, "coach", 3204));
        return v;
    }
}
