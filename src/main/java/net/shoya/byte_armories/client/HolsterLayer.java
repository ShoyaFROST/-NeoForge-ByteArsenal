package net.shoya.byte_armories.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.shoya.byte_armories.holster.Holster;
import net.shoya.byte_armories.holster.HolsterData;

/**
 * Draws the holster items on the player's body. All the numbers below are in the body's own space
 * (x = sideways, y = DOWN from the shoulders, z = towards the player's back, units = blocks).
 * Nudge them until it sits right on your models.
 */
public class HolsterLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    // BACK: diagonal across the back
    private static final float BACK_X = 0.0F, BACK_Y = 0.30F, BACK_Z = 0.19F;
    private static final float BACK_ROLL = 45.0F;     // tilt around the front-back axis
    private static final float BACK_SCALE = 0.85F;

    // HIP: on the player's side at hip height
    private static final float HIP_X = 0.33F, HIP_Y = 0.62F, HIP_Z = 0.0F;
    private static final float HIP_ROLL = 15.0F;
    private static final float HIP_SCALE = 0.6F;

    public HolsterLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;
        HolsterData data = player.getData(Holster.DATA);
        drawItem(poseStack, buffer, light, player, data.back(), BACK_X, BACK_Y, BACK_Z, BACK_ROLL, BACK_SCALE);
        drawItem(poseStack, buffer, light, player, data.hip(), HIP_X, HIP_Y, HIP_Z, HIP_ROLL, HIP_SCALE);
    }

    private void drawItem(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                          ItemStack stack, float x, float y, float z, float roll, float scale) {
        if (stack.isEmpty()) return;
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);   // follows sneaking / body turn
        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
        poseStack.scale(scale, -scale, -scale);                     // flip upright, same as vanilla head items
        Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, ItemDisplayContext.FIXED, false,
                poseStack, buffer, player.level(), light, OverlayTexture.NO_OVERLAY, player.getId());
        poseStack.popPose();
    }
}
