package com.va2xs.phone.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** The phone as a HUD overlay: you keep walking while it's out. Controlled with arrow keys, Enter, Backspace. */
public final class PhoneOverlay {
    public static final int UP = 0, DOWN = 1, LEFT = 2, RIGHT = 3, ENTER = 4, BACK = 5;
    static final int W = 112, H = 186;
    private static final ZoneOffset GMT4 = ZoneOffset.ofHours(4);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final String[] APPS = {"Contacts", "Messages", "FaceTime", "Subway Runner", "Camera", "Gallery"};

    public static volatile boolean open = false;
    static int app = -1;   // -1 = home screen
    static int sel = 0;

    private PhoneOverlay() {}

    public static void toggle() {
        open = !open;
        if (!open) app = -1;
    }

    public static void tick(Minecraft mc) {
        if (mc.player != null) PhoneNet.setMyName(mc.player.getName().getString());
        if (FaceTimeApp.wantsAttention()) { // incoming call
            open = true;
            app = 2;
        }
        if (open && app == 3) RunnerGame.tick();
        CameraApp.tick();
        if (open && app == 5) GalleryApp.tick();
    }

    public static void key(int k) {
        Minecraft mc = Minecraft.getInstance();
        if (app == -1) {
            if (k == UP) sel = (sel + APPS.length - 1) % APPS.length;
            else if (k == DOWN) sel = (sel + 1) % APPS.length;
            else if (k == BACK) { open = false; }
            else if (k == ENTER) {
                if (sel == 0 || sel == 1) mc.gui.setScreen(new ContactsScreen(""));
                else if (sel == 2) app = 2;
                else if (sel == 3) { app = 3; RunnerGame.reset(); }
                else if (sel == 4) app = 4;
                else { app = 5; GalleryApp.open(); }
            }
        } else if (app == 2) {
            if (FaceTimeApp.onKey(k)) app = -1;
        } else if (app == 3) {
            if (k == BACK) app = -1;
            else RunnerGame.key(k);
        } else if (app == 4) {
            if (CameraApp.onKey(k)) app = -1;
        } else if (app == 5) {
            if (GalleryApp.onKey(k)) app = -1;
        }
    }

    public static void render(GuiGraphicsExtractor g) {
        if (!open) return;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int x = sw - W - 8, y = sh - H - 26;

        g.fill(x - 4, y - 4, x + W + 4, y + H + 4, 0xFF0A0A0E);
        g.fill(x, y, x + W, y + H, 0xFF243247);
        g.fill(x + W / 2 - 14, y, x + W / 2 + 14, y + 4, 0xFF0A0A0E);

        int cx = x + 6, cy = y + 18, cw = W - 12, ch = H - 24;
        ZonedDateTime now = ZonedDateTime.now(GMT4);
        g.text(font, "va2xs phone", x + 8, y + 6, 0xFFFFFFFF, true);
        g.text(font, now.format(TIME), x + W - 34, y + 6, 0xFFB0B8C8, false);

        if (app == -1) {
            for (int i = 0; i < APPS.length; i++) {
                int ry = cy + 4 + i * 22;
                g.fill(cx, ry, cx + cw, ry + 20, i == sel ? 0xFF4C6FA8 : 0xFF33445E);
                g.text(font, APPS[i], cx + 8, ry + 6, 0xFFFFFFFF, false);
            }
            g.text(font, now.format(TIME) + "  (GMT+4)", cx + 2, cy + 137, 0xFFFFFFFF, false);
            g.text(font, now.format(DAY), cx + 2, cy + 147, 0xFFB0B8C8, false);
            g.text(font, now.format(DATE), cx + 2, cy + 157, 0xFFB0B8C8, false);
        } else if (app == 2) {
            FaceTimeApp.render(g, font, cx, cy, cw, ch);
        } else if (app == 3) {
            RunnerGame.render(g, font, cx, cy, cw, ch);
        } else if (app == 4) {
            CameraApp.render(g, font, cx, cy, cw, ch);
        } else if (app == 5) {
            GalleryApp.render(g, font, cx, cy, cw, ch);
        }
    }
}
