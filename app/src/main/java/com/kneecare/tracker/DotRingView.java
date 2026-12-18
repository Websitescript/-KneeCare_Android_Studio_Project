package com.kneecare.tracker;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/** Ring of dots, one per exercise. Lit dots = exercises done. */
class DotRingView extends View {
    private final Pal p;
    private final int total;
    private final float[] cur, from, to;
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int done;
    private ValueAnimator anim;

    DotRingView(Context c, Pal pal, int total) {
        super(c);
        p = pal; this.total = total;
        cur = new float[total]; from = new float[total]; to = new float[total];
        float d = c.getResources().getDisplayMetrics().density;
        big.setColor(p.heroText); big.setTextAlign(Paint.Align.CENTER);
        big.setTextSize(38 * d); big.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        small.setColor(p.heroSub); small.setTextAlign(Paint.Align.CENTER);
        small.setTextSize(10.5f * d); small.setTypeface(Typeface.MONOSPACE); small.setLetterSpacing(0.12f);
    }

    void set(int n, boolean animate) {
        done = n;
        for (int i = 0; i < total; i++) { from[i] = cur[i]; to[i] = i < n ? 1f : 0f; }
        if (anim != null) anim.cancel();
        if (!animate) { System.arraycopy(to, 0, cur, 0, total); invalidate(); return; }
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(420);
        anim.setInterpolator(new OvershootInterpolator(2.2f));
        anim.addUpdateListener(a -> {
            float f = (Float) a.getAnimatedValue();
            for (int i = 0; i < total; i++) cur[i] = from[i] + (to[i] - from[i]) * f;
            invalidate();
        });
        anim.start();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), cx = w / 2f, cy = h / 2f;
        float d = getResources().getDisplayMetrics().density;
        float ring = Math.min(w, h) / 2f - 9 * d;
        for (int i = 0; i < total; i++) {
            double a = -Math.PI / 2 + i * 2 * Math.PI / total;
            float x = cx + (float) Math.cos(a) * ring, y = cy + (float) Math.sin(a) * ring;
            float t = Math.max(0f, Math.min(1.4f, cur[i]));
            dot.setColor(p.heroDot);
            c.drawCircle(x, y, 3.4f * d, dot);
            if (t > 0f) {
                dot.setColor(p.accent);
                c.drawCircle(x, y, (3.4f + 1.6f * t) * d, dot);
            }
        }
        c.drawText(String.valueOf(done), cx, cy + 10 * d, big);
        c.drawText("OF " + total, cx, cy + 30 * d, small);
    }

    @Override protected void onMeasure(int w, int h) {
        int s = (int) (136 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(s, s);
    }
}
