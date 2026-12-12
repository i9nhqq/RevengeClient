package dev.revenge.mixin;

import dev.revenge.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true, require = 0)
    private void revenge$ownNametag(Entity entity, double distance, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (entity == mc.player && ModuleManager.OWN_NAMETAG != null && ModuleManager.OWN_NAMETAG.enabled
            && !mc.options.getPerspective().isFirstPerson()) {
            cir.setReturnValue(true);
        }
    }
}
