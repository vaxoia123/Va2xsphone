package com.va2xs.phone.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Home screen: one button per app. Apps are greyed-out stubs until later steps. */
public class PhoneScreen extends Screen {
    private static final String[] APPS = {"contacts", "messages", "phone", "facetime", "camera", "gallery"};

    public PhoneScreen() {
        super(Component.translatable("screen.va2xsphone.phone"));
    }

    @Override
    protected void init() {
        int w = 90, h = 20, gap = 6, cols = 2;
        int startX = this.width / 2 - (cols * w + (cols - 1) * gap) / 2;
        int startY = this.height / 2 - 40;
        for (int i = 0; i < APPS.length; i++) {
            int x = startX + (i % cols) * (w + gap);
            int y = startY + (i / cols) * (h + gap);
            Button b = Button.builder(
                    Component.translatable("app.va2xsphone." + APPS[i]),
                    btn -> { }).bounds(x, y, w, h).build();
            b.active = false; // stub until the app is built
            this.addRenderableWidget(b);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
