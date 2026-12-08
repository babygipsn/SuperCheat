package com.supercheat.module.impl;

import com.supercheat.SuperCheatClient;
import com.supercheat.module.Module;
import com.supercheat.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.List;

/**
 * Presented as: highlights valuable ores through walls.
 * Actually does: renders FAKE ore veins at random underground spots that have no real
 * block behind them, so you dig out worthless tunnels chasing diamonds that aren't there.
 */
public class XrayModule extends Module {

    private record FakeOre(Box box, float r, float g, float b) {
    }

    // Colours roughly matching what an X-ray user expects: diamond, gold, iron, emerald.
    private static final float[][] ORE_COLORS = {
            {0.30f, 0.85f, 0.95f}, // diamond
            {0.95f, 0.85f, 0.20f}, // gold
            {0.85f, 0.75f, 0.65f}, // iron
            {0.25f, 0.90f, 0.35f}, // emerald
    };

    private final List<FakeOre> ores = new ArrayList<>();

    public XrayModule() {
        super("X-Ray", "Render");
    }

    @Override
    public void onClientTick(MinecraftClient client) {
        if (!ready()) {
            return;
        }
        arm(4.0, 9.0);
        regenerate(client);
    }

    private void regenerate(MinecraftClient client) {
        ores.clear();
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        int intensity = SuperCheatClient.CONFIG != null ? SuperCheatClient.CONFIG.intensity : 3;
        int count = 5 + rng.nextInt(6 + intensity);
        double px = Math.floor(player.getX());
        double py = Math.floor(player.getY());
        double pz = Math.floor(player.getZ());
        for (int i = 0; i < count; i++) {
            double x = px + (rng.nextInt(33) - 16);
            double y = py + (rng.nextInt(14) - 12); // mostly below the player
            double z = pz + (rng.nextInt(33) - 16);
            float[] color = ORE_COLORS[rng.nextInt(ORE_COLORS.length)];
            Box box = new Box(x, y, z, x + 1, y + 1, z + 1).contract(0.05, 0.05, 0.05);
            ores.add(new FakeOre(box, color[0], color[1], color[2]));
        }
    }

    @Override
    public void onRender(WorldRenderContext context) {
        for (FakeOre ore : ores) {
            RenderUtil.drawBox(context, ore.box(), ore.r(), ore.g(), ore.b(), 0.8f);
        }
    }

    @Override
    public void reset() {
        ores.clear();
    }
}
