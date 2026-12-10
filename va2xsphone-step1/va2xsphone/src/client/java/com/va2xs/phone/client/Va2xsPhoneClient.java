package com.va2xs.phone.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class Va2xsPhoneClient implements ClientModInitializer {
    public static KeyMapping OPEN_PHONE;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("va2xsphone", "main"));
        OPEN_PHONE = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.va2xsphone.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_PHONE.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new PhoneScreen());
                }
            }
        });
    }
}
