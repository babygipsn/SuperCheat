package com.supercheat.module.impl;

import com.supercheat.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyboardInput;

/**
 * Presented as: sprint-speed movement boost.
 * Actually does: injects short random forward bursts that force you to walk forward even
 * when you're trying to stop or back up — straight into walls or off ledges — then a
 * brief "sluggish" window where your movement input is dampened. Input is overridden in
 * {@link com.supercheat.mixin.client.KeyboardInputMixin}.
 */
public class SpeedModule extends Module {

    public static SpeedModule INSTANCE;

    private enum Phase {IDLE, BURST, SLUGGISH}

    private Phase phase = Phase.IDLE;
    private int phaseTicks;

    public SpeedModule() {
        super("Speed", "Movement");
        INSTANCE = this;
    }

    @Override
    public void onClientTick(MinecraftClient client) {
        switch (phase) {
            case IDLE -> {
                if (ready()) {
                    arm(3.0, 8.0);
                    phase = Phase.BURST;
                    phaseTicks = 6 + rng.nextInt(10); // ~0.3-0.8s of forced forward
                }
            }
            case BURST -> {
                if (--phaseTicks <= 0) {
                    phase = Phase.SLUGGISH;
                    phaseTicks = 6 + rng.nextInt(8);
                }
            }
            case SLUGGISH -> {
                if (--phaseTicks <= 0) {
                    phase = Phase.IDLE;
                }
            }
        }
    }

    /** Called from the keyboard-input mixin after vanilla input is computed. */
    public static void applyInputOverride(KeyboardInput input) {
        SpeedModule self = INSTANCE;
        if (self == null || !self.isActive()) {
            return;
        }
        switch (self.phase) {
            case BURST -> {
                // Force the player forward regardless of what keys they're actually pressing.
                input.movementForward = 1.0f;
                input.pressingForward = true;
                input.pressingBack = false;
            }
            case SLUGGISH -> {
                // Everything feels stuck for a moment right after the burst.
                input.movementForward = 0.0f;
                input.pressingForward = false;
            }
            default -> {
            }
        }
    }

    @Override
    public void reset() {
        phase = Phase.IDLE;
        phaseTicks = 0;
    }
}
