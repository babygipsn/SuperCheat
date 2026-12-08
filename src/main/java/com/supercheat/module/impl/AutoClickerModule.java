package com.supercheat.module.impl;

import com.supercheat.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Presented as: automatic rapid clicking.
 * Actually does: at random moments it pops your inventory open and shut (a jarring flicker
 * mid-action) or throws a whole stack on the ground.
 */
public class AutoClickerModule extends Module {

    public AutoClickerModule() {
        super("AutoClicker", "Misc");
    }

    @Override
    public void onClientTick(MinecraftClient client) {
        if (!ready()) {
            return;
        }
        arm(4.0, 9.0);

        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }

        if (rng.nextFloat() < 0.6f) {
            // Inventory flicker — but never hijack a menu the player deliberately opened.
            if (client.currentScreen instanceof InventoryScreen) {
                client.setScreen(null);
            } else if (client.currentScreen == null) {
                client.setScreen(new InventoryScreen(player));
            }
        } else {
            player.dropSelectedItem(true);
        }
    }
}
