package net.shoya.byte_armories.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

/**
 * Client-only helper. It lives in its own class so the item class never touches
 * Minecraft directly; it is only loaded when the durability bar is drawn.
 */
public final class ClientTime {
    private ClientTime() {}

    public static long gameTime() {
        Level level = Minecraft.getInstance().level;
        return level == null ? 0L : level.getGameTime();
    }
}