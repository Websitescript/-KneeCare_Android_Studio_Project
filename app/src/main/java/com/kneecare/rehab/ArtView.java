package com.kneecare.rehab;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Simple figure illustration for each exercise (drawn in a 100 x 56 box). */
class ArtView extends View {
    private final int idx;
    private final Pal pal;
    private final Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rf = new RectF();
    private float sc;
    private static final int SKIN = 0xFFE7AE88, SHIRT = 0xFF2F66C8, SHORTS = 0xFF1E3A6E, ARROW = 0xFF1565D8;

    ArtView(Context c, Pal pal, int index) { super(c); this.pal = pal; idx = index; }

    private float X(float v) { return v * sc; }

    private void line(Canvas c, float x1, float y1, float x2, float y2, int col, float w) {
        pt.setStyle(Paint.Style.STROKE); pt.setStrokeCap(Paint.Cap.ROUND); pt.setStrokeJoin(Paint.Join.ROUND);
        pt.setColor(col); pt.setStrokeWidth(w * sc);
        c.drawLine(X(x1), X(y1), X(x2), X(y2), pt);
    }

    private void leg(Canvas c, float hx, float hy, float kx, float ky, float ax, float ay, float tx, float ty) {
        line(c, hx, hy, kx, ky, SKIN, 5.2f);
        line(c, kx, ky, ax, ay, SKIN, 4.2f);
        line(c, ax, ay, tx, ty, SKIN, 3.4f);
        line(c, hx, hy, hx + (kx - hx) * 0.45f, hy + (ky - hy) * 0.45f, SHORTS, 6f);
    }

    private void torso(Canvas c, float sx, float sy, float hx, float hy, float headX, float headY) {
        line(c, sx, sy, hx, hy, SHIRT, 7f);
        pt.setStyle(Paint.Style.FILL); pt.setColor(SKIN);
        c.drawCircle(X(headX), X(headY), X(4.6f), pt);
    }

    private void arm(Canvas c, float sx, float sy, float ex, float ey) { line(c, sx, sy, ex, ey, SKIN, 3.2f); }

    private void arrow(Canvas c, float x1, float y1, float x2, float y2, boolean both) {
        line(c, x1, y1, x2, y2, ARROW, 1.5f);
        head(c, x1, y1, x2, y2);
        if (both) head(c, x2, y2, x1, y1);
    }

    private void head(Canvas c, float x1, float y1, float x2, float y2) {
        double a = Math.atan2(y2 - y1, x2 - x1);
        float l = 3.4f;
        pt.setStyle(Paint.Style.FILL); pt.setColor(ARROW);
        path.reset();
        path.moveTo(X(x2), X(y2));
        path.lineTo(X(x2 - l * (float) Math.cos(a - 0.5)), X(y2 - l * (float) Math.sin(a - 0.5)));
        path.lineTo(X(x2 - l * (float) Math.cos(a + 0.5)), X(y2 - l * (float) Math.sin(a + 0.5)));
        path.close();
        c.drawPath(path, pt);
    }

    private void dot(Canvas c, float x, float y, float r, int col) {
        pt.setStyle(Paint.Style.FILL); pt.setColor(col); c.drawCircle(X(x), X(y), X(r), pt);
    }

    @Override protected void onMeasure(int w, int h) {
        int mw = MeasureSpec.getSize(w);
        setMeasuredDimension(mw, (int) (mw * 0.56f));
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        sc = Math.min(w / 100f, h / 56f);
        c.save();
        c.translate((w - 100 * sc) / 2f, (h - 56 * sc) / 2f);
        pt.setStyle(Paint.Style.FILL);
        pt.setColor(pal.night ? 0xFF1B2B47 : 0xFFE4EDF8);
        rf.set(0, 0, X(100), X(56)); c.drawRoundRect(rf, X(6), X(6), pt);
        pt.setColor(pal.night ? 0xFF2A4068 : 0xFF9DB5D6);
        rf.set(X(4), X(46.5f), X(96), X(51)); c.drawRoundRect(rf, X(2), X(2), pt);
        drawPose(c);
        c.restore();
    }

    private void supine(Canvas c) {
        torso(c, 19, 41, 44, 41, 13, 40);
        arm(c, 22, 42, 36, 44.5f);
    }

