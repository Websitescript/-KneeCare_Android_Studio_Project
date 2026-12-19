package com.kneecare.rehab;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Completion bars (0..1 per day, negative = no data). */
class BarsView extends View {
    private final Pal p;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private float[] vals = new float[0];
    private String[] labels = new String[0];
    private float prog = 1f;
    private final float heightDp;

    BarsView(Context c, Pal pal, float heightDp) {
        super(c);
        p = pal; this.heightDp = heightDp;
        txt.setTextSize(10.5f * c.getResources().getDisplayMetrics().density);
        txt.setColor(p.sub);
    }

    void setData(float[] v, String[] l) {
        vals = v; labels = l;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(700); a.setInterpolator(new DecelerateInterpolator(2f));
        a.addUpdateListener(x -> { prog = (Float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        int n = vals.length;
        float w = getWidth(), h = getHeight();
        float left = 38 * d, bottom = 20 * d, top = 6 * d;
        float ch = h - bottom - top;
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1f); paint.setColor(p.line);
        txt.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i <= 4; i++) {
            float y = top + ch * (1 - i / 4f);
            c.drawLine(left, y, w, y, paint);
            c.drawText((i * 25) + "%", left - 6 * d, y + 3.5f * d, txt);
        }
        if (n == 0) return;
        float cell = (w - left) / n, bw = Math.min(cell * 0.62f, 22 * d);
        paint.setStyle(Paint.Style.FILL);
        txt.setTextAlign(Paint.Align.CENTER);
        int every = n <= 8 ? 1 : n <= 31 ? 5 : 15;
        for (int i = 0; i < n; i++) {
            float cx = left + (i + 0.5f) * cell;
            if (vals[i] >= 0) {
                float v = Math.min(1f, vals[i]) * prog;
                float bh = Math.max(3 * d, ch * v);
                paint.setColor(i == n - 1 ? p.blue : p.green);
                r.set(cx - bw / 2, top + ch - bh, cx + bw / 2, top + ch);
                c.drawRoundRect(r, bw / 4, bw / 4, paint);
            }
            if (i % every == 0 || i == n - 1) c.drawText(labels[i], cx, h - 4 * d, txt);
        }
    }

    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), (int) (heightDp * getResources().getDisplayMetrics().density));
    }
}
