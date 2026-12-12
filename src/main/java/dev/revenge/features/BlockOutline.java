package dev.revenge.features;

import dev.revenge.gui.Ui;
import dev.revenge.mixin.CameraAccessor;
import dev.revenge.module.Category;
import dev.revenge.module.Module;
import dev.revenge.module.ModuleManager;
import dev.revenge.module.Setting;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.state.OutlineRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Replaces the vanilla block selection outline with a custom colored one. */
public class BlockOutline extends Module {
    public final Setting.Color color = add(new Setting.Color("Color", 0xFF55FFFF));
    public final Setting.Num thickness = add(new Setting.Num("Thickness", 3, 1, 8));
    public final Setting.Bool rainbow = add(new Setting.Bool("Rainbow", false));

    public BlockOutline() { super("Block Outline", Category.VISUAL, false); }

    /** Fabric hook: return false to cancel vanilla outline. */
    public static boolean onOutline(WorldRenderContext ctx, OutlineRenderState state) {
        BlockOutline m = ModuleManager.BLOCK_OUTLINE;
        if (m == null || !m.enabled) return true;
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            Vec3d cam = ((CameraAccessor) mc.gameRenderer.getCamera()).revGetPos();
            BlockPos p = state.pos();
            int col = m.rainbow.get()
                ? Ui.hsv((System.currentTimeMillis() % 4000L) / 4000f, 0.8f, 1f)
                : m.color.get();
            VertexConsumer vc = ctx.consumers().getBuffer(RenderLayers.lines());
            VertexRendering.drawOutline(ctx.matrices(), vc, state.shape(),
                p.getX() - cam.x, p.getY() - cam.y, p.getZ() - cam.z, col, m.thickness.f());
            return false;
        } catch (Throwable t) {
            return true; // fall back to vanilla outline if anything goes wrong
        }
    }
}
