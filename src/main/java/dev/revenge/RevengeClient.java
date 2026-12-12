package dev.revenge;

import dev.revenge.config.Config;
import dev.revenge.features.BlockOutline;
import dev.revenge.features.ReachTracker;
import dev.revenge.gui.ClickGuiScreen;
import dev.revenge.gui.HudEditorScreen;
import dev.revenge.hud.HudWidget;
import dev.revenge.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class RevengeClient implements ClientModInitializer {
    public static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        Config.load();

        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("revenge", "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.revenge.open", GLFW.GLFW_KEY_RIGHT_SHIFT, cat));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ModuleManager.tick();
            while (openMenu.wasPressed()) {
                Screen cur = mc.currentScreen;
                if (cur == null) mc.setScreen(new ClickGuiScreen());
                else if (cur instanceof ClickGuiScreen || cur instanceof HudEditorScreen) cur.close();
            }
        });

        // our HUD widgets (drawn last so they sit on top)
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.SUBTITLES,
            Identifier.of("revenge", "widgets"),
            (ctx, tick) -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.options.hudHidden || mc.currentScreen instanceof HudEditorScreen) return;
                for (HudWidget w : ModuleManager.hudWidgets()) if (w.enabled) w.render(ctx);
            });

        // hide the vanilla scoreboard / boss bar when ours are on
        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, original -> (ctx, tick) -> {
            if (!ModuleManager.SCOREBOARD.enabled) original.render(ctx, tick);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.BOSS_BAR, original -> (ctx, tick) -> {
            if (!ModuleManager.BOSSBAR.enabled) original.render(ctx, tick);
        });

        // reach display
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) ReachTracker.onAttack(player, entity);
            return ActionResult.PASS;
        });

        // custom block outline
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(BlockOutline::onOutline);
    }
}
