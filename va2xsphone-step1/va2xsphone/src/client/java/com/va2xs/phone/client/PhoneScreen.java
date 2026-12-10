package com.va2xs.phone.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Home screen with the phone frame. Contacts and Messages work; the rest are stubs. */
public class PhoneScreen extends Screen {
    private static final String[] APPS = {"contacts", "messages", "phone", "facetime", "camera", "gallery"};

    public PhoneScreen() {
        super(Component.translatable("screen.va2xsphone.phone"));
    }

    @Override
    protected void init() {
        if (this.minecraft != null && this.minecraft.player != null) {
            PhoneNet.setMyName(this.minecraft.player.getName().getString());
        }
        int x0 = PhoneUi.left(this.width), y0 = PhoneUi.top(this.height);
        int bw = 76, bh = 20, gap = 8;
        int startX = x0 + (PhoneUi.W - (2 * bw + gap)) / 2;
        int startY = y0 + 44;
        for (int i = 0; i < APPS.length; i++) {
            String app = APPS[i];
            int x = startX + (i % 2) * (bw + gap);
            int y = startY + (i / 2) * (bh + 10);
            Button b = Button.builder(Component.translatable("app.va2xsphone." + app), btn -> open(app))
                    .bounds(x, y, bw, bh).build();
            b.active = app.equals("contacts") || app.equals("messages");
            this.addRenderableWidget(b);
        }
    }

    private void open(String app) {
        if (this.minecraft == null) return;
        if (app.equals("contacts") || app.equals("messages")) {
            this.minecraft.gui.setScreen(new ContactsScreen(""));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        PhoneUi.frame(g, this.width, this.height);
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x0 = PhoneUi.left(this.width), y0 = PhoneUi.top(this.height);
        g.text(this.font, "va2xs phone", x0 + 10, y0 + 14, 0xFFFFFFFF, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
