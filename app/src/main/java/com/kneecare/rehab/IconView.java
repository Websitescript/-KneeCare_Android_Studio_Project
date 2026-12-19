package com.kneecare.rehab;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Small line icons drawn in code. */
class IconView extends View {
    static final int HOME = 0, DUMB = 1, BARS = 2, MORE = 3, BACK = 4, CHEV = 5, CHECK = 6, CAL = 7, BELL = 8,
            GEAR = 9, SUN = 10, MOON = 11, PLAY = 12, DROP = 13, PULSE = 14, INFO = 15, SHARE = 16, LOCK = 17,
            SAVE = 18, BOOK = 19, CLOCK = 20, HEART = 21, TROPHY = 22, PEN = 23, FIRE = 24, STAR = 25, DOWN = 26;

    private final int type;
    private final float sizeDp;
    private int color;
    private final Paint s = new Paint(Paint.ANTI_ALIAS_FLAG), f = new Paint(Paint.ANTI_ALIAS_FLAG);

    IconView(Context c, int type, float sizeDp, int color) {
        super(c);
        this.type = type; this.sizeDp = sizeDp; this.color = color;
    }

    void setColor(int c) { color = c; invalidate(); }

    @Override protected void onMeasure(int w, int h) {
        int px = (int) (sizeDp * getResources().getDisplayMetrics().density + 0.5f);
        setMeasuredDimension(px, px);
    }

    @Override protected void onDraw(Canvas c) {
        draw(c, type, getWidth() / 2f, getHeight() / 2f, getWidth() / 22f, color, s, f);
    }

    private static final Path P = new Path(), Q = new Path();
    private static final RectF R = new RectF();

