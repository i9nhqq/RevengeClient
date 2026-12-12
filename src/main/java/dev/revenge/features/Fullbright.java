package dev.revenge.features;

import dev.revenge.module.Category;
import dev.revenge.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Client-side night vision (hidden effect) = full brightness everywhere. */
public class Fullbright extends Module {
    private static final int LONG = 1_000_000_000;

    public Fullbright() { super("Fullbright", Category.VISUAL, false); }

    private static StatusEffectInstance ours(ClientPlayerEntity p) {
        for (StatusEffectInstance e : p.getStatusEffects())
            if (e.getEffectType().equals(StatusEffects.NIGHT_VISION) && e.getDuration() > 100_000) return e;
        return null;
    }

    @Override public void onTick() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return;
        if (!p.hasStatusEffect(StatusEffects.NIGHT_VISION))
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, LONG, 0, true, false, false));
    }

    @Override public void onDisable() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p != null && ours(p) != null) p.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }
}
