package com.kneecare.rehab;

import android.content.Context;
import android.content.res.Configuration;

/** Colours for the light and dark themes. */
final class Pal {
    final boolean night;
    final int navy, blue, green, teal, gold, coral;
    final int bg, card, text, sub, line, soft, softGreen, softOrange, navText;

    /** mode: 0 follow system, 1 light, 2 dark */
    Pal(Context c, int mode) {
        boolean sys = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        night = mode == 2 || (mode == 0 && sys);
        navText = 0xFFFFFFFF;
        if (night) {
            navy = 0xFF0A2447; blue = 0xFF3B8BFF; green = 0xFF35C46B; teal = 0xFF2BC0A8;
            gold = 0xFFFFB547; coral = 0xFFFF6B5E;
            bg = 0xFF0B1424; card = 0xFF14213A; text = 0xFFEAF1FB; sub = 0xFF8FA3BE; line = 0xFF22324F;
            soft = 0xFF1A2E52; softGreen = 0xFF123A2A; softOrange = 0xFF3A2A1C;
        } else {
            navy = 0xFF0B3C85; blue = 0xFF1565D8; green = 0xFF1FAD52; teal = 0xFF14A38B;
            gold = 0xFFF5A623; coral = 0xFFE5483C;
            bg = 0xFFEAF3FC; card = 0xFFFFFFFF; text = 0xFF0E2A4D; sub = 0xFF5F7390; line = 0xFFDCE6F2;
            soft = 0xFFDCEBFB; softGreen = 0xFFDDF4E4; softOrange = 0xFFFDEBDD;
        }
    }

    static int alpha(int color, int a) { return (color & 0x00FFFFFF) | (a << 24); }

    static int blend(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    int painTone(int v) { return v <= 3 ? green : v <= 6 ? gold : coral; }
}
