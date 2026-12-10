package com.va2xs.phone.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Home screen: one button per app. Apps are stubs until later steps. */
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
            String app = APPS[i];
            int x = startX + (i % cols) * (w + gap);
            int y = startY + (i / cols) * (h + gap);
            this.addRenderableWidget(Button.builder(
                    Component.translatable("app.va2xsphone." + app),
                    b -> onAppClicked(app)).bounds(x, y, w, h).build());
        }
    }

    private void onAppClicked(String app) {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.displayClientMessage(Component.translatable("app.va2xsphone.soon"), true);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
