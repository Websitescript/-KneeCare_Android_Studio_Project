package com.kneecare.tracker;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MainActivity extends Activity {
    static final int N = 15;
    static final int M = -1, W = -2;

    final String[] names = {
        "Ankle toe movement","Knee press","Heel press","Heel slide","VMO strengthening",
        "Straight leg raise (SLR)","Side SLR","Hamstring curl","Prone SLR","Leg extension",
        "Half squats","Cycling","Cross trainer","Back & core strengthening","Walking (no treadmill)"
    };
    final String[] instructions = {
        "Point toes away, then pull them gently toward you. 15–20 repetitions.",
        "With leg straight, gently press the back of your knee into a towel. Hold 5 seconds.",
        "Press your heel down into the bed or floor. Hold 5 seconds.",
        "Slide your heel toward your buttocks, then slowly straighten your knee.",
        "Place a small rolled towel under the knee and gently press down. Hold 5 seconds.",
        "Lie on your back. Keep one knee bent; lift the other straight leg gently, then lower.",
        "Lie on your side and lift the top leg without rolling your hips.",
        "Lie on your stomach and bend your knee, bringing heel toward buttocks.",
        "Lie on your stomach and lift the straight leg slightly, then lower slowly.",
        "Sit upright and slowly straighten your knee within a comfortable range.",
        "Hold a stable support. Bend knees a little, keeping knees aligned over feet.",
        "Use a stationary cycle at low resistance if comfortable and approved.",
        "Use a cross trainer at a low, comfortable resistance if approved.",
        "Try a gentle bird-dog: extend opposite arm and leg while keeping your back steady.",
        "Walk on a flat, even surface at a comfortable pace. Avoid treadmill as instructed."
    };
    final String[] targets = {
        "15–20 reps","15 reps · hold 5 sec","15 reps · hold 5 sec","15 reps",
        "15 reps · hold 5 sec","10–15 reps","10–15 reps","10–15 reps","10–15 reps",
        "10–15 reps","8–10 reps","5–10 min","5–10 min","8–10 reps each side","5–15 min"
    };

    // views
    Pal p;
    FrameLayout root;
    ScrollView scroll;
    LinearLayout page;
    PillNavView nav;
    View topScrim, botScrim;
    DotRingView ring;
    TextView heroPct, heroLeft, listCount, painBig, painWord, saveBtn;
    View warnCard, noteCard;

    // state
    SharedPreferences prefs;
    String date, session = "Morning";
    int tab = 0;
    boolean[] done = new boolean[N];
    int pain;
    boolean swelling, dirty;
    String notes = "";
    int topInset, botInset, imeInset, leftInset, rightInset;

    final SimpleDateFormat ymd = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    // ---------- lifecycle ----------
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        p = new Pal(this);
        prefs = getSharedPreferences("kneecare", MODE_PRIVATE);
        date = ymd.format(new Date());
        if (b != null) {
            date = b.getString("date", date);
            session = b.getString("session", session);
            tab = b.getInt("tab", 0);
        }
        loadState();
        setupWindow();
        buildShell();
        render(false);
    }

    @Override protected void onSaveInstanceState(Bundle o) {
        super.onSaveInstanceState(o);
        o.putString("date", date); o.putString("session", session); o.putInt("tab", tab);
    }

    @Override protected void onPause() { saveIfDirty(); super.onPause(); }

    @Override public void onBackPressed() {
        if (tab != 0) { goTab(0); nav.select(0, true); } else super.onBackPressed();
    }

    // ---------- window / insets ----------
    void setupWindow() {
        android.view.Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            w.setNavigationBarContrastEnforced(false);
            w.setStatusBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                int m = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(p.night ? 0 : m, m);
            }
        } else {
            int f = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (!p.night) {
                f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) f |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            w.getDecorView().setSystemUiVisibility(f);
        }
    }

    void onInsets(WindowInsets ins) {
        if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets sb = ins.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            android.graphics.Insets ime = ins.getInsets(WindowInsets.Type.ime());
            topInset = sb.top; botInset = sb.bottom; leftInset = sb.left; rightInset = sb.right;
            imeInset = ime.bottom;
        } else {
            topInset = ins.getSystemWindowInsetTop();
            leftInset = ins.getSystemWindowInsetLeft(); rightInset = ins.getSystemWindowInsetRight();
            int all = ins.getSystemWindowInsetBottom(), stable = ins.getStableInsetBottom();
            botInset = stable; imeInset = all > stable ? all : 0;
        }
        applyInsets();
    }

    void applyInsets() {
        boolean kb = imeInset > botInset + dp(40);
        root.setPadding(leftInset, 0, rightInset, 0);
        scroll.setPadding(0, topInset, 0, kb ? imeInset + dp(16) : botInset + dp(110));
        FrameLayout.LayoutParams t = (FrameLayout.LayoutParams) topScrim.getLayoutParams();
        t.height = topInset + dp(14); topScrim.setLayoutParams(t);
        FrameLayout.LayoutParams bs = (FrameLayout.LayoutParams) botScrim.getLayoutParams();
        bs.height = botInset + dp(120); botScrim.setLayoutParams(bs);
        botScrim.setVisibility(kb ? View.GONE : View.VISIBLE);
        FrameLayout.LayoutParams nl = (FrameLayout.LayoutParams) nav.getLayoutParams();
        nl.bottomMargin = botInset + dp(14); nav.setLayoutParams(nl);
        nav.setVisibility(kb ? View.GONE : View.VISIBLE);
    }

    // ---------- shell ----------
    void buildShell() {
        root = new FrameLayout(this);
        root.setBackgroundColor(p.bg);
        scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(page, new FrameLayout.LayoutParams(M, W));
        root.addView(scroll, new FrameLayout.LayoutParams(M, M));

        topScrim = new View(this);
        topScrim.setBackground(fade(true));
        root.addView(topScrim, new FrameLayout.LayoutParams(M, dp(40), Gravity.TOP));
        botScrim = new View(this);
        botScrim.setBackground(fade(false));
        root.addView(botScrim, new FrameLayout.LayoutParams(M, dp(120), Gravity.BOTTOM));

        nav = new PillNavView(this, p, new String[]{"Today", "Check-in", "History"});
        int sw = getResources().getConfiguration().screenWidthDp;
        int navW = dp(Math.min(sw - 48, 360));
        FrameLayout.LayoutParams nl = new FrameLayout.LayoutParams(navW, dp(64), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        nl.bottomMargin = dp(14);
        root.addView(nav, nl);
        nav.select(tab, false);
        nav.setListener(i -> goTab(i));

        root.setOnApplyWindowInsetsListener((v, ins) -> { onInsets(ins); return ins; });
        setContentView(root);
        root.requestApplyInsets();
    }

    GradientDrawable fade(boolean top) {
        int a = Pal.alpha(p.bg, 245), z = Pal.alpha(p.bg, 0);
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                top ? new int[]{a, z} : new int[]{z, a});
    }

    void goTab(int i) {
        if (i == tab) return;
        saveIfDirty();
        tab = i;
        render(true);
    }

    void render(boolean animate) {
        View f = getCurrentFocus();
        if (f != null) f.clearFocus();
        page.removeAllViews();
        int sw = getResources().getConfiguration().screenWidthDp;
        int side = Math.max(dp(18), dp((sw - 640) / 2f));
        page.setPadding(side, dp(14), side, dp(8));
        if (tab == 0) buildToday();
        else if (tab == 1) buildCheckin();
        else buildHistory();
        scroll.scrollTo(0, 0);
        if (animate) {
            page.setAlpha(0f); page.setTranslationY(dp(12));
            page.animate().alpha(1f).translationY(0f).setDuration(260)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    // ---------- Today ----------
    void buildToday() {
        // brand header
        LinearLayout head = row();
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        head.addView(logo, new LinearLayout.LayoutParams(dp(46), dp(46)));
        LinearLayout tx = column();
        tx.addView(tv("KneeCare", 24, p.text, 2));
        tx.addView(tv("DAILY REHAB TRACKER", 10.5f, p.sub, 3), lp(W, W, 0, 3, 0, 0));
        head.addView(tx, lp(W, W, 12, 0, 0, 0));
        page.addView(head, lp(M, W, 2, 6, 0, 0));

        page.addView(dateBar(), lp(M, dp(54), 0, 18, 0, 0));
        page.addView(sessionSwitch(), lp(M, W, 0, 12, 0, 0));
        page.addView(hero(), lp(M, W, 0, 14, 0, 0));

        LinearLayout lab = row();
        lab.addView(tv("EXERCISES", 11, p.sub, 3), new LinearLayout.LayoutParams(0, W, 1));
        listCount = tv("", 11, p.sub, 3);
        lab.addView(listCount);
        page.addView(lab, lp(M, W, 4, 22, 4, 10));

        LinearLayout list = column();
        android.animation.LayoutTransition lt = new android.animation.LayoutTransition();
        lt.enableTransitionType(android.animation.LayoutTransition.CHANGING);
        list.setLayoutTransition(lt);
        for (int i = 0; i < N; i++) {
            View it = exerciseRow(i);
            list.addView(it, lp(M, W, 0, 0, 0, 10));
            it.setAlpha(0f); it.setTranslationY(dp(14));
            it.animate().alpha(1f).translationY(0f).setStartDelay(Math.min(i, 8) * 30L).setDuration(300)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
        page.addView(list, lp(M, W, 0, 0, 0, 0));
        updateHero(false);

        page.addView(safety(), lp(M, W, 4, 8, 4, 0));
    }

    View dateBar() {
        LinearLayout bar = row();
        bar.setBackground(rr(p.card, 20));
        TextView prev = tv("‹", 26, p.text, 1);
        prev.setGravity(Gravity.CENTER);
        prev.setOnClickListener(v -> { tick(v); shiftDate(-1); });
        bar.addView(prev, new LinearLayout.LayoutParams(dp(56), M));

        LinearLayout mid = column();
        mid.setGravity(Gravity.CENTER);
        mid.addView(tv(fmtDisplay(date), 16, p.text, 1));
        boolean isToday = date.equals(ymd.format(new Date()));
        mid.addView(tv(isToday ? "TODAY" : "TAP FOR TODAY", 9.5f, isToday ? p.accent : p.sub, 3), lp(W, W, 0, 3, 0, 0));
        mid.setOnClickListener(v -> openPicker());
        mid.setOnLongClickListener(v -> { jumpToday(); return true; });
        bar.addView(mid, new LinearLayout.LayoutParams(0, M, 1));

        TextView next = tv("›", 26, isToday ? Pal.alpha(p.sub, 90) : p.text, 1);
        next.setGravity(Gravity.CENTER);
        next.setOnClickListener(v -> { if (!isToday) { tick(v); shiftDate(1); } });
        bar.addView(next, new LinearLayout.LayoutParams(dp(56), M));
        if (!isToday) mid.setOnClickListener(v -> jumpToday());
        return bar;
    }

    void openPicker() {
        Calendar c = Calendar.getInstance();
        try { c.setTime(ymd.parse(date)); } catch (Exception e) { }
        DatePickerDialog d = new DatePickerDialog(this, (v, y, m, dd) ->
                switchTo(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, dd), session),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        d.getDatePicker().setMaxDate(System.currentTimeMillis());
        d.show();
    }

    void jumpToday() { switchTo(ymd.format(new Date()), session); }

    void shiftDate(int days) {
        Calendar c = Calendar.getInstance();
        try { c.setTime(ymd.parse(date)); } catch (Exception e) { }
        c.add(Calendar.DAY_OF_MONTH, days);
        String nd = ymd.format(c.getTime());
        if (nd.compareTo(ymd.format(new Date())) > 0) return;
        switchTo(nd, session);
    }

    void switchTo(String nd, String ns) {
        saveIfDirty();
        date = nd; session = ns;
        loadState();
        render(true);
    }

    View sessionSwitch() {
        LinearLayout box = row();
        box.setBackground(rr(p.card, 22));
        box.setPadding(dp(4), dp(4), dp(4), dp(4));
        String[] opts = {"Morning", "Evening"};
        for (String o : opts) {
            boolean on = o.equals(session);
            TextView t = tv(o, 14, on ? p.bg : p.sub, 1);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(12), 0, dp(12));
            if (on) t.setBackground(rr(p.text, 18));
            t.setOnClickListener(v -> { if (!o.equals(session)) { tick(v); switchTo(date, o); } });
            box.addView(t, new LinearLayout.LayoutParams(0, W, 1));
        }
        return box;
    }

    View hero() {
        LinearLayout h = row();
        h.setBackground(rr(p.heroBg, 28));
        h.setPadding(dp(14), dp(14), dp(20), dp(14));
        ring = new DotRingView(this, p, N);
        h.addView(ring, new LinearLayout.LayoutParams(W, W));
        LinearLayout c = column();
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.addView(tv(date.equals(ymd.format(new Date())) ? "TODAY'S PROGRESS" : "SESSION PROGRESS", 10.5f, p.heroSub, 3));
        heroPct = tv("0%", 44, p.heroText, 1);
        c.addView(heroPct, lp(W, W, 0, 6, 0, 0));
        heroLeft = tv("", 14, p.heroSub, 0);
        c.addView(heroLeft, lp(W, W, 0, 6, 0, 0));
        h.addView(c, lp(0, W, 8, 0, 0, 0));
        ((LinearLayout.LayoutParams) c.getLayoutParams()).weight = 1;
        return h;
    }

    void updateHero(boolean animate) {
        int n = countDone();
        if (ring != null) ring.set(n, animate);
        if (heroPct != null) heroPct.setText(Math.round(n * 100f / N) + "%");
        if (heroLeft != null) heroLeft.setText(n == N ? "All done. Great work." : n == 0 ? "Let's get moving." : (N - n) + " to go");
        if (listCount != null) listCount.setText(n + " / " + N);
    }

    View exerciseRow(int i) {
        LinearLayout item = column();
        item.setBackground(rr(p.card, 22));
        item.setPadding(dp(14), dp(12), dp(14), dp(12));
        android.animation.LayoutTransition lt = new android.animation.LayoutTransition();
        lt.enableTransitionType(android.animation.LayoutTransition.CHANGING);
        item.setLayoutTransition(lt);

        LinearLayout top = row();
        CheckView cv = new CheckView(this, p);
        cv.setChecked(done[i], false);
        top.addView(cv, new LinearLayout.LayoutParams(W, W));
        LinearLayout t = column();
        t.addView(tv(String.format(Locale.US, "%02d  ·  %s", i + 1, targets[i].toUpperCase(Locale.ROOT)), 10.5f, p.sub, 3));
        TextView name = tv(names[i], 16, done[i] ? p.sub : p.text, 1);
        name.setPaintFlags(done[i] ? name.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG : name.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        t.addView(name, lp(W, W, 0, 4, 0, 0));
        top.addView(t, lp(0, W, 12, 0, 6, 0));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
        TextView chev = tv("›", 22, p.sub, 1);
        chev.setRotation(90f);
        top.addView(chev, new LinearLayout.LayoutParams(dp(26), W));
        item.addView(top);

        TextView detail = tv(instructions[i], 13.5f, p.sub, 0);
        detail.setLineSpacing(0, 1.18f);
        detail.setVisibility(View.GONE);
        item.addView(detail, lp(M, W, 46, 10, 6, 2));

        cv.setListener(on -> {
            done[i] = on; dirty = true; saveIfDirty();
            name.setTextColor(on ? p.sub : p.text);
            name.setPaintFlags(on ? name.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG : name.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            tick(cv);
            updateHero(true);
        });
        item.setOnClickListener(v -> {
            boolean open = detail.getVisibility() == View.VISIBLE;
            detail.setVisibility(open ? View.GONE : View.VISIBLE);
            chev.animate().rotation(open ? 90f : 270f).setDuration(220).start();
        });
        return item;
    }

    // ---------- Check-in ----------
    void buildCheckin() {
        page.addView(tv("Check-in", 30, p.text, 2), lp(W, W, 2, 8, 0, 0));
        page.addView(tv((fmtDisplay(date) + "  ·  " + session).toUpperCase(), 10.5f, p.sub, 3), lp(W, W, 3, 8, 0, 0));

        // pain
        LinearLayout pc = column();
        pc.setBackground(rr(p.card, 26));
        pc.setPadding(dp(18), dp(18), dp(18), dp(14));
        pc.addView(tv("PAIN LEVEL", 10.5f, p.sub, 3));
        LinearLayout big = row();
        painBig = tv(String.valueOf(pain), 54, PainDotsView.tone(p, pain), 1);
        big.addView(painBig);
        LinearLayout side = column();
        side.addView(tv("/ 10", 14, p.sub, 3));
        painWord = tv(painWordFor(pain), 15, p.text, 1);
        side.addView(painWord, lp(W, W, 0, 4, 0, 0));
        big.addView(side, lp(W, W, 10, 8, 0, 0));
        pc.addView(big, lp(M, W, 0, 8, 0, 4));
        PainDotsView dots = new PainDotsView(this, p);
        dots.setValue(pain, false);
        dots.setListener(v -> {
            pain = v; dirty = true; saveIfDirty();
            painBig.setText(String.valueOf(v)); painBig.setTextColor(PainDotsView.tone(p, v));
            painWord.setText(painWordFor(v));
            updateWarn();
        });
        pc.addView(dots, new LinearLayout.LayoutParams(M, W));
        pc.addView(tv("0 = no pain  ·  10 = severe pain", 11.5f, p.sub, 0), lp(W, W, 0, 2, 0, 0));
        page.addView(pc, lp(M, W, 0, 18, 0, 0));

        // swelling
        LinearLayout sc = row();
        sc.setBackground(rr(p.card, 22));
        sc.setPadding(dp(18), dp(16), dp(16), dp(16));
        LinearLayout st = column();
        st.addView(tv("Swelling today", 16, p.text, 1));
        st.addView(tv("More puffiness than usual around the knee", 12.5f, p.sub, 0), lp(W, W, 0, 3, 0, 0));
        sc.addView(st, new LinearLayout.LayoutParams(0, W, 1));
        SwitchView sw = new SwitchView(this, p);
        sw.set(swelling, false);
        sw.setListener(on -> { swelling = on; dirty = true; saveIfDirty(); tick(sw); updateWarn(); });
        sc.addView(sw);
        page.addView(sc, lp(M, W, 0, 12, 0, 0));

        // warning
        LinearLayout wc = column();
        wc.setBackground(rr(Pal.alpha(p.accent, p.night ? 40 : 28), 20));
        wc.setPadding(dp(16), dp(14), dp(16), dp(14));
        wc.addView(tv("Take it easy", 14, p.accent, 2));
        wc.addView(tv("High pain or increasing swelling: don't force the exercises. Rest, and check with your physiotherapist or doctor.", 13, p.text, 0), lp(W, W, 0, 4, 0, 0));
        warnCard = wc;
        page.addView(wc, lp(M, W, 0, 12, 0, 0));
        updateWarn();

        // notes
        LinearLayout nc = column();
        nc.setBackground(rr(p.card, 22));
        nc.setPadding(dp(18), dp(16), dp(18), dp(10));
        nc.addView(tv("NOTES", 10.5f, p.sub, 3));
        EditText et = new EditText(this);
        et.setBackground(null);
        et.setTextColor(p.text); et.setHintTextColor(Pal.alpha(p.sub, 170));
        et.setTextSize(15);
        et.setHint("Stiffness, discomfort, walking or other observations…");
        et.setMinLines(3); et.setGravity(Gravity.TOP);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        et.setPadding(0, dp(8), 0, dp(8));
        et.setText(notes);
        et.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) { String n = s.toString(); if (!n.equals(notes)) { notes = n; dirty = true; } }
        });
        et.setOnFocusChangeListener((v, f) -> {
            if (f) v.postDelayed(() -> scroll.smoothScrollTo(0, Math.max(0, noteCard.getTop() - dp(90))), 350);
            else saveIfDirty();
        });
        nc.addView(et, new LinearLayout.LayoutParams(M, W));
        noteCard = nc;
        page.addView(nc, lp(M, W, 0, 12, 0, 0));

        // save
        saveBtn = tv("Save session", 16, p.bg, 2);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setBackground(rr(p.text, 28));
        saveBtn.setOnClickListener(v -> {
            dirty = true; saveIfDirty(); tick(v);
            saveBtn.setText("Saved");
            saveBtn.postDelayed(() -> { if (saveBtn != null) saveBtn.setText("Save session"); }, 1400);
            Toast.makeText(this, "Session saved on this device", Toast.LENGTH_SHORT).show();
        });
        page.addView(saveBtn, lp(M, dp(56), 0, 14, 0, 0));
        page.addView(safety(), lp(M, W, 4, 16, 4, 0));
    }

    void updateWarn() { if (warnCard != null) warnCard.setVisibility(pain >= 7 || swelling ? View.VISIBLE : View.GONE); }

    String painWordFor(int v) {
        if (v == 0) return "No pain";
        if (v <= 3) return "Mild";
        if (v <= 6) return "Moderate";
        if (v <= 8) return "Severe";
        return "Very severe";
    }

    // ---------- History ----------
    void buildHistory() {
        saveIfDirty();
        page.addView(tv("History", 30, p.text, 2), lp(W, W, 2, 8, 0, 0));
        page.addView(tv("YOUR SAVED SESSIONS", 10.5f, p.sub, 3), lp(W, W, 3, 8, 0, 0));

        ArrayList<String> keys = new ArrayList<>();
        Map<String, JSONObject> recs = new HashMap<>();
        for (String k : prefs.getAll().keySet()) {
            try {
                Object v = prefs.getAll().get(k);
                if (!(v instanceof String)) continue;
                JSONObject o = new JSONObject((String) v);
                if (o.optString("date").length() == 0) continue;
                keys.add(k); recs.put(k, o);
            } catch (Exception e) { }
        }
        Collections.sort(keys, Collections.reverseOrder());

        // stats
        int sessions = keys.size();
        float sum = 0;
        Map<String, Integer> best = new HashMap<>();
        Set<String> active = new HashSet<>();
        for (String k : keys) {
            JSONObject o = recs.get(k);
            int c = o.optInt("count");
            sum += c / (float) N;
            String d = o.optString("date");
            Integer b0 = best.get(d);
            if (b0 == null || c > b0) best.put(d, c);
            if (c > 0) active.add(d);
        }
        int avg = sessions == 0 ? 0 : Math.round(sum * 100f / sessions);
        int streak = streak(active);

        LinearLayout stats = row();
        stats.addView(stat(String.valueOf(sessions), "SESSIONS"), lp(0, W, 0, 0, 5, 0));
        stats.addView(stat(String.valueOf(streak), "DAY STREAK"), lp(0, W, 5, 0, 5, 0));
        stats.addView(stat(avg + "%", "AVG DONE"), lp(0, W, 5, 0, 0, 0));
        for (int i = 0; i < 3; i++) ((LinearLayout.LayoutParams) stats.getChildAt(i).getLayoutParams()).weight = 1;
        page.addView(stats, lp(M, W, 0, 18, 0, 0));

        // chart
        LinearLayout cc = column();
        cc.setBackground(rr(p.card, 24));
        cc.setPadding(dp(18), dp(16), dp(18), dp(12));
        cc.addView(tv("LAST 7 DAYS  ·  BEST SESSION EACH DAY", 10.5f, p.sub, 3));
        float[] vals = new float[7]; String[] labs = new String[7];
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -6);
        SimpleDateFormat wd = new SimpleDateFormat("EEE", Locale.getDefault());
        for (int i = 0; i < 7; i++) {
            Integer b0 = best.get(ymd.format(cal.getTime()));
            vals[i] = b0 == null ? 0f : b0 / (float) N;
            String w = wd.format(cal.getTime()).toUpperCase();
            labs[i] = w.substring(0, Math.min(2, w.length()));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        BarChartView chart = new BarChartView(this, p);
        cc.addView(chart, lp(M, W, 0, 10, 0, 0));
        chart.setData(vals, labs, 6);
        page.addView(cc, lp(M, W, 0, 12, 0, 0));

        // list
        LinearLayout lab = row();
        lab.addView(tv("SESSIONS", 11, p.sub, 3), new LinearLayout.LayoutParams(0, W, 1));
        lab.addView(tv("TAP TO OPEN · HOLD TO DELETE", 9.5f, Pal.alpha(p.sub, 190), 3));
        page.addView(lab, lp(M, W, 4, 22, 4, 10));

        if (keys.isEmpty()) {
            LinearLayout e = column();
            e.setBackground(rr(p.card, 22));
            e.setPadding(dp(20), dp(28), dp(20), dp(28));
            e.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView t = tv("No sessions yet", 16, p.text, 1);
            t.setGravity(Gravity.CENTER);
            e.addView(t);
            TextView s = tv("Tick off some exercises on the Today tab and they'll show up here.", 13, p.sub, 0);
            s.setGravity(Gravity.CENTER);
            e.addView(s, lp(W, W, 0, 6, 0, 0));
            page.addView(e, lp(M, W, 0, 0, 0, 0));
        }
        for (String k : keys) {
            JSONObject o = recs.get(k);
            page.addView(historyCard(k, o), lp(M, W, 0, 0, 0, 10));
        }
    }

    View stat(String value, String label) {
        LinearLayout c = column();
        c.setBackground(rr(p.card, 22));
        c.setPadding(dp(14), dp(14), dp(10), dp(14));
        c.addView(tv(value, 26, p.text, 1));
        c.addView(tv(label, 9.5f, p.sub, 3), lp(W, W, 0, 6, 0, 0));
        return c;
    }

    View historyCard(String key, JSONObject o) {
        final String d = o.optString("date"), s = o.optString("session", "Morning");
        int count = o.optInt("count"), pn = o.optInt("pain");
        LinearLayout c = row();
        c.setBackground(rr(p.card, 22));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout l = column();
        l.addView(tv(fmtShort(d), 17, p.text, 1));
        String meta = s.toUpperCase() + "  ·  PAIN " + pn + "/10" + (o.optBoolean("swelling") ? "  ·  SWELLING" : "");
        l.addView(tv(meta, 10, PainDotsView.tone(p, pn), 3), lp(W, W, 0, 5, 0, 0));
        c.addView(l, new LinearLayout.LayoutParams(0, W, 1));
        LinearLayout r = column();
        r.setGravity(Gravity.END);
        TextView cnt = tv(count + "/" + N, 17, p.text, 1);
        cnt.setGravity(Gravity.END);
        r.addView(cnt);
        FrameLayout track = new FrameLayout(this);
        track.setBackground(rr(p.night ? 0xFF2A2A2A : 0xFFEAEAEA, 4));
        View fill = new View(this);
        fill.setBackground(rr(count >= N ? p.teal : p.accent, 4));
        track.addView(fill, new FrameLayout.LayoutParams(Math.max(dp(6), Math.round(dp(64) * count / (float) N)), M));
        r.addView(track, lp(dp(64), dp(6), 0, 8, 0, 0));
        c.addView(r);

        c.setOnClickListener(v -> {
            saveIfDirty();
            date = d; session = s; loadState();
            tab = 0; nav.select(0, true); render(true);
        });
        c.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete session?")
                    .setMessage(fmtShort(d) + " · " + s + " will be removed from this device.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete", (dlg, w) -> {
                        prefs.edit().remove(key).apply();
                        if (d.equals(date) && s.equals(session)) { dirty = false; loadState(); }
                        render(false);
                    }).show();
            return true;
        });
        return c;
    }

    int streak(Set<String> active) {
        Calendar c = Calendar.getInstance();
        if (!active.contains(ymd.format(c.getTime()))) c.add(Calendar.DAY_OF_MONTH, -1);
        int n = 0;
        while (active.contains(ymd.format(c.getTime()))) { n++; c.add(Calendar.DAY_OF_MONTH, -1); }
        return n;
    }

    View safety() {
        TextView t = tv("Follow your physiotherapist's plan. Don't force painful movements. Stop and seek clinical advice if pain or swelling increases. This app does not replace medical advice.", 11.5f, p.sub, 0);
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    // ---------- state ----------
    String key() { return date + "_" + session; }

    JSONObject current() {
        try { return new JSONObject(prefs.getString(key(), "{}")); } catch (Exception e) { return new JSONObject(); }
    }

    void loadState() {
        JSONObject o = current();
        JSONArray a = o.optJSONArray("completed");
        for (int i = 0; i < N; i++) done[i] = a != null && a.optBoolean(i, false);
        pain = o.optInt("pain", 0);
        swelling = o.optBoolean("swelling", false);
        notes = o.optString("notes", "");
        dirty = false;
    }

    int countDone() { int n = 0; for (boolean b : done) if (b) n++; return n; }

    void saveIfDirty() {
        if (!dirty) return;
        try {
            JSONObject o = new JSONObject();
            JSONArray a = new JSONArray();
            for (boolean b : done) a.put(b);
            o.put("completed", a); o.put("pain", pain); o.put("swelling", swelling);
            o.put("notes", notes); o.put("date", date); o.put("session", session); o.put("count", countDone());
            prefs.edit().putString(key(), o.toString()).apply();
        } catch (Exception e) { }
        dirty = false;
    }

    // ---------- helpers ----------
    int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    String fmtDisplay(String ymdStr) {
        try { return new SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(ymd.parse(ymdStr)); }
        catch (Exception e) { return ymdStr; }
    }

    String fmtShort(String ymdStr) {
        try { return new SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(ymd.parse(ymdStr)); }
        catch (Exception e) { return ymdStr; }
    }

    void tick(View v) {
        v.performHapticFeedback(Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY);
    }

    GradientDrawable rr(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }

    LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    LinearLayout.LayoutParams lp(int w, int h, float l, float t, float r, float b) {
        LinearLayout.LayoutParams x = new LinearLayout.LayoutParams(w, h);
        x.setMargins(dp(l), dp(t), dp(r), dp(b));
        return x;
    }

    /** style: 0 regular, 1 medium, 2 bold, 3 mono caps label */
    TextView tv(String s, float sp, int color, int style) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color);
        t.setIncludeFontPadding(false);
        if (style == 1) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        else if (style == 2) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        else if (style == 3) { t.setTypeface(Typeface.MONOSPACE); t.setLetterSpacing(0.1f); }
        return t;
    }
}
