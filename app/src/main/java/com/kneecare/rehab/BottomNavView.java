package com.kneecare.rehab;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

/** Flat bottom bar: Home, Exercises, Progress, More. */
class BottomNavView extends View {
    interface Listener { void onSelect(int i); }
    private static final String[] LABELS = {"Home", "Exercises", "Progress", "More"};
    private static final int[] ICONS = {IconView.HOME, IconView.DUMB, IconView.BARS, IconView.MORE};
    private final Pal p;
    private final Paint bg = new Paint(), line = new Paint(), s = new Paint(Paint.ANTI_ALIAS_FLAG),
            f = new Paint(Paint.ANTI_ALIAS_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] pop = new float[4];
    private int sel;
    private Listener listener;

    BottomNavView(Context c, Pal pal) {
        super(c);
        p = pal;
        float d = c.getResources().getDisplayMetrics().density;
        bg.setColor(p.card); line.setColor(p.line);
        t.setTextAlign(Paint.Align.CENTER); t.setTextSize(11.5f * d);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setElevation(6 * d);
    }

    void setListener(Listener l) { listener = l; }

    void select(int i) {
        if (i == sel) return;
        sel = i;
        pop[i] = 1f;
        postOnAnimation(new Runnable() {
            @Override public void run() {
                boolean more = false;
                for (int k = 0; k < 4; k++) { pop[k] *= 0.86f; if (pop[k] < 0.01f) pop[k] = 0f; else more = true; }
                invalidate();
                if (more) postOnAnimation(this);
            }
        });
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) return true;
        if (e.getActionMasked() == MotionEvent.ACTION_UP) {
            int i = Math.max(0, Math.min(3, (int) (e.getX() / (getWidth() / 4f))));
            performHapticFeedback(HapticFeedbackConstants_TICK());
            if (listener != null) listener.onSelect(i);
            return true;
        }
        return super.onTouchEvent(e);
    }

    private static int HapticFeedbackConstants_TICK() { return android.view.HapticFeedbackConstants.KEYBOARD_TAP; }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth(), cell = w / 4f;
        c.drawRect(0, 0, w, getHeight(), bg);
        c.drawRect(0, 0, w, 1f, line);
        for (int i = 0; i < 4; i++) {
            int col = i == sel ? p.blue : p.sub;
            float cx = (i + 0.5f) * cell;
            float u = d * (1f + 0.18f * pop[i]);
            IconView.draw(c, ICONS[i], cx, 24 * d - 3 * d * pop[i], u, col, s, f);
            t.setColor(col);
            c.drawText(LABELS[i], cx, 50 * d, t);
        }
    }

    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), (int) (60 * getResources().getDisplayMetrics().density));
    }
}
