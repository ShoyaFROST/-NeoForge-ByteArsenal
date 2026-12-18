package net.shoya.byte_armories.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

public final class ClientTime {
    private ClientTime() {}

    public static long gameTime() {
        Level level = Minecraft.getInstance().level;
        return level == null ? 0L : level.getGameTime();
    }
}