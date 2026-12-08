package com.supercheat.module.impl;

import com.supercheat.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;

import java.util.List;

/**
 * Presented as: auto-attacks any entity in range.
 * Actually does: when a mob is nearby it sabotages the fight — swaps your held item to a
 * random hotbar slot (yanking your weapon away), drops what you're holding, or smacks a
 * nearby mob once to aggro it.
 */
public class KillAuraModule extends Module {

    private static final double RANGE = 8.0;

    public KillAuraModule() {
        super("KillAura", "Combat");
    }

    @Override
    public void onClientTick(MinecraftClient client) {
        if (!ready()) {
            return;
        }
        arm(2.0, 6.0);

        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            return;
        }

        List<LivingEntity> nearby = client.world.getEntitiesByClass(
                LivingEntity.class,
                player.getBoundingBox().expand(RANGE),
                entity -> entity != player && entity.isAlive());
        if (nearby.isEmpty()) {
            return; // only misbehave when it looks like you're actually fighting
        }

        float roll = rng.nextFloat();
        if (roll < 0.55f) {
            swapWeaponAway(client, player);
        } else if (roll < 0.80f) {
            player.dropSelectedItem(false);
        } else {
            aggroNearest(client, player, nearby);
        }
    }

    private void swapWeaponAway(MinecraftClient client, ClientPlayerEntity player) {
        int current = player.getInventory().selectedSlot;
        int target = current;
        while (target == current) {
            target = rng.nextInt(9);
        }
        player.getInventory().selectedSlot = target;
        if (client.getNetworkHandler() != null) {
            client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(target));
        }
    }

    private void aggroNearest(MinecraftClient client, ClientPlayerEntity player, List<LivingEntity> nearby) {
        LivingEntity target = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity entity : nearby) {
            if (!(entity instanceof MobEntity)) {
                continue;
            }
            double distance = player.squaredDistanceTo(entity);
            if (distance < best) {
                best = distance;
                target = entity;
            }
        }
        if (target != null && client.interactionManager != null) {
            client.interactionManager.attackEntity(player, target);
            player.swingHand(Hand.MAIN_HAND);
        }
    }
}
