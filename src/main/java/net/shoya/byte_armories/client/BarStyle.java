package net.shoya.byte_armories.client;

import net.minecraft.resources.ResourceLocation;
import net.shoya.byte_armories.RhenTutorial;

/**
 * How one item's cooldown bar looks. Build with BarStyle.color(...) or BarStyle.texture(...).
 *
 * Texture bars: "fill" is drawn clipped to the progress, "background" is drawn full size behind it.
 * Both PNGs must be exactly width x height pixels (default 13 x 2 is the vanilla bar size).
 * offsetX/offsetY is the bar's top-left corner inside the 16x16 item slot (vanilla: 2, 13).
 */
public record BarStyle(int color, int offhandColor,
                       ResourceLocation fill, ResourceLocation background,
                       int width, int height, int offsetX, int offsetY) {

    public static final int DEFAULT_COLOR = 0x55D7FF;
    public static final int DEFAULT_OFFHAND = 0xFFFFFF;

    public static BarStyle color(int rgb) {
        return new BarStyle(rgb, DEFAULT_OFFHAND, null, null, 13, 2, 2, 13);
    }

    /** Textures are looked up as byte_armories:textures/gui/<name>.png */
    public static BarStyle texture(String fillName, String backgroundName, int width, int height) {
        return new BarStyle(DEFAULT_COLOR, DEFAULT_OFFHAND, gui(fillName),
                backgroundName == null ? null : gui(backgroundName), width, height, 2, 13);
    }

    public BarStyle offhand(int rgb) {
        return new BarStyle(color, rgb, fill, background, width, height, offsetX, offsetY);
    }

    public BarStyle at(int x, int y) {
        return new BarStyle(color, offhandColor, fill, background, width, height, x, y);
    }

    private static ResourceLocation gui(String name) {
        return ResourceLocation.fromNamespaceAndPath(RhenTutorial.MODID, "textures/gui/" + name + ".png");
    }
}
