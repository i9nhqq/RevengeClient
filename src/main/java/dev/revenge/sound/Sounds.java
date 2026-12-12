package dev.revenge.sound;

import dev.revenge.features.ClientSettings;
import dev.revenge.gui.RevengeScreen;
import dev.revenge.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public final class Sounds {
    public static final SoundEvent CLICK = SoundEvent.of(Identifier.of("revenge", "click"));
    public static final SoundEvent AMBIENT = SoundEvent.of(Identifier.of("revenge", "ambient"));

    private static Ambient ambient;

    public static void click() {
        ClientSettings s = ModuleManager.CLIENT;
        if (s == null || !s.uiSounds.get()) return;
        MinecraftClient.getInstance().getSoundManager()
            .play(PositionedSoundInstance.ui(CLICK, 1.0f, s.clickVolume.f()));
    }

    public static void startAmbient() {
        ClientSettings s = ModuleManager.CLIENT;
        if (s == null || !s.music.get()) return;
        if (ambient != null && !ambient.isDone()) return;
        ambient = new Ambient();
        MinecraftClient.getInstance().getSoundManager().play(ambient);
    }

    /** Looping menu music that fades in/out and stops when no RevengeClient screen is open. */
    private static final class Ambient extends MovingSoundInstance {
        private float fade = 0f;

        Ambient() {
            super(AMBIENT, SoundCategory.MASTER, Random.create());
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = 0.0001f;
            this.relative = true;
            this.attenuationType = SoundInstance.AttenuationType.NONE;
        }

        @Override public void tick() {
            boolean open = MinecraftClient.getInstance().currentScreen instanceof RevengeScreen;
            ClientSettings s = ModuleManager.CLIENT;
            float target = (open && s != null && s.music.get()) ? s.musicVolume.f() : 0f;
            fade += (target - fade) * 0.08f;
            this.volume = Math.max(0.0001f, fade);
            if (target == 0f && fade < 0.01f) setDone();
        }
    }
}
