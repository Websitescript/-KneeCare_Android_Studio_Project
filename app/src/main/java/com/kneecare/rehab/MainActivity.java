package com.kneecare.rehab;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

public class MainActivity extends Activity {
    static final int HOME = 0, EXERCISES = 1, PROGRESS = 2, MORE = 3;
    static final int DETAIL = 10, TRACKER = 11, HISTORY = 12, REMINDERS = 13, SETTINGS = 14, WELCOME = 99;

    Pal p;
    Ui ui;
    Store store;

    FrameLayout root, headerHolder, footerHolder, navHolder;
    LinearLayout column;
    ScrollView scroll;
    BottomNavView nav;
    View statusBg;

    int screen = HOME, arg = 0;
    int exFilter = 0;        // 0 all, 1 completed, 2 pending
    int progRange = 1;       // 0 = 7 days, 1 = 30 days, 2 = all time
    final ArrayList<int[]> back = new ArrayList<>();
    int topInset, botInset, imeInset, leftInset, rightInset;
    int renderedTop = -1;

    // ---------- lifecycle ----------
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        p = new Pal(this, store.themeMode());
        ui = new Ui(this, p);
        screen = store.welcomed() ? HOME : WELCOME;
        if (b != null) {
            screen = b.getInt("screen", screen); arg = b.getInt("arg", 0);
            store.date = b.getString("date", store.date);
            store.session = b.getString("session", store.session);
            store.load();
        }
        try { setupWindow(); } catch (Throwable t) { }
        buildShell();
        try { setBarAppearance(); } catch (Throwable t) { }
        render(false);
        Reminders.scheduleAll(this);
    }

    @Override protected void onSaveInstanceState(Bundle o) {
        super.onSaveInstanceState(o);
        o.putInt("screen", screen); o.putInt("arg", arg);
        o.putString("date", store.date); o.putString("session", store.session);
    }

    @Override protected void onPause() { store.saveIfDirty(); super.onPause(); }

    @Override public void onBackPressed() { goBack(); }

    // ---------- window ----------
    void setupWindow() {
        Window w = getWindow();
        w.setBackgroundDrawable(new ColorDrawable(p.bg));
        if (Build.VERSION.SDK_INT >= 28) {
            android.view.WindowManager.LayoutParams lp = w.getAttributes();
            lp.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(lp);
        }
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            w.setNavigationBarContrastEnforced(false);
            w.setStatusBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
        } else {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    /** Status bar icons stay light (navy header); navigation icons follow the theme. */
    void setBarAppearance() {
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                int m = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(p.night ? 0 : m, m);
                c.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        } else {
            int f = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (!p.night && Build.VERSION.SDK_INT >= 26) f |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            w.getDecorView().setSystemUiVisibility(f);
        }
    }

    void onInsets(WindowInsets ins) {
        if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets sb = ins.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            topInset = sb.top; botInset = sb.bottom; leftInset = sb.left; rightInset = sb.right;
            imeInset = ins.getInsets(WindowInsets.Type.ime()).bottom;
        } else {
            topInset = ins.getSystemWindowInsetTop();
            leftInset = ins.getSystemWindowInsetLeft(); rightInset = ins.getSystemWindowInsetRight();
            int all = ins.getSystemWindowInsetBottom(), stable = ins.getStableInsetBottom();
            botInset = stable; imeInset = all > stable ? all : 0;
        }
        if (topInset != renderedTop) render(false); else layoutBars();
    }

    boolean keyboardUp() { return imeInset > botInset + ui.dp(40); }

    void layoutBars() {
        boolean kb = keyboardUp();
        boolean showNav = screen < DETAIL && !kb;
        FrameLayout.LayoutParams sp = (FrameLayout.LayoutParams) statusBg.getLayoutParams();
        sp.height = topInset; statusBg.setLayoutParams(sp);
        statusBg.setVisibility(screen == WELCOME ? View.GONE : View.VISIBLE);
        column.setPadding(leftInset, 0, rightInset, kb ? imeInset : 0);
        navHolder.setVisibility(showNav ? View.VISIBLE : View.GONE);
        navHolder.setPadding(0, 0, 0, botInset);
        boolean hasFooter = footerHolder.getChildCount() > 0;
        footerHolder.setPadding(0, 0, 0, (!showNav && !kb) ? botInset : 0);
        scroll.setPadding(0, 0, 0, (!showNav && !hasFooter && !kb) ? botInset : 0);
    }

    // ---------- shell ----------
    void buildShell() {
        root = new FrameLayout(this);
        root.setBackgroundColor(p.bg);
        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        headerHolder = new FrameLayout(this);
        column.addView(headerHolder, new LinearLayout.LayoutParams(-1, -2));
        scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setFillViewport(true);
        column.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        footerHolder = new FrameLayout(this);
        footerHolder.setBackgroundColor(p.bg);
        column.addView(footerHolder, new LinearLayout.LayoutParams(-1, -2));
        navHolder = new FrameLayout(this);
        navHolder.setBackgroundColor(p.card);
        navHolder.setElevation(ui.dp(6));
        nav = new BottomNavView(this, p);
        nav.setListener(i -> tab(i));
        navHolder.addView(nav, new FrameLayout.LayoutParams(-1, -2));
        column.addView(navHolder, new LinearLayout.LayoutParams(-1, -2));
        root.addView(column, new FrameLayout.LayoutParams(-1, -1));

        statusBg = new View(this);
        statusBg.setBackgroundColor(p.navy);
        root.addView(statusBg, new FrameLayout.LayoutParams(-1, 0, Gravity.TOP));

        root.setOnApplyWindowInsetsListener((v, ins) -> { onInsets(ins); return ins; });
        setContentView(root);
        root.requestApplyInsets();
    }

    // ---------- navigation ----------
    void tab(int t) {
        store.saveIfDirty();
        back.clear();
        if (t == screen && arg == 0) return;
        screen = t; arg = 0;
        render(true);
    }

    void go(int s, int a) {
        store.saveIfDirty();
        back.add(new int[]{screen, arg});
        screen = s; arg = a;
        render(true);
    }

    void goBack() {
        store.saveIfDirty();
        if (!back.isEmpty()) {
            int[] b = back.remove(back.size() - 1);
            screen = b[0]; arg = b[1];
            render(true);
        } else if (screen != HOME && screen != WELCOME) {
            screen = HOME; arg = 0; render(true);
        } else finish();
    }

    void render(boolean animate) {
        View f = getCurrentFocus();
        if (f != null) f.clearFocus();
        headerHolder.removeAllViews();
        footerHolder.removeAllViews();
        int sw = getResources().getConfiguration().screenWidthDp;
        ui.side = Math.max(ui.dp(16), ui.dp((sw - 640) / 2f));
        renderedTop = topInset;
        View v;
        switch (screen) {
            case WELCOME: v = Screens.welcome(this); break;
            case HOME: v = Screens.home(this); break;
            case EXERCISES: v = Screens.exercises(this); break;
            case DETAIL: v = Screens.detail(this, arg); break;
            case TRACKER: v = Screens.tracker(this); break;
            case PROGRESS: v = Screens.progress(this); break;
            case HISTORY: v = Screens.history(this); break;
            case REMINDERS: v = Screens.reminders(this); break;
            case SETTINGS: v = Screens.settings(this); break;
            default: v = Screens.more(this); break;
        }
        scroll.removeAllViews();
        scroll.addView(v, new FrameLayout.LayoutParams(-1, -2));
        scroll.scrollTo(0, 0);
        if (screen < DETAIL) nav.select(screen);
        layoutBars();
        if (animate) {
            scroll.setAlpha(0f); scroll.setTranslationY(ui.dp(10));
            scroll.animate().alpha(1f).translationY(0f).setDuration(240).setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    /** Navy header bar. right may be null. */
    void setHeader(String title, boolean withBack, View right) {
        LinearLayout h = ui.row();
        h.setBackgroundColor(p.navy);
        h.setPadding(ui.side, topInset + ui.dp(10), ui.side, ui.dp(14));
        if (withBack) {
            FrameLayout b = new FrameLayout(this);
            b.addView(ui.icon(IconView.BACK, 24, 0xFFFFFFFF), new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
            b.setOnClickListener(v -> goBack());
            h.addView(b, new LinearLayout.LayoutParams(ui.dp(44), ui.dp(40)));
        }
        TextView t = ui.tv(title, 20, 0xFFFFFFFF, 2);
        h.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        if (right != null) h.addView(right);
        headerHolder.addView(h, new FrameLayout.LayoutParams(-1, -2));
    }

    void setFooter(View v) {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(ui.side, ui.dp(8), ui.side, ui.dp(12));
        box.addView(v, new LinearLayout.LayoutParams(-1, -2));
        footerHolder.addView(box, new FrameLayout.LayoutParams(-1, -2));
    }

    void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 11);
        }
    }
}
