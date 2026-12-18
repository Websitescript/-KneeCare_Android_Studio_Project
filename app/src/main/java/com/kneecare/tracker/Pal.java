package com.kneecare.tracker;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;

/** Colour palette: Nothing-style neutrals with a coral accent, light and dark. */
final class Pal {
    final boolean night;
    final int bg, card, text, sub, line, accent, teal, gold;
    final int heroBg, heroText, heroSub, heroDot;
    final int navBg, navIndicator, navOn, navOff;

    Pal(Context c) {
        night = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        accent = 0xFFF2453D;
        teal = 0xFF2BB5A0;
        gold = 0xFFFFB547;
        heroText = Color.WHITE;
        heroSub = 0xFF9A9A9A;
        navOn = Color.WHITE;
        navOff = 0xFF8E8E8E;
        if (night) {
            bg = 0xFF0A0A0A; card = 0xFF171717; text = 0xFFF2F2F2; sub = 0xFF8E8E8E; line = 0xFF262626;
            heroBg = 0xFF1E1E1E; heroDot = 0xFF3A3A3A;
            navBg = 0xFF262626; navIndicator = 0xFF3D3D3D;
        } else {
            bg = 0xFFF0F0F0; card = Color.WHITE; text = 0xFF111111; sub = 0xFF7C7C7C; line = 0xFFE4E4E4;
            heroBg = 0xFF111111; heroDot = 0xFF3A3A3A;
            navBg = 0xFF111111; navIndicator = 0xFF2E2E2E;
        }
    }

    static int alpha(int color, int a) { return (color & 0x00FFFFFF) | (a << 24); }
}
