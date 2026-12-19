package com.kneecare.rehab;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

/** All screens. Each returns the scrolling content; headers and footers are set on the activity. */
final class Screens {
    private Screens() { }
    static final int M = -1, W = -2;
    private static final String[] MONTHS_UNUSED = {};

    // ================= shared parts =================
    static void tick(View v) {
        v.performHapticFeedback(android.os.Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY);
    }

    static LinearLayout page(MainActivity a) {
        LinearLayout l = a.ui.col();
        l.setPadding(a.ui.side, a.ui.dp(14), a.ui.side, a.ui.dp(20));
        return l;
    }

    static TextView label(MainActivity a, String s) {
        return a.ui.tv(s, 15, a.p.text, 2);
    }

    static View dateBar(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p; Store s = a.store;
        LinearLayout bar = ui.row();
        bar.setBackground(ui.rr(p.card, 16));
        bar.setElevation(ui.dp(2));
        FrameLayout prev = new FrameLayout(a);
        IconView pi = ui.icon(IconView.CHEV, 22, p.blue); pi.setRotation(180f);
        prev.addView(pi, new FrameLayout.LayoutParams(W, W, Gravity.CENTER));
        prev.setOnClickListener(v -> { tick(v); shift(a, -1); });
        bar.addView(prev, new LinearLayout.LayoutParams(ui.dp(52), ui.dp(50)));
        LinearLayout mid = ui.row();
        mid.setGravity(Gravity.CENTER);
        mid.addView(ui.icon(IconView.CAL, 20, p.blue));
        mid.addView(ui.tv(s.fmt(s.date, "EEE, MMM d, yyyy"), 15, p.text, 1), ui.lp(W, W, 8, 0, 0, 0));
        mid.setOnClickListener(v -> openPicker(a));
        bar.addView(mid, new LinearLayout.LayoutParams(0, M, 1f));
        FrameLayout next = new FrameLayout(a);
        boolean today = s.isToday();
        next.addView(ui.icon(IconView.CHEV, 22, today ? Pal.alpha(p.sub, 90) : p.blue), new FrameLayout.LayoutParams(W, W, Gravity.CENTER));
        next.setOnClickListener(v -> { if (!s.isToday()) { tick(v); shift(a, 1); } });
        bar.addView(next, new LinearLayout.LayoutParams(ui.dp(52), ui.dp(50)));
        return bar;
    }

    static void shift(MainActivity a, int days) {
        Store s = a.store;
        Calendar c = Calendar.getInstance();
        try { c.setTime(s.ymd.parse(s.date)); } catch (Exception e) { }
        c.add(Calendar.DAY_OF_MONTH, days);
        String nd = s.ymd.format(c.getTime());
        if (nd.compareTo(s.today()) > 0) return;
        s.open(nd, s.session);
        a.render(true);
    }

    static void openPicker(MainActivity a) {
        Store s = a.store;
        Calendar c = Calendar.getInstance();
        try { c.setTime(s.ymd.parse(s.date)); } catch (Exception e) { }
        DatePickerDialog d = new DatePickerDialog(a, (v, y, m, dd) -> {
            s.open(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, dd), s.session);
            a.render(true);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        d.getDatePicker().setMaxDate(System.currentTimeMillis());
        d.show();
    }

    static View sessionTabs(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p; Store s = a.store;
        LinearLayout box = ui.row();
        box.setBackground(ui.rr(p.soft, 22));
        box.setPadding(ui.dp(4), ui.dp(4), ui.dp(4), ui.dp(4));
        String[] opts = {"Morning", "Evening"};
        for (int i = 0; i < 2; i++) {
            final String o = opts[i];
            boolean on = o.equals(s.session);
            LinearLayout t = ui.row();
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, ui.dp(11), 0, ui.dp(11));
            if (on) t.setBackground(ui.rr(p.blue, 18));
            int col = on ? 0xFFFFFFFF : p.sub;
            t.addView(ui.icon(i == 0 ? IconView.SUN : IconView.MOON, 20, on ? 0xFFFFD866 : col));
            t.addView(ui.tv(o, 15, col, 1), ui.lp(W, W, 8, 0, 0, 0));
            t.setOnClickListener(v -> {
                if (!o.equals(s.session)) { tick(v); s.open(s.date, o); a.render(true); }
            });
            box.addView(t, new LinearLayout.LayoutParams(0, W, 1f));
        }
        return box;
    }

