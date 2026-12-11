package com.va2xs.phone.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Gallery: browse the photos the Camera app saved. Left/Right = previous/next. */
final class GalleryApp {
    private static final Identifier TEX = Identifier.fromNamespaceAndPath("va2xsphone", "gallery/current");

    private static List<Path> files = new ArrayList<>();
    private static int index = 0;
    private static boolean needLoad = false;
    private static boolean hasTex = false;
    private static int imgW = 1, imgH = 1;
    private static String note = "";

    private GalleryApp() {}

    static void open() {
        files = new ArrayList<>();
        Path dir = FabricLoader.getInstance().getGameDir().resolve("va2xsphone-photos");
        if (Files.isDirectory(dir)) {
            try (Stream<Path> s = Files.list(dir)) {
                files = new ArrayList<>(s.filter(p -> p.toString().endsWith(".png"))
                        .sorted(Comparator.reverseOrder()).toList()); // newest first (names are timestamps)
            } catch (Exception e) {
                note = "Couldn't read the photos folder";
            }
        }
        index = 0;
        hasTex = false;
        note = "";
        needLoad = !files.isEmpty();
    }

    /** Returns true when the app wants to go back to the home screen. */
    static boolean onKey(int k) {
        if (k == PhoneOverlay.BACK) return true;
        if (k == PhoneOverlay.LEFT && index > 0) { index--; needLoad = true; }
        else if (k == PhoneOverlay.RIGHT && index < files.size() - 1) { index++; needLoad = true; }
        return false;
    }

    /** Called every client tick while the Gallery is open (loads on the game thread). */
    static void tick() {
        if (!needLoad || files.isEmpty()) return;
        needLoad = false;
        try (InputStream in = Files.newInputStream(files.get(index))) {
            NativeImage img = NativeImage.read(in);
            imgW = Math.max(1, img.getWidth());
            imgH = Math.max(1, img.getHeight());
            Minecraft.getInstance().getTextureManager().register(TEX, new DynamicTexture(() -> "va2xsphone_gallery", img));
            hasTex = true;
            note = "";
        } catch (Exception e) {
            hasTex = false;
            note = "Couldn't open this photo";
        }
    }

    static void render(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h) {
        g.text(font, "Gallery", x + 4, y + 4, 0xFFFFFFFF, true);
        if (files.isEmpty()) {
            g.text(font, "No photos yet.", x + 4, y + 24, 0xFFB0B8C8, false);
            g.text(font, "Take one in Camera.", x + 4, y + 36, 0xFFB0B8C8, false);
        } else {
            int boxW = w - 8, boxH = 84;
            g.fill(x + 4, y + 18, x + 4 + boxW, y + 18 + boxH, 0xFF15202E);
            if (hasTex) {
                float scale = Math.min((float) boxW / imgW, (float) boxH / imgH);
                int dw = Math.max(1, (int) (imgW * scale)), dh = Math.max(1, (int) (imgH * scale));
                int bx = x + 4 + (boxW - dw) / 2, by = y + 18 + (boxH - dh) / 2;
                g.blit(RenderPipelines.GUI_TEXTURED, TEX, bx, by, 0f, 0f, dw, dh, imgW, imgH, imgW, imgH);
            }
            g.text(font, (index + 1) + " / " + files.size(), x + 4, y + 108, 0xFFFFFFFF, false);
            g.text(font, "Left/Right = browse", x + 4, y + 120, 0xFFB0B8C8, false);
        }
        if (!note.isEmpty()) g.text(font, note, x + 4, y + 132, 0xFFFFE08A, false);
        g.text(font, "Back = home", x + 4, y + h - 12, 0xFFB0B8C8, false);
    }
}
