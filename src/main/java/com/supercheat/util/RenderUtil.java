package com.supercheat.util;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Small helpers for drawing world-space debug boxes inside a world render event. */
public final class RenderUtil {

    private RenderUtil() {
    }

    /**
     * Draw an outlined box at world coordinates. The world render context's matrix stack
     * carries the camera rotation, so we translate by the negative camera position to
     * move back into world space before drawing.
     */
    public static void drawBox(WorldRenderContext ctx, Box box,
                               float r, float g, float b, float a) {
        MatrixStack matrices = ctx.matrixStack();
        VertexConsumerProvider consumers = ctx.consumers();
        if (matrices == null || consumers == null || ctx.camera() == null) {
            return;
        }
        Vec3d cam = ctx.camera().getPos();
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLines());
        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        WorldRenderer.drawBox(matrices, buffer, box, r, g, b, a);
        matrices.pop();
    }
}
