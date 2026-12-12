package dev.revenge.features;

import dev.revenge.module.Category;
import dev.revenge.module.Module;
import dev.revenge.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

import java.util.List;

/** Client-side weather (our PolyWeather-style feature). */
public class WeatherChanger extends Module {
    public final Setting.Choice mode = add(new Setting.Choice("Weather", "Clear", List.of("Clear", "Rain", "Thunder")));

    public WeatherChanger() { super("Weather Changer", Category.VISUAL, false); }

    @Override public void onTick() {
        ClientWorld w = MinecraftClient.getInstance().world;
        if (w == null) return;
        switch (mode.get()) {
            case "Rain" -> { w.setRainGradient(1f); w.setThunderGradient(0f); }
            case "Thunder" -> { w.setRainGradient(1f); w.setThunderGradient(1f); }
            default -> { w.setRainGradient(0f); w.setThunderGradient(0f); }
        }
    }
}
