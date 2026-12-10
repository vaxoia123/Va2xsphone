package com.va2xs.phone.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Simple endless runner: 3 lanes, dodge, jump over low bars, slide under high bars, grab coins. */
final class RunnerGame {
    private static final class Obj {
        int lane, type; float y;
        Obj(int lane, int type, float y) { this.lane = lane; this.type = type; this.y = y; }
        int h() { return type == 0 ? 14 : 8; }
    }

    static final int GH = 122;
    static int lane, jump, slide, score, coins, ticks, spawnCd;
    static float speed;
    static boolean over;
    private static final List<Obj> objs = new ArrayList<>();
    private static final Random rnd = new Random();

    private RunnerGame() {}

    static void reset() {
        lane = 1; jump = 0; slide = 0; score = 0; coins = 0; ticks = 0; spawnCd = 10;
        speed = 2.2f; over = false;
        objs.clear();
    }

    static void key(int k) {
        if (over) {
            if (k == PhoneOverlay.ENTER) reset();
            return;
        }
        if (k == PhoneOverlay.LEFT && lane > 0) lane--;
        else if (k == PhoneOverlay.RIGHT && lane < 2) lane++;
        else if (k == PhoneOverlay.UP && jump == 0 && slide == 0) jump = 14;
        else if (k == PhoneOverlay.DOWN && jump == 0 && slide == 0) slide = 14;
    }

    static void tick() {
        if (over) return;
        ticks++;
        speed = Math.min(5f, 2.2f + ticks / 400f);
        if (jump > 0) jump--;
        if (slide > 0) slide--;
        if (ticks % 5 == 0) score++;

        if (--spawnCd <= 0) {
            int r = rnd.nextInt(10);
            int type = r < 3 ? 3 : (r < 6 ? 0 : (r < 8 ? 1 : 2));
            objs.add(new Obj(rnd.nextInt(3), type, -12));
            spawnCd = Math.max(9, (int) (34 - speed * 4));
        }

        int py = GH - 26;
        int ph = slide > 0 ? 8 : 16;
        int top = slide > 0 ? py + 8 : py;
        List<Obj> gone = new ArrayList<>();
        for (Obj o : objs) {
            o.y += speed;
            if (o.y > GH) { gone.add(o); continue; }
            if (o.lane != lane) continue;
            boolean overlap = o.y + o.h() > top && o.y < top + ph;
            if (!overlap) continue;
            if (o.type == 3) { coins++; gone.add(o); }
            else if (o.type == 0) over = true;
            else if (o.type == 1 && jump == 0) over = true;
            else if (o.type == 2 && slide == 0) over = true;
        }
        objs.removeAll(gone);
    }

    static void render(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h) {
        int lw = w / 3;
        g.fill(x, y, x + w, y + GH, 0xFF15202E);
        g.fill(x + lw, y, x + lw + 1, y + GH, 0xFF3C4C66);
        g.fill(x + 2 * lw, y, x + 2 * lw + 1, y + GH, 0xFF3C4C66);

        for (Obj o : objs) {
            int ox = x + o.lane * lw + 6, ow = lw - 12, oy = y + (int) o.y;
            int color = o.type == 0 ? 0xFFD64545 : o.type == 1 ? 0xFFE8A33D : o.type == 2 ? 0xFF9B59D0 : 0xFFFFD84D;
            if (o.type == 3) { ox += 6; ow -= 12; }
            g.fill(ox, oy, ox + ow, oy + o.h(), color);
        }

        int py = GH - 26;
        int px = x + lane * lw + 8, pw = lw - 16;
        int ph = slide > 0 ? 8 : 16;
        int top = (slide > 0 ? py + 8 : py) - (jump > 0 ? 14 : 0);
        g.fill(px, y + top, px + pw, y + top + ph, 0xFF4CD964);

        g.text(font, "Score " + (score + coins * 10), x + 2, y + GH + 4, 0xFFFFFFFF, false);
        g.text(font, "Arrows: move/jump/slide", x + 2, y + GH + 15, 0xFFB0B8C8, false);
        if (over) {
            g.fill(x + 4, y + 40, x + w - 4, y + 76, 0xE0000000);
            g.text(font, "Crashed!", x + 8, y + 46, 0xFFFF7777, true);
            g.text(font, "Enter = retry", x + 8, y + 58, 0xFFFFFFFF, false);
        }
    }
}
