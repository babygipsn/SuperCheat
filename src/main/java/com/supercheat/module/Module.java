package com.supercheat.module;

import com.supercheat.SuperCheatClient;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;

import java.util.Random;

/**
 * Base class for every "cheat" module.
 *
 * <p>Each module presents as a legit hack (Aimbot, Flight, ...) but its
 * {@link #onClientTick(MinecraftClient)} / {@link #onRender(WorldRenderContext)}
 * implementation quietly works against the local player. Firing is gated behind a
 * randomized cooldown scaled by the global intensity so nothing triggers in the first
 * few seconds — it reads as the cheat "glitching," not obviously trolling.</p>
 */
public abstract class Module {

    protected final String name;
    protected final String category;
    protected final Random rng = new Random();

    /** Remaining ticks before this module is allowed to act again. */
    private int cooldown;

    protected Module(String name, String category) {
        this.name = name;
        this.category = category;
        // Arm with an initial delay so nothing misbehaves the instant the game loads.
        arm(4.0, 9.0);
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    /** True when the module is enabled in config and panic mode is not engaged. */
    public boolean isActive() {
        return SuperCheatClient.MANAGER != null
                && !SuperCheatClient.MANAGER.isPanic()
                && SuperCheatClient.CONFIG != null
                && SuperCheatClient.CONFIG.isEnabled(name);
    }

    /**
     * @return {@code true} at most once per armed interval, when the cooldown elapses.
     *         Callers should immediately {@link #arm(double, double)} the next interval.
     */
    protected boolean ready() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        return true;
    }

    /**
     * Re-arm the cooldown to a random duration in {@code [minSeconds, maxSeconds]},
     * scaled by the configured intensity. Low intensity stretches the delays out
     * (rare, subtle); high intensity compresses them (frequent chaos).
     */
    protected void arm(double minSeconds, double maxSeconds) {
        int intensity = SuperCheatClient.CONFIG != null ? SuperCheatClient.CONFIG.intensity : 3;
        // intensity 1 -> x2.0 (rare), 5 -> x1.2, 10 -> x0.2 (constant)
        double scale = (11 - intensity) / 5.0;
        double seconds = (minSeconds + rng.nextDouble() * (maxSeconds - minSeconds)) * scale;
        cooldown = Math.max(1, (int) Math.round(seconds * 20.0));
    }

    /** Probability, scaled by intensity, used to make firing feel non-deterministic. */
    protected float intensityChance(float base, float perLevel) {
        int intensity = SuperCheatClient.CONFIG != null ? SuperCheatClient.CONFIG.intensity : 3;
        return Math.min(0.95f, base + perLevel * intensity);
    }

    /** Called every client tick while the module is active. */
    public void onClientTick(MinecraftClient client) {
    }

    /** Called every frame in the world render phase while the module is active. */
    public void onRender(WorldRenderContext context) {
    }

    /** Reset any transient state (called on panic / disable). */
    public void reset() {
    }
}
