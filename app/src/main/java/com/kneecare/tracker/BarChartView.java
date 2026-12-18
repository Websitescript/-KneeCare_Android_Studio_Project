package com.kneecare.tracker;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Seven-day bar chart. */
class BarChartView extends View {
    private final Pal p;
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lab = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private float[] vals = new float[0];
    private String[] labels = new String[0];
    private int today = -1;
    private float prog = 1f;

    BarChartView(Context c, Pal pal) {
        super(c);
        p = pal;
        float d = c.getResources().getDisplayMetrics().density;
        lab.setTextAlign(Paint.Align.CENTER); lab.setTextSize(10.5f * d); lab.setTypeface(Typeface.MONOSPACE);
    }

    void setData(float[] v, String[] l, int todayIdx) {
        vals = v; labels = l; today = todayIdx;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(650); a.setInterpolator(new DecelerateInterpolator(2f));
        a.addUpdateListener(x -> { prog = (Float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        int n = vals.length;
        if (n == 0) return;
        float w = getWidth(), h = getHeight();
        float labelH = 22 * d, top = 6 * d;
        float cell = w / n, bw = Math.min(cell * 0.5f, 26 * d);
        float chartH = h - labelH - top;
        for (int i = 0; i < n; i++) {
            float cx = (i + 0.5f) * cell;
            r.set(cx - bw / 2, top, cx + bw / 2, top + chartH);
            bar.setColor(p.night ? 0xFF262626 : 0xFFEDEDED);
            c.drawRoundRect(r, bw / 2, bw / 2, bar);
            float v = Math.max(0f, Math.min(1f, vals[i])) * prog;
            if (v > 0f) {
                float bh = Math.max(bw, chartH * v);
                r.set(cx - bw / 2, top + chartH - bh, cx + bw / 2, top + chartH);
                bar.setColor(i == today ? p.accent : p.text);
                c.drawRoundRect(r, bw / 2, bw / 2, bar);
            }
            lab.setColor(i == today ? p.accent : p.sub);
            c.drawText(labels[i], cx, h - 4 * d, lab);
        }
    }

    @Override protected void onMeasure(int w, int h) {
        float d = getResources().getDisplayMetrics().density;
        setMeasuredDimension(View.MeasureSpec.getSize(w), (int) (132 * d));
    }
}
