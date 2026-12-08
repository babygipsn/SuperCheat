package com.supercheat.module.impl;

import com.supercheat.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Presented as: keeps a totem of undying in your offhand at all times.
 * Actually does: the opposite — at random moments it swaps whatever is in your offhand
 * (your totem) back into your main hand, leaving you unprotected right when you'd need it.
 * Uses the same swap-hands action the vanilla F key sends, so the server honours it.
 */
public class AutoTotemModule extends Module {

    public AutoTotemModule() {
        super("AutoTotem", "Combat");
    }

    @Override
    public void onClientTick(MinecraftClient client) {
        if (!ready()) {
            return;
        }
        arm(5.0, 12.0);

        ClientPlayerEntity player = client.player;
        if (player == null || client.getNetworkHandler() == null) {
            return;
        }
        if (player.getOffHandStack().isEmpty()) {
            return; // nothing to yank out
        }
        client.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND,
                BlockPos.ORIGIN,
                Direction.DOWN));
    }
}
