package net.shoya.byte_armories.client;

import net.minecraft.world.item.Item;
import net.shoya.byte_armories.items.weaponItems;

import java.util.HashMap;
import java.util.Map;

/**
 * Per-item cooldown bar look. Add a line in static {} for any weapon; anything not listed uses DEFAULT.
 *
 * Plain colour:   STYLES.put(weaponItems.sunpiercer.get(), BarStyle.color(0xFFC83C));
 * Textured bar:   STYLES.put(item, BarStyle.texture("sunpiercer_bar", "sunpiercer_bar_bg", 13, 2));
 *                 -> needs textures/gui/sunpiercer_bar.png and textures/gui/sunpiercer_bar_bg.png
 *                 (a taller bar is fine: BarStyle.texture("x", "x_bg", 13, 4).at(2, 11))
 */
public final class CooldownStyles {

    public static final BarStyle DEFAULT = BarStyle.color(BarStyle.DEFAULT_COLOR);

    private static final Map<Item, BarStyle> STYLES = new HashMap<>();

    static {
        STYLES.put(weaponItems.peridots_keep.get(), BarStyle.color(0x7FD94A));
        STYLES.put(weaponItems.sunpiercer.get(), BarStyle.color(0xFFC83C));
        STYLES.put(weaponItems.crimson_fang.get(), BarStyle.color(0xDC143C).offhand(0xFF6A8A));
    }

    public static BarStyle forItem(Item item) {
        return STYLES.getOrDefault(item, DEFAULT);
    }

    private CooldownStyles() {}
}
