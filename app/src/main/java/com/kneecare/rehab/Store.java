package com.kneecare.rehab;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/** Current session state plus everything saved on the device. */
final class Store {
    static final int N = Ex.N;

    static final class Rec {
        String key, date, session, notes;
        int count, pain;
        boolean swelling;
    }

    static final class Stats {
        int sessions, curStreak, bestStreak;
        float avgCompletion, avgPain;
        final HashMap<String, Float> dayComp = new HashMap<>();
        final HashMap<String, Float> dayPain = new HashMap<>();
    }

    final SharedPreferences prefs, settings;
    final SimpleDateFormat ymd = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    String date, session = "Morning";
    final boolean[] done = new boolean[N];
    int pain;
    boolean swelling;
    String notes = "";
    boolean dirty;

    Store(Context c) {
        prefs = c.getSharedPreferences("kneecare_rehab", Context.MODE_PRIVATE);
        settings = c.getSharedPreferences("kneecare_settings", Context.MODE_PRIVATE);
        date = today();
        load();
    }

    String today() { return ymd.format(new Date()); }
    boolean isToday() { return date.equals(today()); }
    String key() { return date + "_" + session; }

    // ----- current session -----
    void load() {
        JSONObject o;
        try { o = new JSONObject(prefs.getString(key(), "{}")); } catch (Exception e) { o = new JSONObject(); }
        JSONArray a = o.optJSONArray("completed");
        for (int i = 0; i < N; i++) done[i] = a != null && a.optBoolean(i, false);
        pain = o.optInt("pain", 0);
        swelling = o.optBoolean("swelling", false);
        notes = o.optString("notes", "");
        dirty = false;
    }

    int countDone() { int n = 0; for (boolean b : done) if (b) n++; return n; }

    void saveIfDirty() { if (dirty) save(); }

    void save() {
        try {
            JSONObject o = new JSONObject();
            JSONArray a = new JSONArray();
            for (boolean b : done) a.put(b);
            o.put("completed", a); o.put("pain", pain); o.put("swelling", swelling);
            o.put("notes", notes); o.put("date", date); o.put("session", session);
            o.put("count", countDone());
            prefs.edit().putString(key(), o.toString()).apply();
        } catch (Exception e) { }
        dirty = false;
    }

    void open(String d, String s) { saveIfDirty(); date = d; session = s; load(); }

    void remove(String key) {
        prefs.edit().remove(key).apply();
        if (key.equals(key())) { dirty = false; load(); }
    }

    // ----- history -----
    ArrayList<Rec> records() {
        ArrayList<Rec> out = new ArrayList<>();
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (!(e.getValue() instanceof String)) continue;
            try {
                JSONObject o = new JSONObject((String) e.getValue());
                String d = o.optString("date");
                if (d.length() == 0) continue;
                Rec r = new Rec();
                r.key = e.getKey(); r.date = d; r.session = o.optString("session", "Morning");
                r.count = o.optInt("count"); r.pain = o.optInt("pain");
                r.swelling = o.optBoolean("swelling"); r.notes = o.optString("notes", "");
                out.add(r);
            } catch (Exception ex) { }
        }
        Collections.sort(out, (a, b) -> b.key.compareTo(a.key));
        return out;
    }

    long dayNum(String d) {
        try {
            long t = ymd.parse(d).getTime();
            return (t + TimeZone.getDefault().getOffset(t)) / 86400000L;
        } catch (Exception e) { return 0; }
    }

    Stats stats() {
        saveIfDirty();
        Stats s = new Stats();
        ArrayList<Rec> rs = records();
        s.sessions = rs.size();
        float sum = 0, painSum = 0;
        HashMap<String, Float> pSum = new HashMap<>();
        HashMap<String, Integer> pCnt = new HashMap<>();
        Set<String> active = new HashSet<>();
        for (Rec r : rs) {
            float f = r.count / (float) N;
            sum += f; painSum += r.pain;
            Float b = s.dayComp.get(r.date);
            if (b == null || f > b) s.dayComp.put(r.date, f);
            Float ps = pSum.get(r.date);
            pSum.put(r.date, (ps == null ? 0f : ps) + r.pain);
            Integer pc = pCnt.get(r.date);
            pCnt.put(r.date, pc == null ? 1 : pc + 1);
            if (r.count > 0) active.add(r.date);
        }
        for (String d : pSum.keySet()) s.dayPain.put(d, pSum.get(d) / pCnt.get(d));
        if (s.sessions > 0) { s.avgCompletion = sum / s.sessions; s.avgPain = painSum / s.sessions; }

        ArrayList<Long> days = new ArrayList<>();
        for (String d : active) days.add(dayNum(d));
        Collections.sort(days);
        int run = 0, best = 0;
        long prev = -10;
        for (long d : days) {
            run = d == prev + 1 ? run + 1 : 1;
            if (run > best) best = run;
            prev = d;
        }
        s.bestStreak = best;
        long t = dayNum(today());
        if (!days.contains(t)) t--;
        int cur = 0;
        while (days.contains(t)) { cur++; t--; }
        s.curStreak = cur;
        return s;
    }

    String exportText() {
        StringBuilder b = new StringBuilder("KneeCare progress\n\nDate, Session, Exercises done, Pain, Swelling, Notes\n");
        ArrayList<Rec> rs = records();
        Collections.reverse(rs);
        for (Rec r : rs) {
            b.append(r.date).append(", ").append(r.session).append(", ").append(r.count).append("/").append(N)
                    .append(", ").append(r.pain).append("/10, ").append(r.swelling ? "yes" : "no");
            if (r.notes.length() > 0) b.append(", ").append(r.notes.replace('\n', ' '));
            b.append('\n');
        }
        return b.toString();
    }

    int sessionCount(String d, String sess) {
        saveIfDirty();
        try { return new JSONObject(prefs.getString(d + "_" + sess, "{}")).optInt("count", 0); } catch (Exception e) { return 0; }
    }

    String fmt(String ymdStr, String pattern) {
        try { return new SimpleDateFormat(pattern, Locale.getDefault()).format(ymd.parse(ymdStr)); } catch (Exception e) { return ymdStr; }
    }

    // ----- settings -----
    int themeMode() { return settings.getInt("theme", 0); }
    boolean welcomed() { return settings.getBoolean("welcomed", false); }
}