    static void days(MainActivity a, int n, Store.Stats st, float[] comp, float[] pain, String[] labs) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -(n - 1));
        for (int i = 0; i < n; i++) {
            String d = a.store.ymd.format(c.getTime());
            Float v = st.dayComp.get(d), pn = st.dayPain.get(d);
            comp[i] = v == null ? -1f : v;
            pain[i] = pn == null ? -1f : pn;
            labs[i] = n <= 7 ? a.store.fmt(d, "EEE") : String.valueOf(c.get(Calendar.DAY_OF_MONTH));
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    // ================= welcome =================
    static View welcome(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p;
        LinearLayout l = ui.col();
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        l.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                p.night ? new int[]{0xFF0F2A55, p.bg} : new int[]{0xFFCFE4FA, 0xFFF5FAFF}));
        l.setPadding(ui.side + ui.dp(12), a.topInset + ui.dp(70), ui.side + ui.dp(12), a.botInset + ui.dp(28));
        LogoView logo = new LogoView(a, true);
        l.addView(logo, new LinearLayout.LayoutParams(ui.dp(116), ui.dp(116)));
        l.addView(ui.tv("KneeCare", 40, p.text, 2), ui.lp(W, W, 0, 22, 0, 0));
        l.addView(ui.tv("Knee Rehabilitation Tracker", 17, p.text, 1), ui.lp(W, W, 0, 8, 0, 0));
        l.addView(ui.tv("Move Better. Live Healthier.", 16, p.blue, 1), ui.lp(W, W, 0, 10, 0, 0));
        LinearLayout feats = ui.col();
        String[] f = {"15 guided exercises with instructions", "Daily tracker with pain and swelling", "Progress charts and reminders"};
        for (String s : f) {
            LinearLayout r = ui.row();
            r.addView(ui.icon(IconView.CHECK, 18, p.green));
            r.addView(ui.tv(s, 14.5f, p.text, 0), ui.lp(W, W, 10, 0, 0, 0));
            feats.addView(r, ui.lp(W, W, 0, 6, 0, 6));
        }
        l.addView(feats, ui.lp(W, W, 0, 34, 0, 0));
        View spacer = new View(a);
        l.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1f));
        TextView go = ui.button("Get Started", p.blue, 0xFFFFFFFF, 56);
        go.setOnClickListener(v -> {
            a.store.settings.edit().putBoolean("welcomed", true).apply();
            a.tab(MainActivity.HOME);
        });
        l.addView(go, new LinearLayout.LayoutParams(M, W));
        l.setMinimumHeight(a.getResources().getDisplayMetrics().heightPixels);
        return l;
    }

    // ================= home =================
    static View home(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p; Store s = a.store;
        LinearLayout page = ui.col();
        LinearLayout hero = ui.col();
        float r = ui.dp(28);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{p.navy, p.night ? 0xFF14407F : 0xFF1565C0});
        g.setCornerRadii(new float[]{0, 0, 0, 0, r, r, r, r});
        hero.setBackground(g);
        hero.setPadding(ui.side, a.topInset + ui.dp(16), ui.side, ui.dp(24));
        LinearLayout top = ui.row();
        top.addView(new LogoView(a, true), new LinearLayout.LayoutParams(ui.dp(50), ui.dp(50)));
        LinearLayout t = ui.col();
        t.addView(ui.tv("KneeCare", 24, 0xFFFFFFFF, 2));
        t.addView(ui.tv("Rehabilitation Tracker", 13.5f, 0xCCFFFFFF, 0), ui.lp(W, W, 0, 3, 0, 0));
        top.addView(t, ui.lp(0, W, 12, 0, 0, 0));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
        FrameLayout gear = new FrameLayout(a);
        gear.addView(ui.icon(IconView.GEAR, 26, 0xFFFFFFFF), new FrameLayout.LayoutParams(W, W, Gravity.CENTER));
        gear.setOnClickListener(v -> a.go(MainActivity.SETTINGS, 0));
        top.addView(gear, new LinearLayout.LayoutParams(ui.dp(44), ui.dp(44)));
        hero.addView(top);
        int n = s.countDone();
        LinearLayout banner = ui.col();
        banner.setBackground(ui.rr(p.night ? 0x33FFFFFF : 0xFFE6F1FD, 18));
        banner.setPadding(ui.dp(18), ui.dp(16), ui.dp(18), ui.dp(16));
        int tc = p.night ? 0xFFFFFFFF : p.navy;
        banner.addView(ui.tv(n == 0 ? "Let's Get Started!" : n >= Store.N ? "Great Work!" : "Keep Going!", 24, tc, 2));
        banner.addView(ui.tv(n == 0 ? "Your first exercise is one tap away." : n >= Store.N ? "All exercises done for this session." : "You're on the path to recovery.", 14.5f,
                p.night ? 0xCCFFFFFF : p.text, 0), ui.lp(W, W, 0, 5, 0, 0));
        hero.addView(banner, ui.lp(M, W, 0, 18, 0, 0));
        page.addView(hero);

        LinearLayout body = ui.col();
        body.setPadding(ui.side, ui.dp(16), ui.side, ui.dp(22));
        page.addView(body);

        LinearLayout prow = ui.row();
        LinearLayout rc = ui.card(10);
        rc.setGravity(Gravity.CENTER);
        RingView ring = new RingView(a, p, Store.N, "Today's Progress").size(148);
        ring.set(n, true);
        rc.addView(ring);
        prow.addView(rc, new LinearLayout.LayoutParams(W, M));
        LinearLayout rcol = ui.col();
        LinearLayout pc = ui.card(14);
        pc.addView(ui.tv("Pain Level", 12.5f, p.sub, 0));
        LinearLayout pr = ui.row();
        pr.addView(ui.icon(IconView.PULSE, 22, p.painTone(s.pain)));
        pr.addView(ui.tv(s.pain + " / 10", 21, p.text, 2), ui.lp(W, W, 8, 0, 0, 0));
        pc.addView(pr, ui.lp(W, W, 0, 6, 0, 0));
        pc.setOnClickListener(v -> a.go(MainActivity.TRACKER, 0));
        rcol.addView(pc, new LinearLayout.LayoutParams(M, 0, 1f));
        LinearLayout sc = ui.card(14);
        sc.addView(ui.tv("Swelling", 12.5f, p.sub, 0));
        LinearLayout sr = ui.row();
        sr.addView(ui.icon(IconView.DROP, 22, s.swelling ? p.coral : p.blue));
        sr.addView(ui.tv(s.swelling ? "Yes" : "None", 21, p.text, 2), ui.lp(W, W, 8, 0, 0, 0));
        sc.addView(sr, ui.lp(W, W, 0, 6, 0, 0));
        sc.setOnClickListener(v -> a.go(MainActivity.TRACKER, 0));
        rcol.addView(sc, ui.lp(M, 0, 0, 10, 0, 0));
        ((LinearLayout.LayoutParams) sc.getLayoutParams()).weight = 1;
        prow.addView(rcol, ui.lp(0, M, 12, 0, 0, 0));
        ((LinearLayout.LayoutParams) rcol.getLayoutParams()).weight = 1;
        body.addView(prow);

        body.addView(label(a, s.isToday() ? "Today's Session" : s.fmt(s.date, "EEE, MMM d")), ui.lp(W, W, 2, 20, 0, 10));
        LinearLayout srow = ui.row();
        for (int i = 0; i < 2; i++) {
            final String o = i == 0 ? "Morning" : "Evening";
            boolean on = o.equals(s.session);
            LinearLayout b = ui.row();
            b.setBackground(on ? ui.rrs(p.soft, 16, p.blue, 1.5f) : ui.rr(p.card, 16));
            b.setElevation(on ? 0 : ui.dp(2));
            b.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
            b.addView(ui.icon(i == 0 ? IconView.SUN : IconView.MOON, 26, i == 0 ? p.gold : p.blue));
            LinearLayout bt = ui.col();
            bt.addView(ui.tv(o, 15, p.text, 1));
            bt.addView(ui.tv(s.sessionCount(s.date, o) + " / " + Store.N + " done", 12, p.sub, 0), ui.lp(W, W, 0, 3, 0, 0));
            b.addView(bt, ui.lp(W, W, 10, 0, 0, 0));
            b.setOnClickListener(v -> { if (!o.equals(s.session)) { tick(v); s.open(s.date, o); a.render(true); } });
            srow.addView(b, ui.weight(i == 0 ? 0 : 5, 0, i == 0 ? 5 : 0, 0));
        }
        body.addView(srow);

        LinearLayout start = ui.row();
        start.setGravity(Gravity.CENTER);
        start.setBackground(ui.ripple(ui.rr(p.blue, 16)));
        start.setPadding(0, ui.dp(16), 0, ui.dp(16));
        start.addView(ui.icon(IconView.PLAY, 18, 0xFFFFFFFF));
        start.addView(ui.tv("Start Exercises", 17, 0xFFFFFFFF, 2), ui.lp(W, W, 10, 0, 0, 0));
        start.setOnClickListener(v -> { tick(v); a.go(MainActivity.TRACKER, 0); });
        body.addView(start, ui.lp(M, W, 0, 16, 0, 0));

        LinearLayout cc = ui.card(16);
        LinearLayout ch = ui.row();
        ch.addView(ui.icon(IconView.BARS, 20, p.blue));
        ch.addView(ui.tv("Your 30-Day Progress", 15, p.text, 2), ui.lp(0, W, 8, 0, 0, 0));
        ((LinearLayout.LayoutParams) ch.getChildAt(1).getLayoutParams()).weight = 1;
        TextView all = ui.tv("View All  ›", 13, p.blue, 1);
        all.setOnClickListener(v -> { a.progRange = 1; a.tab(MainActivity.PROGRESS); });
        ch.addView(all);
        cc.addView(ch);
        Store.Stats st = s.stats();
        float[] comp = new float[30], pain = new float[30]; String[] labs = new String[30];
        days(a, 30, st, comp, pain, labs);
        BarsView bars = new BarsView(a, p, 150);
        bars.setData(comp, labs);
        cc.addView(bars, ui.lp(M, W, 0, 10, 0, 0));
        body.addView(cc, ui.lp(M, W, 0, 18, 0, 0));
        return page;
    }

    // ================= exercises =================
    static View exercises(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p; Store s = a.store;
        a.setHeader("Exercises", false, null);
        LinearLayout page = page(a);
        int done = s.countDone();
        String[] names = {"All (" + Store.N + ")", "Completed (" + done + ")", "Pending (" + (Store.N - done) + ")"};
        LinearLayout chips = ui.row();
        for (int i = 0; i < 3; i++) {
            final int k = i;
            boolean on = a.exFilter == i;
            TextView c = ui.tv(names[i], 13.5f, on ? 0xFFFFFFFF : p.text, 1);
            c.setGravity(Gravity.CENTER);
            c.setPadding(ui.dp(6), ui.dp(10), ui.dp(6), ui.dp(10));
            c.setBackground(on ? ui.rr(p.blue, 20) : ui.rr(p.card, 20));
            c.setOnClickListener(v -> { a.exFilter = k; a.render(false); });
            chips.addView(c, ui.weight(i == 0 ? 0 : 4, 0, i == 2 ? 0 : 4, 0));
        }
        page.addView(chips);
        page.addView(ui.tv((s.isToday() ? "Today" : s.fmt(s.date, "MMM d")) + " · " + s.session, 12.5f, p.sub, 0), ui.lp(W, W, 4, 12, 0, 6));
        int shown = 0;
        for (int i = 0; i < Store.N; i++) {
            if (a.exFilter == 1 && !s.done[i]) continue;
            if (a.exFilter == 2 && s.done[i]) continue;
            page.addView(exRow(a, i), ui.lp(M, W, 0, 0, 0, 10));
            shown++;
        }
        if (shown == 0) {
            TextView e = ui.tv(a.exFilter == 1 ? "Nothing completed yet." : "All exercises are done. Great work!", 14, p.sub, 0);
            e.setGravity(Gravity.CENTER);
            page.addView(e, ui.lp(M, W, 0, 30, 0, 0));
        }
        return page;
    }

    static View exRow(MainActivity a, int i) {
        Ui ui = a.ui; Pal p = a.p; Store s = a.store;
        LinearLayout r = ui.row();
        r.setBackground(ui.ripple(ui.rr(p.card, 16)));
        r.setElevation(ui.dp(2));
        r.setPadding(ui.dp(12), ui.dp(10), ui.dp(10), ui.dp(10));
        TextView badge = ui.tv(s.done[i] ? "" : String.valueOf(i + 1), 14, 0xFFFFFFFF, 2);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(ui.rr(s.done[i] ? p.green : p.blue, 15));
        FrameLayout bf = new FrameLayout(a);
        bf.addView(badge, new FrameLayout.LayoutParams(ui.dp(30), ui.dp(30), Gravity.CENTER));
        if (s.done[i]) bf.addView(ui.icon(IconView.CHECK, 16, 0xFFFFFFFF), new FrameLayout.LayoutParams(W, W, Gravity.CENTER));
        r.addView(bf, new LinearLayout.LayoutParams(ui.dp(32), ui.dp(32)));
        LinearLayout t = ui.col();
        t.addView(ui.tv(Ex.NAME[i], 15, p.text, 2));
        t.addView(ui.tv(Ex.SHORT[i], 12, p.sub, 0), ui.lp(W, W, 0, 3, 0, 0));
        t.addView(ui.tv(Ex.TARGET[i], 12, p.blue, 1), ui.lp(W, W, 0, 3, 0, 0));
        r.addView(t, ui.lp(0, W, 10, 0, 8, 0));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
        r.addView(new ArtView(a, p, i), new LinearLayout.LayoutParams(ui.dp(88), W));
        r.addView(ui.icon(IconView.CHEV, 18, p.sub), ui.lp(W, W, 4, 0, 0, 0));
        r.setOnClickListener(v -> a.go(MainActivity.DETAIL, i));
        return r;
    }

    static View detail(MainActivity a, int i) {
        Ui ui = a.ui; Pal p = a.p; Store s = a.store;
        a.setHeader("Exercise Details", true, null);
        LinearLayout page = page(a);
        LinearLayout title = ui.row();
        TextView badge = ui.tv(String.valueOf(i + 1), 16, 0xFFFFFFFF, 2);
        badge.setGravity(Gravity.CENTER); badge.setBackground(ui.rr(p.blue, 17));
        title.addView(badge, new LinearLayout.LayoutParams(ui.dp(34), ui.dp(34)));
        title.addView(ui.tv(Ex.NAME[i], 22, p.text, 2), ui.lp(0, W, 12, 0, 0, 0));
        ((LinearLayout.LayoutParams) title.getChildAt(1).getLayoutParams()).weight = 1;
        page.addView(title);
        page.addView(ui.tv(Ex.SHORT[i], 14.5f, p.sub, 0), ui.lp(W, W, 46, 4, 0, 12));
        LinearLayout art = ui.card(6);
        art.addView(new ArtView(a, p, i), new LinearLayout.LayoutParams(M, W));
        page.addView(art);

        LinearLayout ins = ui.card(16);
        ins.addView(ui.tv("Instructions", 17, p.text, 2));
        for (int k = 0; k < Ex.STEPS[i].length; k++) {
            LinearLayout r = ui.row();
            r.setGravity(Gravity.TOP);
            TextView n = ui.tv(String.valueOf(k + 1), 12, 0xFFFFFFFF, 2);
            n.setGravity(Gravity.CENTER); n.setBackground(ui.rr(p.blue, 11));
            r.addView(n, new LinearLayout.LayoutParams(ui.dp(22), ui.dp(22)));
            TextView st = ui.tv(Ex.STEPS[i][k], 15, p.text, 0);
            st.setLineSpacing(0, 1.15f);
            r.addView(st, ui.lp(0, W, 12, 1, 0, 0));
            ((LinearLayout.LayoutParams) st.getLayoutParams()).weight = 1;
            ins.addView(r, ui.lp(M, W, 0, 12, 0, 0));
        }
        page.addView(ins, ui.lp(M, W, 0, 12, 0, 0));

        LinearLayout tg = ui.row();
        tg.setBackground(ui.rr(p.soft, 16));
        tg.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(14));
        tg.addView(ui.icon(IconView.CLOCK, 24, p.blue));
        LinearLayout tt = ui.col();
        tt.addView(ui.tv("Target", 13, p.sub, 0));
        tt.addView(ui.tv(Ex.TARGET[i], 16, p.text, 2), ui.lp(W, W, 0, 3, 0, 0));
        tg.addView(tt, ui.lp(W, W, 12, 0, 0, 0));
        page.addView(tg, ui.lp(M, W, 0, 12, 0, 0));

        LinearLayout tip = ui.row();
        tip.setBackground(ui.rr(p.softOrange, 16));
        tip.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(14));
        tip.addView(ui.icon(IconView.INFO, 24, p.gold));
        TextView tx = ui.tv("Tip: " + Ex.TIP[i], 14.5f, p.text, 0);
        tip.addView(tx, ui.lp(0, W, 12, 0, 0, 0));
        ((LinearLayout.LayoutParams) tx.getLayoutParams()).weight = 1;
        page.addView(tip, ui.lp(M, W, 0, 12, 0, 0));

        TextView ctx = ui.tv("Marking for " + s.fmt(s.date, "EEE, MMM d") + " · " + s.session, 12.5f, p.sub, 0);
        ctx.setGravity(Gravity.CENTER);
        page.addView(ctx, ui.lp(M, W, 0, 14, 0, 0));

        TextView btn = ui.button(s.done[i] ? "Completed. Tap to undo" : "Mark as Done", s.done[i] ? p.green : p.blue, 0xFFFFFFFF, 54);
        btn.setOnClickListener(v -> {
            s.done[i] = !s.done[i]; s.dirty = true; s.saveIfDirty(); tick(v);
            btn.setText(s.done[i] ? "Completed. Tap to undo" : "Mark as Done");
            btn.setBackground(ui.ripple(ui.rr(s.done[i] ? p.green : p.blue, 14)));
        });
        a.setFooter(btn);
        return page;
    }

    // ================= tracker =================
    static View tracker(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p; Store s = a.store;
        a.setHeader("Daily Tracker", true, null);
        LinearLayout page = page(a);
        page.addView(dateBar(a));
        page.addView(sessionTabs(a), ui.lp(M, W, 0, 12, 0, 0));

        LinearLayout pg = ui.row();
        TextView cnt = ui.tv("", 13, p.sub, 1);
        pg.addView(cnt);
        page.addView(pg, ui.lp(W, W, 4, 14, 0, 6));
        LinearLayout list = ui.card(6);
        final TextView[] names = new TextView[Store.N];
        for (int i = 0; i < Store.N; i++) {
            final int k = i;
            LinearLayout r = ui.row();
            r.setPadding(ui.dp(8), ui.dp(4), ui.dp(8), ui.dp(4));
            CheckView cv = new CheckView(a, p);
            cv.setChecked(s.done[i], false);
            r.addView(cv);
            LinearLayout t = ui.col();
            TextView nm = ui.tv((i + 1) + ".  " + Ex.NAME[i], 14.5f, s.done[i] ? p.sub : p.text, 1);
            names[i] = nm;
            nm.setPaintFlags(s.done[i] ? nm.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG : nm.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            t.addView(nm);
            t.addView(ui.tv(Ex.TARGET[i], 11.5f, p.sub, 0), ui.lp(W, W, 0, 2, 0, 0));
            t.setOnClickListener(v -> a.go(MainActivity.DETAIL, k));
            r.addView(t, ui.lp(0, W, 8, 8, 4, 8));
            ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
            r.addView(new ArtView(a, p, i), new LinearLayout.LayoutParams(ui.dp(64), W));
            cv.setListener(on -> {
                s.done[k] = on; s.dirty = true; s.saveIfDirty(); tick(cv);
                names[k].setTextColor(on ? p.sub : p.text);
                names[k].setPaintFlags(on ? names[k].getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG : names[k].getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                cnt.setText(s.countDone() + " of " + Store.N + " done");
            });
            list.addView(r);
            if (i < Store.N - 1) {
                View d = new View(a);
                d.setBackgroundColor(p.line);
                list.addView(d, ui.lp(M, 1, 8, 0, 8, 0));
            }
        }
        cnt.setText(s.countDone() + " of " + Store.N + " done");
        page.addView(list);

        // pain
        LinearLayout pc = ui.card(16);
        LinearLayout ph = ui.row();
        ph.addView(ui.icon(IconView.PULSE, 20, p.blue));
        ph.addView(ui.tv("Pain Level (0–10)", 15, p.text, 2), ui.lp(0, W, 8, 0, 0, 0));
        ((LinearLayout.LayoutParams) ph.getChildAt(1).getLayoutParams()).weight = 1;
        TextView pv = ui.tv(String.valueOf(s.pain), 24, p.painTone(s.pain), 2);
        ph.addView(pv);
        pc.addView(ph);
        PainDotsView dots = new PainDotsView(a, p);
        dots.setValue(s.pain, false);
        dots.setListener(v -> {
            s.pain = v; s.dirty = true; s.saveIfDirty();
            pv.setText(String.valueOf(v)); pv.setTextColor(p.painTone(v));
        });
        pc.addView(dots, ui.lp(M, W, 0, 6, 0, 0));
        page.addView(pc, ui.lp(M, W, 0, 14, 0, 0));

        // swelling
        LinearLayout sc = ui.card(16);
        sc.setOrientation(LinearLayout.HORIZONTAL);
        sc.setGravity(Gravity.CENTER_VERTICAL);
        sc.addView(ui.icon(IconView.DROP, 22, p.blue));
        LinearLayout st = ui.col();
        st.addView(ui.tv("Swelling today", 15, p.text, 2));
        st.addView(ui.tv("More puffiness than usual around the knee", 12, p.sub, 0), ui.lp(W, W, 0, 3, 0, 0));
        sc.addView(st, ui.lp(0, W, 12, 0, 8, 0));
        ((LinearLayout.LayoutParams) st.getLayoutParams()).weight = 1;
        SwitchView sw = new SwitchView(a, p);
        sw.set(s.swelling, false);
        final View[] warn = new View[1];
        sw.setListener(on -> { s.swelling = on; s.dirty = true; s.saveIfDirty(); tick(sw); if (warn[0] != null) warn[0].setVisibility(on ? View.VISIBLE : View.GONE); });
        sc.addView(sw);
        page.addView(sc, ui.lp(M, W, 0, 12, 0, 0));

        TextView wn = ui.tv("Swelling or high pain: don't force the exercises. Rest and check with your physiotherapist or doctor.", 13, p.text, 0);
        wn.setBackground(ui.rr(p.softOrange, 14));
        wn.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        wn.setVisibility(s.swelling ? View.VISIBLE : View.GONE);
        warn[0] = wn;
        page.addView(wn, ui.lp(M, W, 0, 10, 0, 0));

        // notes
        LinearLayout nc = ui.card(16);
        LinearLayout nh = ui.row();
        nh.addView(ui.icon(IconView.PEN, 18, p.blue));
        nh.addView(ui.tv("Notes (optional)", 15, p.text, 2), ui.lp(W, W, 8, 0, 0, 0));
        nc.addView(nh);
        EditText et = new EditText(a);
        et.setBackground(null); et.setTextColor(p.text); et.setHintTextColor(Pal.alpha(p.sub, 170));
        et.setTextSize(15); et.setHint("Any notes about your session…");
        et.setMinLines(3); et.setGravity(Gravity.TOP);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        et.setPadding(0, ui.dp(8), 0, ui.dp(4));
        et.setText(s.notes);
        et.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence x, int i, int j, int k) { }
            public void onTextChanged(CharSequence x, int i, int j, int k) { }
            public void afterTextChanged(Editable e) { String n = e.toString(); if (!n.equals(s.notes)) { s.notes = n; s.dirty = true; } }
        });
        et.setOnFocusChangeListener((v, f) -> {
            if (f) v.postDelayed(() -> a.scroll.smoothScrollTo(0, Math.max(0, nc.getTop() - ui.dp(60))), 350);
            else s.saveIfDirty();
        });
        nc.addView(et, ui.lp(M, W, 0, 6, 0, 0));
        page.addView(nc, ui.lp(M, W, 0, 12, 0, 0));
        page.addView(ui.tv("Follow your physiotherapist's plan. Stop and seek advice if pain or swelling increases.", 11.5f, p.sub, 0), ui.lp(W, W, 4, 14, 4, 0));

        LinearLayout save = ui.row();
        save.setGravity(Gravity.CENTER);
        save.setBackground(ui.ripple(ui.rr(p.blue, 14)));
        save.setPadding(0, ui.dp(15), 0, ui.dp(15));
        save.addView(ui.icon(IconView.SAVE, 20, 0xFFFFFFFF));
        save.addView(ui.tv("Save Session", 16, 0xFFFFFFFF, 2), ui.lp(W, W, 10, 0, 0, 0));
        save.setOnClickListener(v -> {
            s.dirty = true; s.saveIfDirty(); tick(v);
            Toast.makeText(a, "Session saved on this device", Toast.LENGTH_SHORT).show();
        });
        a.setFooter(save);
        return page;
    }

    // ================= progress =================
    static View progress(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p;
        a.setHeader("Progress", false, null);
        LinearLayout page = page(a);
        String[] names = {"7 Days", "30 Days", "All Time"};
        LinearLayout tabs = ui.row();
        for (int i = 0; i < 3; i++) {
            final int k = i;
            boolean on = a.progRange == i;
            TextView t = ui.tv(names[i], 14, on ? 0xFFFFFFFF : p.text, 1);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, ui.dp(10), 0, ui.dp(10));
            t.setBackground(on ? ui.rr(p.blue, 20) : ui.rr(p.card, 20));
            t.setOnClickListener(v -> { a.progRange = k; a.render(false); });
            tabs.addView(t, ui.weight(i == 0 ? 0 : 4, 0, i == 2 ? 0 : 4, 0));
        }
        page.addView(tabs);
        Store.Stats st = a.store.stats();
        int n = a.progRange == 0 ? 7 : a.progRange == 1 ? 30 : 90;
        float[] comp = new float[n], pain = new float[n]; String[] labs = new String[n];
        days(a, n, st, comp, pain, labs);
        int active = 0;
        for (float v : comp) if (v > 0) active++;

        LinearLayout stats = ui.row();
        String[][] sv = {{st.bestStreak + (st.bestStreak == 1 ? " Day" : " Days"), "Best Streak"}, {String.valueOf(st.sessions), "Total Sessions"},
                {Math.round(st.avgCompletion * 100) + "%", "Avg Completion"}};
        int[] ic = {IconView.CHECK, IconView.TROPHY, IconView.STAR};
        int[] cl = {p.green, p.gold, p.blue};
        for (int i = 0; i < 3; i++) {
            LinearLayout c = ui.card(12);
            c.setGravity(Gravity.CENTER_HORIZONTAL);
            c.addView(ui.icon(ic[i], 22, cl[i]));
            c.addView(ui.tv(sv[i][0], 18, p.text, 2), ui.lp(W, W, 0, 6, 0, 0));
            TextView lb = ui.tv(sv[i][1], 11.5f, p.sub, 0);
            lb.setGravity(Gravity.CENTER);
            c.addView(lb, ui.lp(W, W, 0, 3, 0, 0));
            stats.addView(c, ui.weight(i == 0 ? 0 : 5, 0, i == 2 ? 0 : 5, 0));
        }
        page.addView(stats, ui.lp(M, W, 0, 12, 0, 0));

        LinearLayout cc = ui.card(16);
        cc.addView(ui.tv("Completion Trend", 15, p.text, 2));
        BarsView bars = new BarsView(a, p, 170);
        bars.setData(comp, labs);
        cc.addView(bars, ui.lp(M, W, 0, 10, 0, 0));
        page.addView(cc, ui.lp(M, W, 0, 12, 0, 0));

        LinearLayout lc = ui.card(16);
        lc.addView(ui.tv("Pain Level Trend", 15, p.text, 2));
        LineView lv = new LineView(a, p);
        lv.setData(pain, labs);
        lc.addView(lv, ui.lp(M, W, 0, 10, 0, 0));
        lc.addView(ui.tv("Average pain " + String.format(Locale.US, "%.1f", st.avgPain) + " / 10", 12.5f, p.sub, 0), ui.lp(W, W, 0, 6, 0, 0));
        page.addView(lc, ui.lp(M, W, 0, 12, 0, 0));

        LinearLayout rc = ui.card(16);
        rc.setOrientation(LinearLayout.HORIZONTAL);
        rc.setGravity(Gravity.CENTER_VERTICAL);
        RingView ring = new RingView(a, p, n, "Active days").size(118);
        ring.set(active, true);
        rc.addView(ring);
        LinearLayout rt = ui.col();
        rt.addView(ui.tv("Active days", 15, p.text, 2));
        rt.addView(ui.tv("Days with at least one exercise done in this range.", 12.5f, p.sub, 0), ui.lp(W, W, 0, 4, 0, 0));
        rt.addView(ui.tv("Current streak: " + st.curStreak + (st.curStreak == 1 ? " day" : " days"), 13.5f, p.blue, 1), ui.lp(W, W, 0, 8, 0, 0));
        rc.addView(rt, ui.lp(0, W, 14, 0, 0, 0));
        ((LinearLayout.LayoutParams) rt.getLayoutParams()).weight = 1;
        page.addView(rc, ui.lp(M, W, 0, 12, 0, 0));

        LinearLayout kg = ui.col();
        kg.setBackground(ui.rr(p.softGreen, 18));
        kg.setPadding(ui.dp(18), ui.dp(16), ui.dp(18), ui.dp(16));
        kg.setGravity(Gravity.CENTER_HORIZONTAL);
        kg.addView(ui.icon(IconView.STAR, 26, p.gold));
        kg.addView(ui.tv("Keep going!", 18, p.text, 2), ui.lp(W, W, 0, 6, 0, 0));
        kg.addView(ui.tv("You're making great progress.", 14, p.sub, 0), ui.lp(W, W, 0, 3, 0, 0));
        page.addView(kg, ui.lp(M, W, 0, 12, 0, 0));
        return page;
    }

    // ================= more =================
    static View moreRow(MainActivity a, int icon, String title, String sub, Runnable click) {
        Ui ui = a.ui; Pal p = a.p;
        LinearLayout r = ui.row();
        r.setBackground(ui.ripple(ui.rr(p.card, 16)));
        r.setElevation(ui.dp(2));
        r.setPadding(ui.dp(16), ui.dp(14), ui.dp(14), ui.dp(14));
        FrameLayout ib = new FrameLayout(a);
        ib.setBackground(ui.rr(p.soft, 12));
        ib.addView(ui.icon(icon, 22, p.blue), new FrameLayout.LayoutParams(W, W, Gravity.CENTER));
        r.addView(ib, new LinearLayout.LayoutParams(ui.dp(42), ui.dp(42)));
        LinearLayout t = ui.col();
        t.addView(ui.tv(title, 15.5f, p.text, 2));
        t.addView(ui.tv(sub, 12.5f, p.sub, 0), ui.lp(W, W, 0, 3, 0, 0));
        r.addView(t, ui.lp(0, W, 14, 0, 6, 0));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
        r.addView(ui.icon(IconView.CHEV, 18, p.sub));
        r.setOnClickListener(v -> click.run());
        return r;
    }

    static void export(MainActivity a) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, "KneeCare progress");
        i.putExtra(Intent.EXTRA_TEXT, a.store.exportText());
        a.startActivity(Intent.createChooser(i, "Export progress"));
    }

    static void about(MainActivity a) {
        new AlertDialog.Builder(a).setTitle("About KneeCare")
                .setMessage("KneeCare v1.0\nYour personal knee rehabilitation companion.\n\nAll your data stays on this device. This app does not replace advice from your physiotherapist or doctor.")
                .setPositiveButton("OK", null).show();
    }

    static View more(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p;
        a.setHeader("More", false, null);
        LinearLayout page = page(a);
        Object[][] rows = {
            {IconView.BOOK, "Exercise Guide", "View all exercises with illustrations", (Runnable) () -> a.tab(MainActivity.EXERCISES)},
            {IconView.BARS, "Progress History", "View detailed history", (Runnable) () -> a.go(MainActivity.HISTORY, 0)},
            {IconView.BELL, "Reminders", "Set daily reminders", (Runnable) () -> a.go(MainActivity.REMINDERS, 0)},
            {IconView.GEAR, "Settings", "Theme and preferences", (Runnable) () -> a.go(MainActivity.SETTINGS, 0)},
            {IconView.SHARE, "Export Progress", "Share your history as text", (Runnable) () -> export(a)},
            {IconView.INFO, "About KneeCare", "Version 1.0", (Runnable) () -> about(a)},
        };
        for (Object[] r : rows) page.addView(moreRow(a, (Integer) r[0], (String) r[1], (String) r[2], (Runnable) r[3]), ui.lp(M, W, 0, 0, 0, 10));
        LinearLayout g = ui.row();
        g.setBackground(ui.rr(p.softGreen, 16));
        g.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(14));
        g.addView(ui.icon(IconView.CHECK, 24, p.green));
        LinearLayout t = ui.col();
        t.addView(ui.tv("You're doing great!", 15.5f, p.text, 2));
        t.addView(ui.tv("Keep up the good work for a stronger, healthier knee.", 13, p.sub, 0), ui.lp(W, W, 0, 3, 0, 0));
        g.addView(t, ui.lp(0, W, 14, 0, 0, 0));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
        page.addView(g, ui.lp(M, W, 0, 6, 0, 0));
        return page;
    }

    // ================= history =================
    static View history(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p; Store s = a.store;
        a.setHeader("History", true, null);
        LinearLayout page = page(a);
        s.saveIfDirty();
        ArrayList<Store.Rec> rs = s.records();
        if (rs.isEmpty()) {
            LinearLayout e = ui.card(24);
            e.setGravity(Gravity.CENTER_HORIZONTAL);
            e.addView(ui.tv("No sessions yet", 16, p.text, 2));
            TextView t = ui.tv("Tick off exercises in the Daily Tracker and they will show up here.", 13.5f, p.sub, 0);
            t.setGravity(Gravity.CENTER);
            e.addView(t, ui.lp(W, W, 0, 6, 0, 0));
            page.addView(e);
            return page;
        }
        page.addView(ui.tv("Tap to open · hold to delete", 12, p.sub, 0), ui.lp(W, W, 4, 0, 0, 8));
        for (Store.Rec r : rs) {
            int pct = Math.round(r.count * 100f / Store.N);
            LinearLayout row = ui.row();
            row.setBackground(ui.ripple(ui.rr(p.card, 16)));
            row.setElevation(ui.dp(2));
            row.setPadding(ui.dp(16), ui.dp(13), ui.dp(12), ui.dp(13));
            LinearLayout l = ui.col();
            l.addView(ui.tv(s.fmt(r.date, "MMM d, yyyy"), 15, p.text, 2));
            l.addView(ui.tv(r.session + (r.swelling ? " · swelling" : ""), 12, p.sub, 0), ui.lp(W, W, 0, 3, 0, 0));
            row.addView(l, new LinearLayout.LayoutParams(0, W, 1f));
            row.addView(ui.tv(pct + "%", 15, pct >= 80 ? p.green : pct >= 40 ? p.gold : p.coral, 2));
            row.addView(ui.tv("Pain: " + r.pain + "/10", 13, p.sub, 0), ui.lp(W, W, 14, 0, 6, 0));
            row.addView(ui.icon(IconView.CHEV, 18, p.sub));
            row.setOnClickListener(v -> { s.open(r.date, r.session); a.go(MainActivity.TRACKER, 0); });
            row.setOnLongClickListener(v -> {
                new AlertDialog.Builder(a).setTitle("Delete session?")
                        .setMessage(s.fmt(r.date, "MMM d, yyyy") + " · " + r.session + " will be removed from this device.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete", (d, w) -> { s.remove(r.key); a.render(false); }).show();
                return true;
            });
            page.addView(row, ui.lp(M, W, 0, 0, 0, 10));
        }
        return page;
    }

    // ================= reminders =================
    static View reminders(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p;
        a.setHeader("Reminders", true, null);
        LinearLayout page = page(a);
        LinearLayout card = ui.card(16);
        card.addView(ui.tv("Daily reminders", 15, p.text, 2));
        for (int w = 0; w < 2; w++) {
            final int which = w;
            LinearLayout r = ui.row();
            r.setPadding(0, ui.dp(14), 0, ui.dp(4));
            r.addView(ui.icon(w == 0 ? IconView.SUN : IconView.MOON, 24, w == 0 ? p.gold : p.blue));
            LinearLayout t = ui.col();
            t.addView(ui.tv(w == 0 ? "Morning reminder" : "Evening reminder", 15, p.text, 1));
            TextView tm = ui.tv(Reminders.timeText(a, w), 13.5f, p.blue, 1);
            t.addView(tm, ui.lp(W, W, 0, 3, 0, 0));
            t.setOnClickListener(v -> new TimePickerDialog(a, (tp, h, m) -> {
                Reminders.set(a, which, Reminders.on(a, which), h, m);
                tm.setText(Reminders.timeText(a, which));
            }, Reminders.hour(a, which), Reminders.minute(a, which), false).show());
            r.addView(t, ui.lp(0, W, 14, 0, 8, 0));
            ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
            SwitchView sw = new SwitchView(a, p);
            sw.set(Reminders.on(a, w), false);
            sw.setListener(on -> {
                Reminders.set(a, which, on, Reminders.hour(a, which), Reminders.minute(a, which));
                if (on) a.askNotificationPermission();
            });
            r.addView(sw);
            card.addView(r);
        }
        page.addView(card);
        TextView note = ui.tv("Tap a time to change it. If reminders arrive late, set KneeCare to \"Unrestricted\" in your phone's battery settings (common on Samsung and realme phones).", 12.5f, p.sub, 0);
        note.setLineSpacing(0, 1.15f);
        page.addView(note, ui.lp(W, W, 4, 14, 4, 0));
        return page;
    }

    // ================= settings =================
    static View settings(MainActivity a) {
        Ui ui = a.ui; Pal p = a.p;
        a.setHeader("Settings", true, null);
        LinearLayout page = page(a);
        LinearLayout tc = ui.card(16);
        tc.addView(ui.tv("Theme", 15, p.text, 2));
        String[] names = {"System", "Light", "Dark"};
        LinearLayout seg = ui.row();
        seg.setBackground(ui.rr(p.soft, 20));
        seg.setPadding(ui.dp(4), ui.dp(4), ui.dp(4), ui.dp(4));
        int cur = a.store.themeMode();
        for (int i = 0; i < 3; i++) {
            final int k = i;
            boolean on = cur == i;
            TextView t = ui.tv(names[i], 14, on ? 0xFFFFFFFF : p.sub, 1);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, ui.dp(10), 0, ui.dp(10));
            if (on) t.setBackground(ui.rr(p.blue, 16));
            t.setOnClickListener(v -> {
                a.store.settings.edit().putInt("theme", k).apply();
                a.store.saveIfDirty();
                a.recreate();
            });
            seg.addView(t, new LinearLayout.LayoutParams(0, W, 1f));
        }
        tc.addView(seg, ui.lp(M, W, 0, 12, 0, 0));
        page.addView(tc);
        page.addView(moreRow(a, IconView.BELL, "Reminders", "Morning and evening alerts", () -> a.go(MainActivity.REMINDERS, 0)), ui.lp(M, W, 0, 12, 0, 0));
        page.addView(moreRow(a, IconView.SHARE, "Export Progress", "Share your history as text", () -> export(a)), ui.lp(M, W, 0, 10, 0, 0));
        page.addView(moreRow(a, IconView.LOCK, "Privacy", "Your data stays on this device", () ->
                new AlertDialog.Builder(a).setTitle("Privacy")
                        .setMessage("KneeCare has no account and no internet access. Your sessions, pain levels and notes are stored only on this phone.")
                        .setPositiveButton("OK", null).show()), ui.lp(M, W, 0, 10, 0, 0));
        page.addView(moreRow(a, IconView.INFO, "About KneeCare", "Version 1.0", () -> about(a)), ui.lp(M, W, 0, 10, 0, 0));
        return page;
    }
}