    /** Draws icon within about +-10u of (cx,cy). */
    static void draw(Canvas c, int type, float cx, float cy, float u, int color, Paint s, Paint f) {
        s.setStyle(Paint.Style.STROKE); s.setStrokeCap(Paint.Cap.ROUND); s.setStrokeJoin(Paint.Join.ROUND);
        s.setStrokeWidth(1.9f * u); s.setColor(color);
        f.setStyle(Paint.Style.FILL); f.setColor(color);
        c.save(); c.translate(cx, cy); c.scale(u, u);
        s.setStrokeWidth(1.9f); // after scale, units are icon units
        P.reset();
        switch (type) {
            case HOME:
                P.moveTo(-9, 0); P.lineTo(0, -8); P.lineTo(9, 0);
                P.moveTo(-6, -2); P.lineTo(-6, 8); P.lineTo(6, 8); P.lineTo(6, -2);
                P.moveTo(-2, 8); P.lineTo(-2, 3); P.lineTo(2, 3); P.lineTo(2, 8);
                c.drawPath(P, s); break;
            case DUMB:
                s.setStrokeWidth(2.4f);
                c.drawLine(-5, 0, 5, 0, s);
                c.drawLine(-7.5f, -5, -7.5f, 5, s); c.drawLine(7.5f, -5, 7.5f, 5, s);
                c.drawLine(-10.5f, -3, -10.5f, 3, s); c.drawLine(10.5f, -3, 10.5f, 3, s); break;
            case BARS:
                s.setStrokeWidth(3.2f);
                c.drawLine(-6, 8, -6, 1, s); c.drawLine(0, 8, 0, -8, s); c.drawLine(6, 8, 6, -3, s); break;
            case MORE:
                c.drawLine(-9, -6, 9, -6, s); c.drawLine(-9, 0, 9, 0, s); c.drawLine(-9, 6, 9, 6, s); break;
            case BACK:
                P.moveTo(3, -8); P.lineTo(-6, 0); P.lineTo(3, 8); P.moveTo(-6, 0); P.lineTo(9, 0); c.drawPath(P, s); break;
            case CHEV:
                P.moveTo(-3, -7); P.lineTo(4, 0); P.lineTo(-3, 7); c.drawPath(P, s); break;
            case DOWN:
                P.moveTo(-7, -3); P.lineTo(0, 4); P.lineTo(7, -3); c.drawPath(P, s); break;
            case CHECK:
                s.setStrokeWidth(2.6f);
                P.moveTo(-8, 0); P.lineTo(-3, 6); P.lineTo(8, -6); c.drawPath(P, s); break;
            case CAL:
                R.set(-8, -6, 8, 8); c.drawRoundRect(R, 2, 2, s);
                c.drawLine(-8, -1, 8, -1, s); c.drawLine(-4, -9, -4, -4, s); c.drawLine(4, -9, 4, -4, s);
                c.drawCircle(-3, 3.5f, 1.2f, f); c.drawCircle(3, 3.5f, 1.2f, f); break;
            case BELL:
                R.set(-6, -8, 6, 4); c.drawArc(R, 180, 180, false, s);
                c.drawLine(-6, -2, -7.5f, 5, s); c.drawLine(6, -2, 7.5f, 5, s); c.drawLine(-7.5f, 5, 7.5f, 5, s);
                c.drawCircle(0, 8, 1.5f, f); break;
            case GEAR:
                c.drawCircle(0, 0, 6, s); c.drawCircle(0, 0, 2.4f, s);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    c.drawLine((float) Math.cos(a) * 6.5f, (float) Math.sin(a) * 6.5f, (float) Math.cos(a) * 9.2f, (float) Math.sin(a) * 9.2f, s);
                }
                break;
            case SUN:
                c.drawCircle(0, 0, 4, f);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    c.drawLine((float) Math.cos(a) * 6.6f, (float) Math.sin(a) * 6.6f, (float) Math.cos(a) * 9.2f, (float) Math.sin(a) * 9.2f, s);
                }
                break;
            case MOON:
                P.addCircle(0, 0, 8, Path.Direction.CW);
                Q.reset(); Q.addCircle(4.5f, -3.5f, 7, Path.Direction.CW);
                P.op(Q, Path.Op.DIFFERENCE);
                c.drawPath(P, f); break;
            case PLAY:
                P.moveTo(-5, -8); P.lineTo(8, 0); P.lineTo(-5, 8); P.close(); c.drawPath(P, f); break;
            case DROP:
                c.drawCircle(0, 3, 6, f);
                P.moveTo(0, -9); P.lineTo(-5.2f, 1); P.lineTo(5.2f, 1); P.close(); c.drawPath(P, f); break;
            case PULSE:
                P.moveTo(-10, 1); P.lineTo(-5, 1); P.lineTo(-2.5f, -7); P.lineTo(1.5f, 8); P.lineTo(4.5f, -3);
                P.lineTo(6, 1); P.lineTo(10, 1); c.drawPath(P, s); break;
            case INFO:
                c.drawCircle(0, 0, 8.5f, s); c.drawLine(0, -1, 0, 5, s); c.drawCircle(0, -4.5f, 1.2f, f); break;
            case SHARE:
                c.drawLine(0, -9, 0, 3, s);
                P.moveTo(-4, -5); P.lineTo(0, -9); P.lineTo(4, -5);
                P.moveTo(-8, 0); P.lineTo(-8, 8); P.lineTo(8, 8); P.lineTo(8, 0); c.drawPath(P, s); break;
            case LOCK:
                R.set(-6.5f, -1, 6.5f, 8.5f); c.drawRoundRect(R, 2, 2, s);
                R.set(-4, -9, 4, -1); c.drawArc(R, 180, 180, false, s);
                c.drawCircle(0, 4, 1.3f, f); break;
            case SAVE:
                R.set(-8, -8, 8, 8); c.drawRoundRect(R, 2, 2, s);
                R.set(-4, -8, 4, -3); c.drawRect(R, s);
                R.set(-5, 1, 5, 8); c.drawRect(R, s); break;
            case BOOK:
                P.moveTo(-9, -6); P.lineTo(-1, -4); P.lineTo(-1, 8); P.lineTo(-9, 6); P.close();
                P.moveTo(9, -6); P.lineTo(1, -4); P.lineTo(1, 8); P.lineTo(9, 6); P.close(); c.drawPath(P, s); break;
            case CLOCK:
                c.drawCircle(0, 0, 8.5f, s); c.drawLine(0, 0, 0, -5, s); c.drawLine(0, 0, 4, 2, s); break;
            case HEART:
                c.drawCircle(-4, -3, 4.6f, f); c.drawCircle(4, -3, 4.6f, f);
                P.moveTo(-8.5f, -1); P.lineTo(8.5f, -1); P.lineTo(0, 9); P.close(); c.drawPath(P, f); break;
            case TROPHY:
                P.moveTo(-6, -8); P.lineTo(6, -8); P.lineTo(5, 0); P.quadTo(0, 5, -5, 0); P.close(); c.drawPath(P, f);
                R.set(-1.2f, 3, 1.2f, 7); c.drawRect(R, f); R.set(-5, 7, 5, 9.5f); c.drawRect(R, f);
                R.set(-10, -7, -4, -1); c.drawArc(R, 90, 180, false, s);
                R.set(4, -7, 10, -1); c.drawArc(R, 270, 180, false, s); break;
            case PEN:
                s.setStrokeWidth(3.2f); c.drawLine(-6, 6, 5, -5, s);
                s.setStrokeWidth(1.6f); c.drawLine(-8, 8.5f, -3, 8.5f, s); break;
            case FIRE:
                P.moveTo(0, -9); P.cubicTo(6, -3, 8, 1, 5, 6); P.cubicTo(3, 9, -3, 9, -5, 6);
                P.cubicTo(-8, 1, -3, -2, 0, -9); P.close(); c.drawPath(P, f); break;
            case STAR:
                for (int i = 0; i < 10; i++) {
                    double a = -Math.PI / 2 + i * Math.PI / 5;
                    float r = i % 2 == 0 ? 9 : 4;
                    float x = (float) Math.cos(a) * r, y = (float) Math.sin(a) * r;
                    if (i == 0) P.moveTo(x, y); else P.lineTo(x, y);
                }
                P.close(); c.drawPath(P, f); break;
            default: break;
        }
        c.restore();
    }
}
