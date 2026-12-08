package com.supercheat.module;

import com.supercheat.config.SuperCheatConfig;
import com.supercheat.module.impl.AimbotModule;
import com.supercheat.module.impl.AutoClickerModule;
import com.supercheat.module.impl.AutoTotemModule;
import com.supercheat.module.impl.EspModule;
import com.supercheat.module.impl.FlightModule;
import com.supercheat.module.impl.KillAuraModule;
import com.supercheat.module.impl.SpeedModule;
import com.supercheat.module.impl.XrayModule;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Owns every module, drives their per-tick / per-frame hooks, and holds the global
 * panic state. Registration order here is also the display order in the GUI and HUD.
 */
public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();
    private final SuperCheatConfig config;
    private boolean panic;

    public ModuleManager(SuperCheatConfig config) {
        this.config = config;
        modules.add(new AimbotModule());
        modules.add(new KillAuraModule());
        modules.add(new SpeedModule());
        modules.add(new FlightModule());
        modules.add(new XrayModule());
        modules.add(new AutoClickerModule());
        modules.add(new AutoTotemModule());
        modules.add(new EspModule());
    }

    public List<Module> getModules() {
        return modules;
    }

    public boolean isPanic() {
        return panic;
    }

    /** Flip panic mode. Engaging it silences and resets every module and hides the HUD. */
    public void togglePanic() {
        panic = !panic;
        if (panic) {
            for (Module module : modules) {
                module.reset();
            }
        }
    }

    public void tick(MinecraftClient client) {
        if (panic || client.player == null || client.world == null) {
            return;
        }
        for (Module module : modules) {
            if (config.isEnabled(module.getName())) {
                module.onClientTick(client);
            }
        }
    }

    public void render(WorldRenderContext context) {
        if (panic) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        for (Module module : modules) {
            if (config.isEnabled(module.getName())) {
                module.onRender(context);
            }
        }
    }
}
