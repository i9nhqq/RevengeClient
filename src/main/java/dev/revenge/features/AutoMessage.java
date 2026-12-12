package dev.revenge.features;

import dev.revenge.module.Category;
import dev.revenge.module.Module;
import dev.revenge.module.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.Random;

/** Sends a chat message (or /command) every N seconds. */
public class AutoMessage extends Module {
    public final Setting.Text message = add(new Setting.Text("Message", "gg"));
    public final Setting.Num interval = add(new Setting.Num("Interval (s)", 60, 5, 600));
    public final Setting.Bool randomSuffix = add(new Setting.Bool("Random suffix", true));

    private int ticks;
    private final Random rnd = new Random();

    public AutoMessage() { super("Auto Message", Category.UTILITY, false); }

    @Override public void onEnable() { ticks = 0; }

    @Override public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.getNetworkHandler() == null) { ticks = 0; return; }
        if (++ticks < interval.i() * 20) return;
        ticks = 0;

        String msg = message.get().trim();
        if (msg.isEmpty()) return;
        if (randomSuffix.get() && !msg.startsWith("/")) {
            String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
            StringBuilder sb = new StringBuilder(msg).append(" [");
            for (int i = 0; i < 4; i++) sb.append(chars.charAt(rnd.nextInt(chars.length())));
            msg = sb.append(']').toString();
        }
        if (msg.length() > 256) msg = msg.substring(0, 256);
        if (msg.startsWith("/")) mc.getNetworkHandler().sendChatCommand(msg.substring(1));
        else mc.getNetworkHandler().sendChatMessage(msg);
    }
}
