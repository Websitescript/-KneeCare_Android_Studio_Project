package com.kneecare.tracker;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

/** 0..10 dot scale for pain level. */
class PainDotsView extends View {
    interface Listener { void onChange(int v); }
    private final Pal p;
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint num = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tiny = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] scale = new float[11];
    private int value;
    private Listener listener;

    PainDotsView(Context c, Pal pal) {
        super(c);
        p = pal;
        float d = c.getResources().getDisplayMetrics().density;
        num.setTextAlign(Paint.Align.CENTER); num.setColor(0xFFFFFFFF); num.setTextSize(13 * d);
        num.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tiny.setTextAlign(Paint.Align.CENTER); tiny.setColor(p.sub); tiny.setTextSize(10 * d);
        tiny.setTypeface(Typeface.MONOSPACE);
    }

    void setListener(Listener l) { listener = l; }
    int getValue() { return value; }

    void setValue(int v, boolean animate) {
        value = v;
        if (!animate) { for (int i = 0; i < 11; i++) scale[i] = i == v ? 1f : 0f; invalidate(); return; }
        post(step);
    }

    private final Runnable step = new Runnable() {
        @Override public void run() {
            boolean more = false;
            for (int i = 0; i < 11; i++) {
                float t = i == value ? 1f : 0f;
                float n = scale[i] + (t - scale[i]) * 0.32f;
                if (Math.abs(t - n) < 0.01f) n = t; else more = true;
                scale[i] = n;
            }
            invalidate();
            if (more) postOnAnimation(this);
        }
    };

    static int tone(Pal p, int v) {
        if (v <= 3) return p.teal;
        if (v <= 6) return p.gold;
        return p.accent;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE || a == MotionEvent.ACTION_UP) {
            if (a == MotionEvent.ACTION_DOWN && getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            int i = Math.round((e.getX() - pad()) / step());
            i = Math.max(0, Math.min(10, i));
            if (i != value) {
                setValue(i, true);
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                if (listener != null) listener.onChange(i);
            }
            return true;
        }
        return super.onTouchEvent(e);
    }

    private float pad() { return 16 * getResources().getDisplayMetrics().density; }
    private float step() { return (getWidth() - pad() * 2) / 10f; }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float cy = 24 * d;
        for (int i = 0; i < 11; i++) {
            float x = pad() + i * step();
            boolean lit = i <= value;
            int col = lit ? tone(p, i) : (p.night ? 0xFF343434 : 0xFFD9D9D9);
            dot.setColor(col);
            float s = scale[i];
            c.drawCircle(x, cy, (lit ? 5f : 4f) * d + s * 9f * d, dot);
            if (s > 0.5f) { num.setAlpha((int) (255 * Math.min(1f, (s - 0.5f) * 2f))); c.drawText(String.valueOf(i), x, cy + 4.6f * d, num); }
            if (i == 0 || i == 5 || i == 10) { tiny.setColor(p.sub); c.drawText(String.valueOf(i), x, cy + 40 * d, tiny); }
        }
    }

    @Override protected void onMeasure(int w, int h) {
        float d = getResources().getDisplayMetrics().density;
        setMeasuredDimension(View.MeasureSpec.getSize(w), (int) (72 * d));
    }
}
