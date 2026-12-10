package com.va2xs.phone.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** A chat with one contact. New messages appear live. */
public class MessagesScreen extends Screen {
    private final PhoneNet.Contact contact;
    private EditBox input;

    public MessagesScreen(PhoneNet.Contact contact) {
        super(Component.literal(contact.name()));
        this.contact = contact;
    }

    @Override
    protected void init() {
        int x = PhoneUi.left(this.width), y = PhoneUi.top(this.height), hh = PhoneUi.h(this.height);

        input = new EditBox(this.font, x + 10, y + hh - 50, 160, 18, Component.literal("Message"));
        input.setMaxLength(200);
        this.addRenderableWidget(input);

        this.addRenderableWidget(Button.builder(Component.literal("Send"), b -> send())
                .bounds(x + 10, y + hh - 28, 76, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Back"),
                b -> this.minecraft.gui.setScreen(new ContactsScreen("")))
                .bounds(x + 94, y + hh - 28, 76, 20).build());
    }

    private void send() {
        String t = input.getValue().trim();
        if (t.isEmpty()) return;
        PhoneNet.send(contact, t);
        input.setValue("");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        PhoneUi.frame(g, this.width, this.height);
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = PhoneUi.left(this.width), y = PhoneUi.top(this.height), hh = PhoneUi.h(this.height);

        g.text(this.font, contact.name(), x + 10, y + 12, 0xFFFFFFFF, true);

        List<String> lines = new ArrayList<>();
        for (String m : PhoneNet.chat(contact)) {
            for (int i = 0; i < m.length(); i += 27) lines.add(m.substring(i, Math.min(m.length(), i + 27)));
        }
        int rows = Math.max(1, (hh - 100) / 10);
        int from = Math.max(0, lines.size() - rows);
        for (int i = from; i < lines.size(); i++) {
            g.text(this.font, lines.get(i), x + 10, y + 28 + (i - from) * 10, 0xFFFFFFFF, false);
        }
        if (!PhoneNet.status.isEmpty()) {
            g.text(this.font, PhoneNet.status.length() > 30 ? PhoneNet.status.substring(0, 30) : PhoneNet.status,
                    x + 10, y + hh - 62, 0xFFFF9A9A, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
