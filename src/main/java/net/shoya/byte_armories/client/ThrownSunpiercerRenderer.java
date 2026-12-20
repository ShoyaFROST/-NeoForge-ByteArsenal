package net.shoya.byte_armories.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.entity.ThrownSunpiercer;
import net.shoya.byte_armories.items.weaponItems;

/**
 * Draws the thrown Sunpiercer as its item model, pointed along its flight path.
 * If it looks tilted wrong in flight, change SPRITE_ANGLE (try -45, 45, 135 or -135).
 */
public class ThrownSunpiercerRenderer extends EntityRenderer<ThrownSunpiercer> {

    private static final float SPRITE_ANGLE = 135.0F;
    private static final float SCALE = 1.6F;
    /** true = the model is mirrored (flipped) as it flies. If the flip looks wrong, change SPRITE_ANGLE by 90. */
    private static final boolean FLIP = true;

    /** The string the spear is pulled back with (loyalty). Swap this file for your own art. */
    private static final ResourceLocation STRING_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RhenTutorial.MODID, "textures/entity/sunpiercer_string.png");
    private static final float STRING_WIDTH = 0.14F;   // blocks

    private final ItemRenderer itemRenderer;

    public ThrownSunpiercerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownSunpiercer entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }

    @Override
    public void render(ThrownSunpiercer entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        if (FLIP) {
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));   // mirror around the flight axis
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees(SPRITE_ANGLE));
        poseStack.scale(SCALE, SCALE, SCALE);
        itemRenderer.renderStatic(new ItemStack(weaponItems.sunpiercer_thrown.get()), ItemDisplayContext.NONE, light,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();

        // Loyalty: while the spear is flying back (no-physics flag), draw the string to the owner's hand.
        if (entity.isNoPhysics() && entity.getOwner() instanceof Player owner) {
            Vec3 toHand = TetherRenderer.handPosition(owner, partialTick).subtract(entity.getPosition(partialTick));
            TetherRenderer.draw(poseStack, buffer, STRING_TEXTURE, toHand, STRING_WIDTH, light);
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffer, light);
    }
}