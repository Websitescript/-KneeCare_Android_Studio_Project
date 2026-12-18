package com.kneecare.tracker;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/** Floating dark pill bottom bar with an elastic sliding indicator. */
class PillNavView extends View {
    interface Listener { void onSelect(int index); }
    private final Pal p;
    private final String[] labels;
    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ind = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ico = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path path = new Path();
    private float pos;          // animated cell position
    private float[] glow;       // per-cell selection weight
    private int sel;
    private float downX = -1;
    private Listener listener;
    private ValueAnimator anim;

    PillNavView(Context c, Pal pal, String[] labels) {
        super(c);
        p = pal; this.labels = labels;
        glow = new float[labels.length];
        glow[0] = 1f;
        float d = c.getResources().getDisplayMetrics().density;
        bg.setColor(p.navBg);
        ind.setColor(p.navIndicator);
        ico.setStyle(Paint.Style.STROKE); ico.setStrokeCap(Paint.Cap.ROUND); ico.setStrokeJoin(Paint.Join.ROUND);
        txt.setTextAlign(Paint.Align.CENTER); txt.setTextSize(10.5f * d);
        txt.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setElevation(10 * d);
        setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override public void getOutline(View v, android.graphics.Outline o) {
                o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), v.getHeight() / 2f);
            }
        });
    }

    void setListener(Listener l) { listener = l; }

    void select(int i, boolean animate) {
        if (i == sel && animate) return;
        sel = i;
        if (anim != null) anim.cancel();
        if (!animate) {
            pos = i;
            for (int k = 0; k < glow.length; k++) glow[k] = k == i ? 1f : 0f;
            invalidate(); return;
        }
        final float startPos = pos;
        final float[] g0 = glow.clone();
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(460);
        anim.setInterpolator(new OvershootInterpolator(1.5f));
        anim.addUpdateListener(a -> {
            float f = (Float) a.getAnimatedValue();
            pos = startPos + (sel - startPos) * f;
            float lin = Math.max(0f, Math.min(1f, f));
            for (int k = 0; k < glow.length; k++) {
                float tgt = k == sel ? 1f : 0f;
                glow[k] = g0[k] + (tgt - g0[k]) * lin;
            }
            invalidate();
        });
        anim.start();
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: downX = e.getX(); return true;
            case MotionEvent.ACTION_UP: {
                int i = (int) (e.getX() / (getWidth() / (float) labels.length));
                i = Math.max(0, Math.min(labels.length - 1, i));
                if (i != sel) {
                    performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    select(i, true);
                    if (listener != null) listener.onSelect(i);
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: return true;
        }
        return super.onTouchEvent(e);
    }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth(), h = getHeight();
        c.drawRoundRect(0, 0, w, h, h / 2, h / 2, bg);
        float cell = w / labels.length;
        float inset = 6 * d;
        // indicator, slightly stretched while moving
        float dist = Math.abs(pos - Math.round(pos));
        float stretch = 1f + dist * 0.5f;
        float iw = (cell - inset * 2) * stretch;
        float cx = (pos + 0.5f) * cell;
        r.set(cx - iw / 2, inset, cx + iw / 2, h - inset);
        c.drawRoundRect(r, (h - inset * 2) / 2, (h - inset * 2) / 2, ind);
        for (int i = 0; i < labels.length; i++) {
            float x = (i + 0.5f) * cell;
            float g = glow[i];
            int col = blend(p.navOff, p.navOn, g);
            ico.setColor(col); ico.setStrokeWidth(2f * d);
            txt.setColor(col);
            float s = 1f + 0.12f * g;
            drawIcon(c, i, x, h / 2 - 8 * d, d * s);
            c.drawText(labels[i], x, h / 2 + 18 * d, txt);
        }
    }

    private void drawIcon(Canvas c, int type, float cx, float cy, float u) {
        path.reset();
        switch (type) {
            case 0: // checklist
                for (int k = -1; k <= 1; k++) {
                    float y = cy + k * 6.5f * u;
                    c.drawPoint(cx - 8f * u, y, dotPaint(u));
                    path.moveTo(cx - 3f * u, y); path.lineTo(cx + 9f * u, y);
                }
                c.drawPath(path, ico);
                break;
            case 1: // pulse
                path.moveTo(cx - 10f * u, cy + 1f * u);
                path.lineTo(cx - 5f * u, cy + 1f * u);
                path.lineTo(cx - 2.5f * u, cy - 7f * u);
                path.lineTo(cx + 1.5f * u, cy + 8f * u);
                path.lineTo(cx + 4.5f * u, cy - 3f * u);
                path.lineTo(cx + 6f * u, cy + 1f * u);
                path.lineTo(cx + 10f * u, cy + 1f * u);
                c.drawPath(path, ico);
                break;
            default: // bars
                ico.setStrokeWidth(3.4f * getResources().getDisplayMetrics().density);
                float base = cy + 8f * u;
                path.moveTo(cx - 7f * u, base); path.lineTo(cx - 7f * u, base - 7f * u);
                path.moveTo(cx, base); path.lineTo(cx, base - 15f * u);
                path.moveTo(cx + 7f * u, base); path.lineTo(cx + 7f * u, base - 10f * u);
                c.drawPath(path, ico);
                break;
        }
    }

    private Paint dp;
    private Paint dotPaint(float u) {
        if (dp == null) { dp = new Paint(Paint.ANTI_ALIAS_FLAG); dp.setStrokeCap(Paint.Cap.ROUND); }
        dp.setColor(ico.getColor()); dp.setStrokeWidth(3.6f * u);
        return dp;
    }

    private static int blend(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
