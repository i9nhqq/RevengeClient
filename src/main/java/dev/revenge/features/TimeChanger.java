package dev.revenge.features;

import dev.revenge.module.Category;
import dev.revenge.module.Module;
import dev.revenge.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

/** Client-side time of day (0 = sunrise, 6000 = noon, 12000 = sunset, 18000 = midnight). */
public class TimeChanger extends Module {
    public final Setting.Num time = add(new Setting.Num("Time", 6000, 0, 24000));

    public TimeChanger() { super("Time Changer", Category.VISUAL, false); }

    @Override public void onTick() {
        ClientWorld w = MinecraftClient.getInstance().world;
        if (w != null) w.setTime(w.getTime(), (long) time.i(), false);
    }
}
