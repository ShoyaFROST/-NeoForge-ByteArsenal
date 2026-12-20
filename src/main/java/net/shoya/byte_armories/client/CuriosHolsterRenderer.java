package net.shoya.byte_armories.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.shoya.byte_armories.items.weaponItems;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Draws a weapon worn in a Curios "back" or "belt" slot, using the SAME display settings as the holster
 * (back slot -> HolsterConfig.BACK, belt slot -> HolsterConfig.HIP).
 * Only ever loaded when Curios is installed (see HolsterClient).
 */
public class CuriosHolsterRenderer implements ICurioRenderer {

    public static void registerAll() {
        weaponItems.ITEMS.getEntries().forEach(holder ->
                CuriosRendererRegistry.register(holder.get(), CuriosHolsterRenderer::new));
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
            ItemStack stack, SlotContext slotContext, PoseStack poseStack,
            RenderLayerParent<T, M> parent, MultiBufferSource buffer, int light,
            float limbSwing, float limbSwingAmount, float partialTicks,
            float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(parent.getModel() instanceof HumanoidModel<?> model)) return;
        HolsterConfig.Slot slot = "belt".equals(slotContext.identifier()) ? HolsterConfig.HIP : HolsterConfig.BACK;
        LivingEntity entity = slotContext.entity();
        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);   // follows sneaking / body turn
        slot.apply(poseStack);
        Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemDisplayContext.FIXED, false,
                poseStack, buffer, entity.level(), light, OverlayTexture.NO_OVERLAY, entity.getId());
        poseStack.popPose();
    }
}