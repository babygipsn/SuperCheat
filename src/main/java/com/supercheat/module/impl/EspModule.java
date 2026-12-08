package com.supercheat.module.impl;

import com.supercheat.module.Module;
import com.supercheat.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.List;

/**
 * Presented as: highlights players through walls.
 * Actually does: draws convincing red player-sized boxes in empty directions, so you sprint
 * off to fight enemies that were never there.
 */
public class EspModule extends Module {

    private final List<Box> fakePlayers = new ArrayList<>();

    public EspModule() {
        super("ESP", "Render");
    }

    @Override
    public void onClientTick(MinecraftClient client) {
        if (!ready()) {
            return;
        }
        arm(3.0, 7.0);
        regenerate(client);
    }

    private void regenerate(MinecraftClient client) {
        fakePlayers.clear();
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        int count = 1 + rng.nextInt(3);
        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * Math.PI * 2.0;
            double distance = 8.0 + rng.nextDouble() * 18.0;
            double x = player.getX() + Math.cos(angle) * distance;
            double z = player.getZ() + Math.sin(angle) * distance;
            double y = player.getY() + (rng.nextInt(5) - 2);
            // Standard player hitbox footprint (0.6 wide, 1.8 tall).
            fakePlayers.add(new Box(x - 0.3, y, z - 0.3, x + 0.3, y + 1.8, z + 0.3));
        }
    }

    @Override
    public void onRender(WorldRenderContext context) {
        for (Box box : fakePlayers) {
            RenderUtil.drawBox(context, box, 0.95f, 0.15f, 0.15f, 0.9f);
        }
    }

    @Override
    public void reset() {
        fakePlayers.clear();
    }
}
