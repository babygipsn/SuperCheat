package com.supercheat.module.impl;

import com.supercheat.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Presented as: creative-style flight.
 * Actually does: gives a tiny upward nudge and then nothing, so it looks like flight
 * "failed to engage". Only fires while grounded, occasionally right as you approach an
 * edge — a hop to nowhere instead of the takeoff you expected.
 */
public class FlightModule extends Module {

    public FlightModule() {
        super("Flight", "Movement");
    }

    @Override
    public void onClientTick(MinecraftClient client) {
        if (!ready()) {
            return;
        }
        arm(4.0, 10.0);

        ClientPlayerEntity player = client.player;
        if (player == null || !player.isOnGround()) {
            return;
        }
        if (rng.nextFloat() > intensityChance(0.2f, 0.06f)) {
            return;
        }
        // A limp little hop — enough to feel like the module briefly kicked in and died.
        double lift = 0.32 + rng.nextDouble() * 0.14;
        player.addVelocity(0.0, lift, 0.0);
        player.velocityDirty = true;
    }
}
