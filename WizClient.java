package ru.wizorigins;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class WizClient implements ClientModInitializer {
    private boolean openRequested;

    @Override
    public void onInitializeClient() {
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.wizorigins.menu", InputConstants.K, KeyMapping.Category.MISC));
        KeyMapping cast = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.wizorigins.cast", InputConstants.G, KeyMapping.Category.MISC));

        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenMenu.TYPE, (payload, context) -> openRequested = true);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (menu.consumeClick()) openRequested = true;
            while (cast.consumeClick()) ClientPlayNetworking.send(new Payloads.Cast());
            // ждём, пока закроется экран загрузки
            if (openRequested && client.gui.screen() == null) {
                openRequested = false;
                client.gui.setScreen(new ClassScreen());
            }
        });
    }
}
