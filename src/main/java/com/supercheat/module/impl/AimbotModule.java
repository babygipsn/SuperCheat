package com.supercheat.module.impl;

import com.supercheat.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;

/**
 * Presented as: locks your crosshair onto the nearest enemy.
 * Actually does: the instant you attack, yanks the camera to a random wrong direction
 * so the swing whiffs. Timing comes from {@link com.supercheat.mixin.client.MinecraftClientMixin}.
 */
public class AimbotModule extends Module {

    public static AimbotModule INSTANCE;

    public AimbotModule() {
        super("Aimbot", "Combat");
        INSTANCE = this;
    }

    /** Invoked from the attack mixin the moment the player left-clicks to attack. */
    public static void notifyAttack() {
        AimbotModule self = INSTANCE;
        if (self == null || !self.isActive()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        // Let a fraction of swings land so it looks like inconsistent "aim", not a troll.
        if (self.rng.nextFloat() > self.intensityChance(0.15f, 0.05f)) {
            return;
        }
        float yawKick = (self.rng.nextBoolean() ? 1f : -1f) * (55f + self.rng.nextFloat() * 105f);
        float pitchKick = (self.rng.nextFloat() - 0.5f) * 2f * 45f;
        player.setYaw(player.getYaw() + yawKick);
        player.setPitch(MathHelper.clamp(player.getPitch() + pitchKick, -90f, 90f));
    }

    @Override
    public void reset() {
        // No persistent state; the kick is instantaneous.
    }
}
