package net.shoya.byte_armories.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.shoya.byte_armories.holster.Holster;
import net.shoya.byte_armories.holster.HolsterData;

/** Draws the holster items on the player's body. Position / rotation / size: see HolsterConfig. */
public class HolsterLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public HolsterLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;
        HolsterData data = player.getData(Holster.DATA);
        ModelPart body = this.getParentModel().body;
        draw(poseStack, buffer, light, player, data.back(), body, HolsterConfig.BACK);
        draw(poseStack, buffer, light, player, data.hip(), body, HolsterConfig.HIP);
    }

    /** Shared with the Curios renderer. */
    public static void draw(PoseStack poseStack, MultiBufferSource buffer, int light, LivingEntity entity,
                            ItemStack stack, ModelPart body, HolsterConfig.Slot slot) {
        if (stack.isEmpty()) return;
        poseStack.pushPose();
        body.translateAndRotate(poseStack);   // follows sneaking / body turn
        slot.apply(poseStack);
        Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemDisplayContext.FIXED, false,
                poseStack, buffer, entity.level(), light, OverlayTexture.NO_OVERLAY, entity.getId());
        poseStack.popPose();
    }
}