package com.kneecare.rehab;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/** Rounded check box with an animated tick. */
class CheckView extends View {
    interface Listener { void onChange(boolean checked); }
    private final Pal p;
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG),
            tick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tp = new Path(), seg = new Path();
    private final RectF r = new RectF();
    private float prog;
    private boolean checked;
    private Listener listener;

    CheckView(Context c, Pal pal) {
        super(c);
        p = pal;
        float d = c.getResources().getDisplayMetrics().density;
        ring.setStyle(Paint.Style.STROKE); ring.setStrokeWidth(2f * d);
        tick.setStyle(Paint.Style.STROKE); tick.setStrokeWidth(2.6f * d); tick.setColor(0xFFFFFFFF);
        tick.setStrokeCap(Paint.Cap.ROUND); tick.setStrokeJoin(Paint.Join.ROUND);
        setOnClickListener(v -> { setChecked(!checked, true); if (listener != null) listener.onChange(checked); });
    }

    void setListener(Listener l) { listener = l; }
    boolean isChecked() { return checked; }

    void setChecked(boolean v, boolean animate) {
        checked = v;
        float t = v ? 1f : 0f;
        if (!animate) { prog = t; invalidate(); return; }
        ValueAnimator a = ValueAnimator.ofFloat(prog, t);
        a.setDuration(v ? 360 : 160);
        if (v) a.setInterpolator(new OvershootInterpolator(2.4f));
        a.addUpdateListener(x -> { prog = (Float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float cx = getWidth() / 2f, cy = getHeight() / 2f, h = 11 * d;
        ring.setColor(Pal.alpha(p.sub, 170));
        r.set(cx - h, cy - h, cx + h, cy + h);
        c.drawRoundRect(r, 6 * d, 6 * d, ring);
        float t = Math.max(0f, Math.min(1.2f, prog));
        if (t > 0f) {
            fill.setColor(p.green);
            float k = h * t;
            r.set(cx - k, cy - k, cx + k, cy + k);
            c.drawRoundRect(r, 6 * d, 6 * d, fill);
            tp.reset();
            tp.moveTo(cx - 5f * d, cy + 0.4f * d); tp.lineTo(cx - 1.5f * d, cy + 3.8f * d); tp.lineTo(cx + 5.2f * d, cy - 3.4f * d);
            PathMeasure pm = new PathMeasure(tp, false);
            seg.reset();
            pm.getSegment(0, pm.getLength() * Math.min(1f, t), seg, true);
            c.drawPath(seg, tick);
        }
    }

    @Override protected void onMeasure(int w, int h) {
        int s = (int) (34 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(s, s);
    }
}
