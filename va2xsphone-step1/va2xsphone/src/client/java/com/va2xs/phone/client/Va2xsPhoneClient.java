package com.va2xs.phone.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class Va2xsPhoneClient implements ClientModInitializer {
    public static KeyMapping OPEN_PHONE, K_UP, K_DOWN, K_LEFT, K_RIGHT, K_ENTER, K_BACK, K_ALT;

    private static KeyMapping reg(String id, int key, KeyMapping.Category c) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.va2xsphone." + id, InputConstants.Type.KEYBOARD, key, c));
    }

    @Override
    public void onInitializeClient() {
        PhoneNet.start();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("va2xsphone", "main"));
        OPEN_PHONE = reg("open", InputConstants.KEY_P, category);
        K_UP = reg("up", 265, category);
        K_DOWN = reg("down", 264, category);
        K_LEFT = reg("left", 263, category);
        K_RIGHT = reg("right", 262, category);
        K_ENTER = reg("enter", 257, category);
        K_BACK = reg("back", 259, category);
        K_ALT = reg("mouse", 342, category);

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("va2xsphone", "phone"),
                (graphics, tickCounter) -> PhoneOverlay.render(graphics));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean usable = client.player != null && client.gui.screen() == null;
            while (OPEN_PHONE.consumeClick()) if (usable) PhoneOverlay.toggle();
            boolean act = usable && PhoneOverlay.open;
            while (K_UP.consumeClick()) if (act) PhoneOverlay.key(PhoneOverlay.UP);
            while (K_DOWN.consumeClick()) if (act) PhoneOverlay.key(PhoneOverlay.DOWN);
            while (K_LEFT.consumeClick()) if (act) PhoneOverlay.key(PhoneOverlay.LEFT);
            while (K_RIGHT.consumeClick()) if (act) PhoneOverlay.key(PhoneOverlay.RIGHT);
            while (K_ENTER.consumeClick()) if (act) PhoneOverlay.key(PhoneOverlay.ENTER);
            while (K_BACK.consumeClick()) if (act) PhoneOverlay.key(PhoneOverlay.BACK);
            while (K_ALT.consumeClick()) if (act) client.gui.setScreen(new PhoneScreen());
            if (client.player != null) PhoneOverlay.tick(client);
        });
    }
}
