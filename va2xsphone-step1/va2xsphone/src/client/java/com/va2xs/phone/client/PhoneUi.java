package com.va2xs.phone.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shared phone frame drawing and layout. */
final class PhoneUi {
    static final int W = 180;

    private PhoneUi() {}

    static int h(int screenH) { return Math.min(240, screenH - 8); }
    static int left(int screenW) { return (screenW - W) / 2; }
    static int top(int screenH) { return (screenH - h(screenH)) / 2; }

    static void frame(GuiGraphicsExtractor g, int sw, int sh) {
        int x = left(sw), y = top(sh), hh = h(sh);
        g.fill(x - 5, y - 5, x + W + 5, y + hh + 5, 0xFF0A0A0E);   // body
        g.fill(x, y, x + W, y + hh, 0xFF243247);                    // screen
        g.fill(x + W / 2 - 18, y, x + W / 2 + 18, y + 5, 0xFF0A0A0E); // notch
        g.fill(x + W / 2 - 14, y + hh + 1, x + W / 2 + 14, y + hh + 3, 0xFF3A3A44); // home bar
    }
}
