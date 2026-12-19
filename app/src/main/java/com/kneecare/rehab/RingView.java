package com.kneecare.rehab;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Circular progress with percentage in the middle. */
class RingView extends View {
    private final Pal p;
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private float shown, target;
    private int done, total;
    private final String caption;
    private ValueAnimator anim;
    private float sizeDp = 176;

    RingView size(float dp) { sizeDp = dp; return this; }

    RingView(Context c, Pal pal, int total, String caption) {
        super(c);
        p = pal; this.total = total; this.caption = caption;
        arc.setStyle(Paint.Style.STROKE); arc.setStrokeCap(Paint.Cap.ROUND);
        big.setTextAlign(Paint.Align.CENTER); big.setColor(p.text);
        big.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        small.setTextAlign(Paint.Align.CENTER); small.setColor(p.sub);
    }

    void set(int d, boolean animate) {
        done = d;
        target = total == 0 ? 0f : d / (float) total;
        if (anim != null) anim.cancel();
        if (!animate) { shown = target; invalidate(); return; }
        final float from = shown;
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(700); anim.setInterpolator(new DecelerateInterpolator(2f));
        anim.addUpdateListener(a -> { shown = from + (target - from) * (Float) a.getAnimatedValue(); invalidate(); });
        anim.start();
    }

    @Override protected void onDraw(Canvas c) {
        float dn = getResources().getDisplayMetrics().density;
        float w = getWidth(), h = getHeight(), sw = 13 * dn;
        r.set(sw / 2, sw / 2, w - sw / 2, h - sw / 2);
        arc.setStrokeWidth(sw);
        arc.setColor(p.night ? 0xFF22324F : 0xFFD3E4F5);
        c.drawArc(r, 0, 360, false, arc);
        arc.setColor(p.green);
        if (shown > 0f) c.drawArc(r, -90, 360f * Math.min(1f, shown), false, arc);
        big.setTextSize(w * 0.26f);
        c.drawText(Math.round(shown * 100) + "%", w / 2, h / 2 + w * 0.02f, big);
        small.setTextSize(w * 0.085f);
        c.drawText(caption, w / 2, h / 2 + w * 0.15f, small);
        small.setTextSize(w * 0.09f);
        c.drawText(done + " / " + total, w / 2, h / 2 + w * 0.26f, small);
    }

    @Override protected void onMeasure(int w, int h) {
        int s = (int) (sizeDp * getResources().getDisplayMetrics().density);
        setMeasuredDimension(s, s);
    }
}
