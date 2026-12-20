package net.shoya.byte_armories.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class TetherRenderer {
    private TetherRenderer() {}

    /**
     * @param toHand vector from the entity being rendered (where the pose stack is) to the hand
     * @param width  thickness in blocks
     */
    public static void draw(PoseStack poseStack, MultiBufferSource buffer, ResourceLocation texture,
                            Vec3 toHand, float width, int light) {
        double length = toHand.length();
        if (length < 1.0E-3) return;
        Vec3 along = toHand.scale(1.0 / length);
        Vec3 ref = Math.abs(along.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 sideA = along.cross(ref).normalize().scale(width / 2.0);
        Vec3 sideB = along.cross(sideA.normalize()).normalize().scale(width / 2.0);

        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        int pieces = (int) Math.ceil(length);
        for (int i = 0; i < pieces; i++) {
            double s0 = i;
            double s1 = Math.min(i + 1.0, length);
            float v1 = (float) (s1 - s0);   // the last piece is a partial texture
            Vec3 p0 = along.scale(s0);
            Vec3 p1 = along.scale(s1);
            quad(vc, pose, p0, p1, sideA, v1, light, along);
            quad(vc, pose, p0, p1, sideB, v1, light, along);
        }
    }

    public static Vec3 handPosition(Player owner, float partialTick) {
        int side = owner.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        Vec3 eye = owner.getEyePosition(partialTick);
        Minecraft mc = Minecraft.getInstance();

        if (mc.options.getCameraType().isFirstPerson() && owner == mc.player) {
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

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, Vec3 p0, Vec3 p1, Vec3 side,
                             float v1, int light, Vec3 along) {
        Vec3 normal = side.normalize().cross(along);
        vertex(vc, pose, p0.subtract(side), 0.0F, 0.0F, light, normal);
        vertex(vc, pose, p0.add(side), 1.0F, 0.0F, light, normal);
        vertex(vc, pose, p1.add(side), 1.0F, v1, light, normal);
        vertex(vc, pose, p1.subtract(side), 0.0F, v1, light, normal);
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