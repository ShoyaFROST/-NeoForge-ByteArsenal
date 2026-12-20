package net.shoya.byte_armories.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.entity.ChainHookEntity;
import net.shoya.byte_armories.items.PeridotsKeep;

/**
 * Draws the chain (a textured strip from the player's hand to the hook) and the hook head.
 *
 * TEXTURES - swap these two lines for your own art later:
 *   CHAIN_TEXTURE  uses vanilla's chain block texture for now (two 3px-wide strips: u 0-3 and 3-6 of 16).
 *   HEAD_TEXTURE   placeholder at assets/byte_armories/textures/entity/chain_hook_head.png (16x16,
 *                  tip of the hook at the TOP of the image).
 */
public class ChainHookRenderer extends EntityRenderer<ChainHookEntity> {

    private static final ResourceLocation CHAIN_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/mace/chain.png");
    private static final ResourceLocation HEAD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RhenTutorial.MODID, "textures/entity/chain_hook_head.png");

    private static final float CHAIN_WIDTH = 0.25F;   // blocks
    private static final float HEAD_LENGTH = 0.7F;
    private static final float HEAD_WIDTH = 0.5F;

    public ChainHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(ChainHookEntity entity) {
        return HEAD_TEXTURE;
    }

    @Override
    public void render(ChainHookEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light) {
        Player owner = entity.getPlayerOwner();
        if (owner == null) return;

        // Everything below is relative to the hook (the pose stack is already at its position).
        Vec3 toHand = handPosition(owner, partialTick).subtract(entity.getPosition(partialTick));
        double length = toHand.length();
        if (length < 0.01) return;
        Vec3 dir = toHand.scale(1.0 / length);   // hook -> hand

        poseStack.pushPose();
        PoseStack.Pose pose = poseStack.last();

        // Chain: tiled strip from the hook to the hand, two crossed planes like the chain block.
        VertexConsumer chain = buffer.getBuffer(RenderType.entityCutoutNoCull(CHAIN_TEXTURE));
        drawCross(chain, pose, Vec3.ZERO, toHand, CHAIN_WIDTH,
                0.0F, 3.0F / 16.0F, 3.0F / 16.0F, 6.0F / 16.0F, true, light);

        // Head: two crossed planes pointing away from the player, drawn over the chain's end.
        VertexConsumer head = buffer.getBuffer(RenderType.entityCutoutNoCull(HEAD_TEXTURE));
        Vec3 tip = dir.scale(-HEAD_LENGTH * 0.5);
        Vec3 base = dir.scale(HEAD_LENGTH * 0.5);
        drawCross(head, pose, tip, base, HEAD_WIDTH, 0.0F, 1.0F, 0.0F, 1.0F, false, light);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, light);
    }

    /** Where the chain leaves the player: roughly the hand holding the Keep. */
    private static Vec3 handPosition(Player owner, float partialTick) {
        int side = owner.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        if (!(owner.getMainHandItem().getItem() instanceof PeridotsKeep)) {
            side = -side;   // held in the off hand
        }
        Vec3 eye = owner.getEyePosition(partialTick);

        if (Minecraft.getInstance().options.getCameraType().isFirstPerson() && owner == Minecraft.getInstance().player) {
            Vec3 look = owner.getViewVector(partialTick);
            Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
            return eye.add(look.scale(0.55)).add(right.scale(0.3 * side)).add(0, -0.3, 0);
        }

        // Third person (same maths as vanilla's fishing line).
        float bodyYaw = Mth.lerp(partialTick, owner.yBodyRotO, owner.yBodyRot) * ((float) Math.PI / 180F);
        double sin = Mth.sin(bodyYaw);
        double cos = Mth.cos(bodyYaw);
        double sideways = side * 0.35;
        double forward = 0.8;
        float crouch = owner.isCrouching() ? -0.1875F : 0.0F;
        return eye.add(-cos * sideways - sin * forward, crouch - 0.45, -sin * sideways + cos * forward);
    }

    /**
     * Two perpendicular textured planes from 'from' to 'to' (a "+" cross-section).
     * Plane A uses u0A..u1A, plane B uses u0B..u1B. With tile=true the texture repeats every block.
     */
    private static void drawCross(VertexConsumer vc, PoseStack.Pose pose, Vec3 from, Vec3 to, float width,
                                  float u0A, float u1A, float u0B, float u1B, boolean tile, int light) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 1.0E-4) return;
        Vec3 n = d.scale(1.0 / len);
        Vec3 ref = Math.abs(n.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 sideA = n.cross(ref).normalize().scale(width / 2.0);
        Vec3 sideB = n.cross(sideA.normalize()).normalize().scale(width / 2.0);

        double seg = tile ? 1.0 : len;
        int count = (int) Math.ceil(len / seg);
        for (int i = 0; i < count; i++) {
            double s0 = i * seg;
            double s1 = Math.min((i + 1) * seg, len);
            float v1 = (float) ((s1 - s0) / seg);   // last piece is a partial texture
            Vec3 p0 = from.add(n.scale(s0));
            Vec3 p1 = from.add(n.scale(s1));
            quad(vc, pose, p0, p1, sideA, u0A, u1A, v1, light, n);
            quad(vc, pose, p0, p1, sideB, u0B, u1B, v1, light, n);
        }
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, Vec3 p0, Vec3 p1, Vec3 side,
                             float u0, float u1, float v1, int light, Vec3 along) {
        Vec3 normal = side.normalize().cross(along);
        vertex(vc, pose, p0.subtract(side), u0, 0.0F, light, normal);
        vertex(vc, pose, p0.add(side), u1, 0.0F, light, normal);
        vertex(vc, pose, p1.add(side), u1, v1, light, normal);
        vertex(vc, pose, p1.subtract(side), u0, v1, light, normal);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, Vec3 p, float u, float v, int light, Vec3 n) {
        vc.addVertex(pose, (float) p.x, (float) p.y, (float) p.z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, (float) n.x, (float) n.y, (float) n.z);
    }
}