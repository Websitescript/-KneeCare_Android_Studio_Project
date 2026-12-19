package com.kneecare.rehab;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** The KneeCare mark: flexed knee with a range-of-motion arc. */
class LogoView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final boolean tile;

    LogoView(Context c, boolean withTile) { super(c); tile = withTile; }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), k = w / 108f;
        if (tile) {
            p.setStyle(Paint.Style.FILL); p.setColor(0xFF0F4FB4);
            r.set(0, 0, w, w); c.drawRoundRect(r, 24 * k, 24 * k, p);
        }
        p.setColor(0xFFFFFFFF); p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(12 * k); c.drawLine(70 * k, 27 * k, 48 * k, 53 * k, p);
        p.setStrokeWidth(11 * k); c.drawLine(48 * k, 61 * k, 68 * k, 85 * k, p);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(46 * k, 57 * k, 10.5f * k, p);
        p.setColor(0xFFBFD9FF); c.drawCircle(46 * k, 57 * k, 4.8f * k, p);
        p.setColor(0xFF35D07F); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4 * k);
        r.set(22 * k, 33 * k, 70 * k, 81 * k);
        c.drawArc(r, -38, 76, false, p);
    }
}
