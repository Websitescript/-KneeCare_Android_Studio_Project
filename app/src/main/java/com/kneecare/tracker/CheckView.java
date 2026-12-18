package com.kneecare.tracker;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/** Round check with an animated tick. */
class CheckView extends View {
    interface Listener { void onChange(boolean checked); }
    private final Pal p;
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tickPath = new Path(), seg = new Path();
    private float prog; // 0 unchecked .. 1 checked
    private boolean checked;
    private Listener listener;

    CheckView(Context c, Pal pal) {
        super(c);
        p = pal;
        float d = c.getResources().getDisplayMetrics().density;
        ring.setStyle(Paint.Style.STROKE); ring.setStrokeWidth(2f * d);
        fill.setStyle(Paint.Style.FILL);
        tick.setStyle(Paint.Style.STROKE); tick.setStrokeWidth(2.6f * d);
        tick.setStrokeCap(Paint.Cap.ROUND); tick.setStrokeJoin(Paint.Join.ROUND); tick.setColor(0xFFFFFFFF);
        setOnClickListener(v -> { setChecked(!checked, true); if (listener != null) listener.onChange(checked); });
    }

    void setListener(Listener l) { listener = l; }
    boolean isChecked() { return checked; }

    void setChecked(boolean v, boolean animate) {
        checked = v;
        float target = v ? 1f : 0f;
        if (!animate) { prog = target; invalidate(); return; }
        ValueAnimator a = ValueAnimator.ofFloat(prog, target);
        a.setDuration(v ? 380 : 180);
        if (v) a.setInterpolator(new OvershootInterpolator(2.6f));
        a.addUpdateListener(x -> { prog = (Float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), cx = w / 2, cy = h / 2;
        float d = getResources().getDisplayMetrics().density;
        float r = 13 * d;
        float t = Math.max(0f, Math.min(1f, prog));
        ring.setColor(Pal.alpha(p.sub, 150));
        c.drawCircle(cx, cy, r - d, ring);
        if (t > 0f) {
            fill.setColor(p.accent);
            c.drawCircle(cx, cy, (r - d) * Math.max(0f, prog), fill);
            tickPath.reset();
            tickPath.moveTo(cx - 5.2f * d, cy + 0.4f * d);
            tickPath.lineTo(cx - 1.6f * d, cy + 4f * d);
            tickPath.lineTo(cx + 5.4f * d, cy - 3.6f * d);
            PathMeasure pm = new PathMeasure(tickPath, false);
            seg.reset();
            pm.getSegment(0, pm.getLength() * t, seg, true);
            c.drawPath(seg, tick);
        }
    }

    @Override protected void onMeasure(int w, int h) {
        int s = (int) (34 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(s, s);
    }
}