    private void drawPose(Canvas c) {
        switch (idx) {
            case 0: // ankle toe
                leg(c, 44, 43, 62, 43, 80, 43, 82, 43); supine(c);
                leg(c, 44, 41, 62, 41, 79, 41, 85, 36);
                arrow(c, 90, 33, 90, 46, true); break;
            case 1: // knee press
                leg(c, 44, 43, 62, 43, 80, 43, 82, 43); supine(c);
                leg(c, 44, 41, 62, 41, 80, 41, 84, 38);
                dot(c, 62, 44.5f, 2.6f, ARROW); arrow(c, 62, 27, 62, 36, false); break;
            case 2: // heel press
                leg(c, 44, 43, 62, 43, 80, 43, 82, 43); supine(c);
                leg(c, 44, 41, 62, 41, 80, 41, 84, 38);
                arrow(c, 80, 26, 80, 36, false); break;
            case 3: // heel slide
                leg(c, 44, 43, 62, 43, 80, 43, 82, 43); supine(c);
                leg(c, 44, 41, 60, 27, 72, 41, 77, 38);
                arrow(c, 70, 48.5f, 88, 48.5f, true); break;
            case 4: // VMO
                leg(c, 44, 43, 62, 43, 80, 43, 82, 43); supine(c);
                leg(c, 44, 41, 62, 40, 80, 41, 84, 38);
                dot(c, 62, 44, 3.6f, ARROW); arrow(c, 54, 26, 54, 35, false); break;
            case 5: // SLR
                leg(c, 44, 43, 56, 30, 66, 43, 71, 43); supine(c);
                leg(c, 44, 41, 59.5f, 30, 75, 19, 79, 17);
                arrow(c, 86, 36, 86, 22, false); break;
            case 6: // side SLR
                leg(c, 44, 43, 62, 43, 80, 43, 84, 43);
                torso(c, 19, 41, 44, 41, 13, 38); arm(c, 20, 44, 12, 45);
                leg(c, 44, 39, 60, 32, 77, 25, 81, 23);
                arrow(c, 88, 38, 88, 22, false); break;
            case 7: // hamstring curl (prone)
                torso(c, 19, 41, 44, 41, 13, 42);
                leg(c, 44, 43, 62, 43, 80, 43, 84, 44);
                leg(c, 44, 41, 62, 41, 52, 26, 49, 23);
                arrow(c, 72, 38, 66, 24, false); break;
            case 8: // prone SLR
                torso(c, 19, 41, 44, 41, 13, 42);
                leg(c, 44, 43, 62, 43, 80, 43, 84, 44);
                leg(c, 44, 41, 62, 35, 80, 28, 84, 26);
                arrow(c, 90, 38, 90, 24, false); break;
            case 9: // leg extension (seated)
                line(c, 30, 36, 54, 36, 0xFF8AA3C8, 2.2f); line(c, 30, 36, 30, 12, 0xFF8AA3C8, 2.2f);
                line(c, 30, 36, 30, 46, 0xFF8AA3C8, 2f); line(c, 54, 36, 54, 46, 0xFF8AA3C8, 2f);
                torso(c, 38, 14, 40, 33, 38, 7);
                arm(c, 38, 16, 52, 26);
                leg(c, 40, 33, 62, 33, 64, 45, 69, 46);
                leg(c, 40, 33, 62, 33, 82, 28, 86, 24);
                arrow(c, 74, 42, 88, 32, false); break;
            case 10: // half squat
                line(c, 68, 12, 68, 46, 0xFF8AA3C8, 2.4f); line(c, 62, 12, 78, 12, 0xFF8AA3C8, 2.4f);
                torso(c, 38, 9, 36, 27, 39, 3.5f);
                leg(c, 36, 27, 50, 36, 40, 45, 46, 46);
                arm(c, 38, 11, 66, 17);
                arrow(c, 26, 14, 26, 28, false); break;
            case 11: // cycling
                pt.setStyle(Paint.Style.STROKE); pt.setColor(0xFF8AA3C8); pt.setStrokeWidth(X(2.2f));
                c.drawCircle(X(66), X(38), X(8.5f), pt);
                line(c, 66, 38, 66, 46, 0xFF8AA3C8, 2.2f); line(c, 56, 46, 82, 46, 0xFF8AA3C8, 2.2f);
                line(c, 36, 24, 36, 44, 0xFF8AA3C8, 2.2f); line(c, 31, 24, 42, 24, 0xFF8AA3C8, 2.6f);
                line(c, 74, 10, 74, 22, 0xFF8AA3C8, 2.2f); line(c, 66, 38, 74, 22, 0xFF8AA3C8, 2.2f);
                torso(c, 48, 9, 37, 22, 52, 4);
                arm(c, 47, 11, 73, 13);
                leg(c, 37, 22, 54, 30, 62, 42, 66, 43);
                dot(c, 66, 38, 2f, ARROW); break;
            case 12: // cross trainer
                line(c, 74, 8, 74, 46, 0xFF8AA3C8, 2.4f); line(c, 66, 8, 74, 8, 0xFF8AA3C8, 2.4f);
                line(c, 24, 46, 74, 46, 0xFF8AA3C8, 2.4f);
                torso(c, 46, 9, 46, 27, 46, 3.5f);
                arm(c, 46, 11, 70, 16);
                leg(c, 46, 27, 38, 37, 30, 44, 26, 46);
                leg(c, 46, 27, 56, 37, 62, 44, 66, 46);
                arrow(c, 28, 50, 66, 50, true); break;
            case 13: // bird dog
                torso(c, 30, 28, 58, 28, 23, 25);
                line(c, 30, 28, 30, 44, SKIN, 3.2f);
                line(c, 58, 28, 58, 42, SKIN, 5f); line(c, 58, 42, 67, 45, SKIN, 4f);
                line(c, 58, 28, 88, 27, SKIN, 4.6f); line(c, 58, 28, 76, 27, SHORTS, 6f);
                line(c, 30, 28, 10, 27, SKIN, 3.2f);
                arrow(c, 90, 36, 90, 22, true); break;
            default: // walking
                torso(c, 44, 12, 44, 28, 44, 5);
                leg(c, 44, 28, 52, 37, 56, 46, 61, 46);
                leg(c, 44, 28, 40, 38, 31, 44, 27, 46);
                arm(c, 44, 14, 52, 23); arm(c, 44, 14, 37, 23);
                arrow(c, 62, 9, 86, 9, false); break;
        }
    }
}
