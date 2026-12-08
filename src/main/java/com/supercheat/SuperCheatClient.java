package com.supercheat;

import com.supercheat.config.SuperCheatConfig;
import com.supercheat.gui.ClickGuiScreen;
import com.supercheat.gui.HudOverlay;
import com.supercheat.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

/**
 * Client entrypoint for SuperCheat.
 *
 * <p>Loads config, builds the module manager, registers the menu/panic keybinds, the
 * always-on HUD and the world-render hook used by the fake X-Ray / ESP overlays.</p>
 */
public class SuperCheatClient implements ClientModInitializer {

    public static SuperCheatConfig CONFIG;
    public static ModuleManager MANAGER;

    private static final String CATEGORY = "key.categories.supercheat";

    private KeyBinding menuKey;
    private KeyBinding panicKey;

    @Override
    public void onInitializeClient() {
        CONFIG = SuperCheatConfig.load();
        MANAGER = new ModuleManager(CONFIG);

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.supercheat.menu", InputUtil.Type.KEYSYM, CONFIG.menuKey, CATEGORY));
        panicKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.supercheat.panic", InputUtil.Type.KEYSYM, CONFIG.panicKey, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
            while (panicKey.wasPressed()) {
                MANAGER.togglePanic();
            }
            MANAGER.tick(client);
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> HudOverlay.render(context));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> MANAGER.render(context));
    }
}
