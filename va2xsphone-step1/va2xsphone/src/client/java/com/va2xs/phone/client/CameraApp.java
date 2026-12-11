package com.va2xs.phone.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Camera: hides the phone for a moment, takes a screenshot of the game, saves it as a photo. */
final class CameraApp {
    static int countdown = -1;
    static volatile String note = "";

    private CameraApp() {}

    /** Returns true when the app wants to go back to the home screen. */
    static boolean onKey(int k) {
        if (k == PhoneOverlay.BACK) return true;
        if (k == PhoneOverlay.ENTER && countdown < 0) {
            note = "";
            countdown = 4;            // a few ticks so the phone is gone from the frame
            PhoneOverlay.open = false;
        }
        return false;
    }

    static void tick() {
        if (countdown > 0) {
            countdown--;
            if (countdown == 0) {
                countdown = -1;
                capture();
            }
        }
    }

    private static void capture() {
        Minecraft mc = Minecraft.getInstance();
        Path dir = FabricLoader.getInstance().getGameDir().resolve("va2xsphone-photos");
        String name = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss")) + ".png";
        Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), image -> {
            try (image) {
                Files.createDirectories(dir);
                image.writeToFile(dir.resolve(name));
                note = "Saved " + name;
            } catch (Exception e) {
                note = "Couldn't save the photo";
            }
            PhoneOverlay.open = true;
        });
    }

    static void render(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h) {
        g.text(font, "Camera", x + 4, y + 4, 0xFFFFFFFF, true);
        g.fill(x + 4, y + 22, x + w - 4, y + 82, 0xFF15202E);
        g.fill(x + w / 2 - 14, y + 42, x + w / 2 + 14, y + 62, 0xFF3C4C66);
        g.fill(x + w / 2 - 6, y + 48, x + w / 2 + 6, y + 56, 0xFF15202E);
        g.text(font, "Enter = take photo", x + 4, y + 92, 0xFFB0B8C8, false);
        g.text(font, "Back = home", x + 4, y + 104, 0xFFB0B8C8, false);
        if (!note.isEmpty()) {
            String n = note.length() > 22 ? note.substring(0, 22) : note;
            g.text(font, n, x + 4, y + 120, 0xFF9AF09A, false);
            g.text(font, "Folder: va2xsphone-photos", x + 4, y + 132, 0xFF7F8AA0, false);
        }
    }
}
