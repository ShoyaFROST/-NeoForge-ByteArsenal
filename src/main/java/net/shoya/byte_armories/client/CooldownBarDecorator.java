package net.shoya.byte_armories.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.shoya.byte_armories.combat.OffhandCooldown;
import net.shoya.byte_armories.component.AbilityCooldown;
import net.shoya.byte_armories.component.ByteComponent;

/**
 * Draws an ability cooldown in the durability-bar slot (same place and size as vanilla's bar).
 *
 *  - blue bar:   the stack's AbilityCooldown (Peridots Keep hook, Sunpiercer beam, ...)
 *  - white bar:  the OFF-HAND attack charge, for an item with the offhand_attack component that
 *                is currently in the off-hand slot (Crimson Fang)
 *
 * It only draws while something is recharging, and it is registered for every item in weaponItems
 * (see RhenTutorial), so a new weapon gets the bar for free.
 */
public class CooldownBarDecorator implements IItemDecorator {

    private static final int ABILITY_COLOR = 0x55D7FF;
    private static final int OFFHAND_COLOR = 0xFFFFFF;

    @Override
    public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return false;

        float charge = AbilityCooldown.charge(stack, ClientTime.gameTime());
        int color = ABILITY_COLOR;

        // Off-hand attack charge: shown on the off-hand slot item only (the charge is per player).
        if (charge >= 1.0F && stack.has(ByteComponent.OFFHAND_ATTACK.get()) && stack == player.getOffhandItem()) {
            charge = OffhandCooldown.scale(player, 0.0F);
            color = OFFHAND_COLOR;
        }
        if (charge >= 1.0F) return false;

        int width = Math.round(13.0F * charge);
        graphics.fill(RenderType.guiOverlay(), x + 2, y + 13, x + 15, y + 15, 0xFF000000);              // background
        graphics.fill(RenderType.guiOverlay(), x + 2, y + 13, x + 2 + width, y + 14, 0xFF000000 | color); // progress
        return false;
    }
}