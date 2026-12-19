package com.kneecare.rehab;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Pain trend line (0..10, negative = no data). */
class LineView extends View {
    private final Pal p;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path line = new Path(), fill = new Path();
    private float[] vals = new float[0];
    private String[] labels = new String[0];

    LineView(Context c, Pal pal) {
        super(c);
        p = pal;
        txt.setTextSize(10.5f * c.getResources().getDisplayMetrics().density);
        txt.setColor(p.sub);
    }

    void setData(float[] v, String[] l) { vals = v; labels = l; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth(), h = getHeight();
        float left = 28 * d, bottom = 20 * d, top = 8 * d, right = 8 * d;
        float ch = h - bottom - top, cw = w - left - right;
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1f); paint.setColor(p.line);
        txt.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i <= 5; i++) {
            float y = top + ch * (1 - i / 5f);
            c.drawLine(left, y, w - right, y, paint);
            c.drawText(String.valueOf(i * 2), left - 6 * d, y + 3.5f * d, txt);
        }
        int n = vals.length;
        if (n == 0) return;
        float prevX = -1, prevY = -1, firstX = -1, lastX = -1;
        line.reset(); fill.reset();
        boolean started = false;
        for (int i = 0; i < n; i++) {
            if (vals[i] < 0) continue;
            float x = left + (n == 1 ? cw / 2 : cw * i / (n - 1f));
            float y = top + ch * (1 - Math.min(10f, vals[i]) / 10f);
            if (!started) { line.moveTo(x, y); fill.moveTo(x, top + ch); fill.lineTo(x, y); firstX = x; started = true; }
            else { line.lineTo(x, y); fill.lineTo(x, y); }
            lastX = x; prevX = x; prevY = y;
        }
        if (!started) return;
        fill.lineTo(lastX, top + ch); fill.close();
        paint.setStyle(Paint.Style.FILL); paint.setColor(Pal.alpha(p.blue, 40));
        c.drawPath(fill, paint);
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.4f * d); paint.setColor(p.blue);
        paint.setStrokeJoin(Paint.Join.ROUND); paint.setStrokeCap(Paint.Cap.ROUND);
        c.drawPath(line, paint);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < n; i++) {
            if (vals[i] < 0) continue;
            float x = left + (n == 1 ? cw / 2 : cw * i / (n - 1f));
            float y = top + ch * (1 - Math.min(10f, vals[i]) / 10f);
            paint.setColor(p.card); c.drawCircle(x, y, 4.2f * d, paint);
            paint.setColor(p.blue); c.drawCircle(x, y, 3f * d, paint);
        }
        txt.setTextAlign(Paint.Align.CENTER);
        int every = n <= 8 ? 1 : n <= 31 ? 5 : 15;
        for (int i = 0; i < n; i++) {
            if (i % every != 0 && i != n - 1) continue;
            float x = left + (n == 1 ? cw / 2 : cw * i / (n - 1f));
            c.drawText(labels[i], x, h - 4 * d, txt);
        }
    }

    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), (int) (150 * getResources().getDisplayMetrics().density));
    }
}
