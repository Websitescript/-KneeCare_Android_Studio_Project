package com.kneecare.rehab;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** View-building helpers. */
final class Ui {
    static final int M = -1, W = -2;
    final Context c;
    final Pal p;
    final float d;
    int side;

    Ui(Context c, Pal p) {
        this.c = c; this.p = p; d = c.getResources().getDisplayMetrics().density;
        side = dp(16);
    }

    int dp(float v) { return (int) (v * d + 0.5f); }

    GradientDrawable rr(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radiusDp));
        return g;
    }

    GradientDrawable rrs(int color, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable g = rr(color, radiusDp);
        g.setStroke(Math.max(1, dp(strokeDp)), stroke);
        return g;
    }

    Drawable ripple(Drawable base) {
        return new RippleDrawable(ColorStateList.valueOf(Pal.alpha(p.blue, 50)), base, null);
    }

    LinearLayout col() { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL); return l; }

    LinearLayout row() {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    LinearLayout.LayoutParams lp(int w, int h, float l, float t, float r, float b) {
        LinearLayout.LayoutParams x = new LinearLayout.LayoutParams(w, h);
        x.setMargins(dp(l), dp(t), dp(r), dp(b));
        return x;
    }

    LinearLayout.LayoutParams weight(float l, float t, float r, float b) {
        LinearLayout.LayoutParams x = new LinearLayout.LayoutParams(0, W, 1f);
        x.setMargins(dp(l), dp(t), dp(r), dp(b));
        return x;
    }

    /** style: 0 regular, 1 medium, 2 bold */
    TextView tv(String s, float sp, int color, int style) {
        TextView t = new TextView(c);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color); t.setIncludeFontPadding(false);
        if (style == 1) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        else if (style == 2) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return t;
    }

    LinearLayout card(float padDp) {
        LinearLayout l = col();
        l.setBackground(rr(p.card, 18));
        l.setElevation(dp(2));
        l.setPadding(dp(padDp), dp(padDp), dp(padDp), dp(padDp));
        return l;
    }

    TextView button(String text, int bg, int fg, float heightDp) {
        TextView t = tv(text, 16, fg, 2);
        t.setGravity(Gravity.CENTER);
        t.setBackground(ripple(rr(bg, 14)));
        t.setMinHeight(dp(heightDp));
        t.setClickable(true);
        return t;
    }

    IconView icon(int type, float sizeDp, int color) { return new IconView(c, type, sizeDp, color); }

    View space(float h) { View v = new View(c); v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h))); return v; }
}
