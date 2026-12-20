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
 * Draws an ability cooldown in the durability-bar slot, using this item's BarStyle (see CooldownStyles).
 *
 *  - ability bar:  the stack's AbilityCooldown (Peridots Keep hook, Sunpiercer beam, ...)
 *  - off-hand bar: the OFF-HAND attack charge, for an offhand_attack item in the off-hand slot
 *
 * It only draws while something is recharging.
 */
public class CooldownBarDecorator implements IItemDecorator {

    private final BarStyle style;

    public CooldownBarDecorator(BarStyle style) {
        this.style = style;
    }

    @Override
    public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return false;

        float charge = AbilityCooldown.charge(stack, ClientTime.gameTime());
        int color = style.color();

        if (charge >= 1.0F && stack.has(ByteComponent.OFFHAND_ATTACK.get()) && stack == player.getOffhandItem()) {
            charge = OffhandCooldown.scale(player, 0.0F);
            color = style.offhandColor();
        }
        if (charge >= 1.0F) return false;

        int left = x + style.offsetX();
        int top = y + style.offsetY();
        int w = style.width();
        int h = style.height();
        int progress = Math.round(w * charge);

        if (style.fill() != null) {
            // Textured bar. Lifted in z so it draws over the item model.
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 200.0F);
            if (style.background() != null) {
                graphics.blit(style.background(), left, top, 0, 0, w, h, w, h);
            }
            if (progress > 0) {
                graphics.blit(style.fill(), left, top, 0, 0, progress, h, w, h);
            }
            graphics.pose().popPose();
        } else {
            graphics.fill(RenderType.guiOverlay(), left, top, left + w, top + h, 0xFF000000);                 // background
            graphics.fill(RenderType.guiOverlay(), left, top, left + progress, top + Math.max(1, h - 1), 0xFF000000 | color);
        }
        return false;
    }
}