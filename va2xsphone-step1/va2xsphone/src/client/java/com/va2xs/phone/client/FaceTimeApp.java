package com.va2xs.phone.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Placeholder until round 4 adds voice calls. */
final class FaceTimeApp {
    private FaceTimeApp() {}

    static boolean wantsAttention() { return false; }

    /** Returns true when the app wants to go back to the home screen. */
    static boolean onKey(int k) { return k == PhoneOverlay.BACK; }

    static void render(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h) {
        g.text(font, "FaceTime", x + 4, y + 8, 0xFFFFFFFF, true);
        g.text(font, "Coming in round 4", x + 4, y + 24, 0xFFB0B8C8, false);
    }
}
