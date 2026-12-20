package net.shoya.byte_armories.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Display settings for the holster items, SEPARATE for the back and the hip, and with position,
 * rotation and size each their own values. They live in config/byte_armories-holster.toml, so you can
 * tweak them without rebuilding (the file reloads while the game runs).
 *
 * Space: x = sideways, y = DOWN from the shoulders, z = towards the player's back, units = blocks.
 * Rotation is in degrees. Size 1.0 = a full 16px item at 0.625 blocks.
 */
public class HolsterConfig {

    public static final ModConfigSpec SPEC;
    public static final Slot BACK;
    public static final Slot HIP;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        //                      name    x     y     z     rotX  rotY  rotZ  size
        BACK = new Slot(builder, "back", 0.00, 0.30, 0.19, 0.0, 0.0, 45.0, 0.85);
        HIP  = new Slot(builder, "hip",  0.33, 0.62, 0.00, 0.0, 0.0, 15.0, 0.60);
        SPEC = builder.build();
    }

    public static class Slot {
        private final ModConfigSpec.DoubleValue x, y, z, rotX, rotY, rotZ, size;

        Slot(ModConfigSpec.Builder b, String name, double x, double y, double z,
             double rotX, double rotY, double rotZ, double size) {
            b.push(name);
            this.x = b.comment("Sideways offset (blocks)").defineInRange("x", x, -2.0, 2.0);
            this.y = b.comment("Offset down from the shoulders (blocks)").defineInRange("y", y, -2.0, 2.0);
            this.z = b.comment("Offset towards the back (blocks)").defineInRange("z", z, -2.0, 2.0);
            this.rotX = b.comment("Rotation around X (degrees)").defineInRange("rotationX", rotX, -360.0, 360.0);
            this.rotY = b.comment("Rotation around Y (degrees)").defineInRange("rotationY", rotY, -360.0, 360.0);
            this.rotZ = b.comment("Rotation around Z (degrees)").defineInRange("rotationZ", rotZ, -360.0, 360.0);
            this.size = b.comment("Size multiplier").defineInRange("size", size, 0.05, 5.0);
            b.pop();
        }

        /** Call after the body part's transform is applied. */
        public void apply(PoseStack poseStack) {
            poseStack.translate(x.get().floatValue(), y.get().floatValue(), z.get().floatValue());
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(rotX.get().floatValue()));
            poseStack.mulPose(Axis.YP.rotationDegrees(rotY.get().floatValue()));
            poseStack.mulPose(Axis.ZP.rotationDegrees(rotZ.get().floatValue()));
            float s = size.get().floatValue();
            poseStack.scale(s, -s, -s);   // flip upright, same as vanilla head items
        }
    }
}