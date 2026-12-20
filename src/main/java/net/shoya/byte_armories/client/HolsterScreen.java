package net.shoya.byte_armories.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.shoya.byte_armories.holster.HolsterMenu;

/** Small panel with the back + hip slots. Drawn with plain fills, so it needs no texture file. */
public class HolsterScreen extends AbstractContainerScreen<HolsterMenu> {

    public HolsterScreen(HolsterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = HolsterMenu.INVENTORY_Y + 82;
        this.inventoryLabelY = HolsterMenu.INVENTORY_Y - 11;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int l = this.leftPos;
        int t = this.topPos;
        graphics.fill(l, t, l + this.imageWidth, t + this.imageHeight, 0xFF000000);
        graphics.fill(l + 1, t + 1, l + this.imageWidth - 1, t + this.imageHeight - 1, 0xFFC6C6C6);
        for (Slot slot : this.menu.slots) {
            int sx = l + slot.x;
            int sy = t + slot.y;
            graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
            graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(this.font, Component.translatable("gui.byte_armories.holster.back"), 53, 11, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.byte_armories.holster.hip"), 107, 11, 0x404040, false);
    }
}
