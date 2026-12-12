package dev.revenge.features;

import dev.revenge.mixin.OverlayTextureAccessor;
import dev.revenge.module.Category;
import dev.revenge.module.Module;
import dev.revenge.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

/** Changes the red tint entities get when they are hit (ARGB, alpha = strength). */
public class HitColor extends Module {
    private static final int VANILLA = 0xB2FF0000;

    public final Setting.Color color = add(new Setting.Color("Hit color", 0xB2FF3CC8));

    private int lastApplied = VANILLA;
    private int timer;

    public HitColor() { super("Hit Color", Category.VISUAL, false); }

    private void apply(int argb) {
        try {
            var overlay = MinecraftClient.getInstance().gameRenderer.getOverlayTexture();
            NativeImageBackedTexture tex = ((OverlayTextureAccessor) overlay).revGetTexture();
            NativeImage img = tex.getImage();
            if (img == null) return;
            for (int y = 0; y < 8; y++) for (int x = 0; x < 16; x++) img.setColorArgb(x, y, argb);
            tex.upload();
            lastApplied = argb;
        } catch (Throwable t) { t.printStackTrace(); }
    }

    @Override public void onTick() {
        // re-apply when changed, and now and then in case resources were reloaded
        if (color.get() != lastApplied || ++timer % 100 == 0) apply(color.get());
    }

    @Override public void onDisable() { apply(VANILLA); }
}
