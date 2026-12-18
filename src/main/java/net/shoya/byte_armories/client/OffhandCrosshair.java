package net.shoya.byte_armories.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.combat.OffhandCooldown;

@EventBusSubscriber(modid = RhenTutorial.MODID, value = Dist.CLIENT)
public class OffhandCrosshair {
    private static final ResourceLocation BG = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_background");
    private static final ResourceLocation PROGRESS = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_progress");

    @SubscribeEvent
    public static void onCrosshair(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) return;
        if (mc.options.attackIndicator().get() != AttackIndicatorStatus.CROSSHAIR) return;
        if (mc.player.getOffhandItem().isEmpty()) return; // only show when something is in the off hand

        float scale = OffhandCooldown.scale(mc.player, event.getPartialTick().getGameTimeDeltaPartialTick(true));
        if (scale >= 1.0F) return; // vanilla also hides its bar when charged

        GuiGraphics g = event.getGuiGraphics();
        int x = g.guiWidth() / 2 - 8;
        int y = g.guiHeight() / 2 - 7 + 16 + 5; // 5px below vanilla's bar

        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        g.blitSprite(BG, x, y, 16, 4);
        int w = (int) (scale * 17.0F);
        g.blitSprite(PROGRESS, 16, 4, 0, 0, x, y, w, 4);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }
}
