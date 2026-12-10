package com.va2xs.phone.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Your friend code, add friends, and pick a contact to message. */
public class ContactsScreen extends Screen {
    private final String status;
    private EditBox myCode;
    private EditBox addBox;

    public ContactsScreen(String status) {
        super(Component.literal("Contacts"));
        this.status = status;
    }

    @Override
    protected void init() {
        int x = PhoneUi.left(this.width), y = PhoneUi.top(this.height);

        myCode = new EditBox(this.font, x + 10, y + 42, 160, 18, Component.literal("My code"));
        myCode.setMaxLength(600);
        myCode.setValue(PhoneNet.myCode());
        this.addRenderableWidget(myCode);

        addBox = new EditBox(this.font, x + 10, y + 80, 160, 18, Component.literal("Friend code"));
        addBox.setMaxLength(600);
        this.addRenderableWidget(addBox);

        this.addRenderableWidget(Button.builder(Component.literal("Add"), b -> {
            PhoneNet.Contact c = PhoneNet.parse(addBox.getValue());
            if (c == null) {
                this.minecraft.gui.setScreen(new ContactsScreen("That code doesn't look right"));
            } else {
                PhoneNet.addContact(c);
                this.minecraft.gui.setScreen(new ContactsScreen("Added " + c.name()));
            }
        }).bounds(x + 10, y + 102, 76, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Back"),
                b -> this.minecraft.gui.setScreen(new PhoneScreen())).bounds(x + 94, y + 102, 76, 20).build());

        List<PhoneNet.Contact> list = PhoneNet.contacts();
        for (int i = 0; i < Math.min(4, list.size()); i++) {
            PhoneNet.Contact c = list.get(i);
            this.addRenderableWidget(Button.builder(Component.literal(c.name()),
                    b -> this.minecraft.gui.setScreen(new MessagesScreen(c)))
                    .bounds(x + 10, y + 142 + i * 22, 160, 20).build());
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        PhoneUi.frame(g, this.width, this.height);
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = PhoneUi.left(this.width), y = PhoneUi.top(this.height);
        g.text(this.font, "Contacts", x + 10, y + 12, 0xFFFFFFFF, true);
        g.text(this.font, "Your code (click, Ctrl+A, Ctrl+C):", x + 10, y + 30, 0xFFB0B8C8, false);
        g.text(this.font, "Paste a friend's code:", x + 10, y + 68, 0xFFB0B8C8, false);
        if (!status.isEmpty()) g.text(this.font, status, x + 10, y + 128, 0xFFFFE08A, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
