package es.modoheroe.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Copia mínima del estado que la web envía para widgets y avisos. */
public class Store {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("mh", Context.MODE_PRIVATE); }

    static void save(Context c, String json) { prefs(c).edit().putString("state", json).apply(); }

    static JSONObject load(Context c) {
        try { return new JSONObject(prefs(c).getString("state", "{}")); } catch (Exception e) { return new JSONObject(); }
    }

    static String day(int offset) {
        Calendar k = Calendar.getInstance();
        k.add(Calendar.DAY_OF_YEAR, offset);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(k.getTime());
    }

    static String nowHM() { return new SimpleDateFormat("HH:mm", Locale.US).format(new Date()); }

    /** Lista del plan de hoy, si la web la envió. */
    static JSONArray todayList(JSONObject s) {
        JSONObject d = s.optJSONObject("days");
        if (d == null) return null;
        return d.optJSONArray(day(0));
    }

    static boolean activeToday(JSONObject s) { return day(0).equals(s.optString("lastActive")); }

    /** Racha visible: si faltan dos días seguidos o más, se considera perdida (salvo escudos). */
    static int streak(JSONObject s) {
        int st = s.optInt("streak", 0);
        String la = s.optString("lastActive", "");
        if (st <= 0 || la.isEmpty()) return st;
        if (la.compareTo(day(-2)) < 0 && s.optInt("shields", 0) <= 0) return 0;
        return st;
    }
}
