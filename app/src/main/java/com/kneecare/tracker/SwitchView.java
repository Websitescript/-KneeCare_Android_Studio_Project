package com.kneecare.tracker;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/** Pill toggle. */
class SwitchView extends View {
    interface Listener { void onChange(boolean on); }
    private final Pal p;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float pos;
    private boolean on;
    private Listener listener;

    SwitchView(Context c, Pal pal) {
        super(c);
        p = pal;
        setOnClickListener(v -> { set(!on, true); if (listener != null) listener.onChange(on); });
    }

    void setListener(Listener l) { listener = l; }

    void set(boolean v, boolean animate) {
        on = v;
        float target = v ? 1f : 0f;
        if (!animate) { pos = target; invalidate(); return; }
        ValueAnimator a = ValueAnimator.ofFloat(pos, target);
        a.setDuration(260); a.setInterpolator(new OvershootInterpolator(1.6f));
        a.addUpdateListener(x -> { pos = (Float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth(), h = getHeight();
        float t = Math.max(0f, Math.min(1f, pos));
        int off = p.night ? 0xFF3A3A3A : 0xFFD0D0D0;
        paint.setColor(blend(off, p.accent, t));
        rect.set(0, 0, w, h);
        c.drawRoundRect(rect, h / 2, h / 2, paint);
        float r = h / 2 - 3 * d;
        float x = h / 2 + (w - h) * pos;
        paint.setColor(0xFFFFFFFF);
        c.drawCircle(x, h / 2, r, paint);
    }

    private static int blend(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    @Override protected void onMeasure(int w, int h) {
        float d = getResources().getDisplayMetrics().density;
        setMeasuredDimension((int) (52 * d), (int) (30 * d));
    }
}
