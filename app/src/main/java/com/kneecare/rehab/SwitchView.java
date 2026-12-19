package com.kneecare.rehab;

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
    boolean isOn() { return on; }

    void set(boolean v, boolean animate) {
        on = v;
        float t = v ? 1f : 0f;
        if (!animate) { pos = t; invalidate(); return; }
        ValueAnimator a = ValueAnimator.ofFloat(pos, t);
        a.setDuration(240); a.setInterpolator(new OvershootInterpolator(1.4f));
        a.addUpdateListener(x -> { pos = (Float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth(), h = getHeight();
        float t = Math.max(0f, Math.min(1f, pos));
        paint.setColor(Pal.blend(p.night ? 0xFF3A4A66 : 0xFFC5D2E3, p.blue, t));
        rect.set(0, 0, w, h);
        c.drawRoundRect(rect, h / 2, h / 2, paint);
        paint.setColor(0xFFFFFFFF);
        c.drawCircle(h / 2 + (w - h) * pos, h / 2, h / 2 - 3 * d, paint);
    }

    @Override protected void onMeasure(int w, int h) {
        float d = getResources().getDisplayMetrics().density;
        setMeasuredDimension((int) (50 * d), (int) (30 * d));
    }
}
