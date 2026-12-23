package net.shoya.byte_armories.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.shoya.byte_armories.RhenTutorial;

import com.mojang.blaze3d.shaders.FogShape;

/**
 * Thick dark-red fog inside the "Crypt" biome (data/byte_armories/worldgen/biome/crypt.json).
 *
 * Vanilla fog has ONE distance, so "closer vertically than horizontally" is done by the camera pitch:
 * looking straight along the ground you see HORIZONTAL_FAR blocks, looking straight up/down you only
 * see VERTICAL_FAR, and it eases between the two. It also never goes farther than vanilla's own fog,
 * and it can never show more than the player's render distance.
 *
 * Tweak the numbers below.
 */
@EventBusSubscriber(modid = RhenTutorial.MODID, value = Dist.CLIENT)
public class CryptFog {

    public static final ResourceKey<Biome> CRYPT =
            ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(RhenTutorial.MODID, "crypt"));

    // --- tweak these (blocks) ---
    private static final float HORIZONTAL_FAR = 18.0F;   // fog end when looking sideways
    private static final float VERTICAL_FAR = 7.0F;      // fog end when looking straight up/down
    private static final float NEAR_FRACTION = 0.05F;    // fog starts at this fraction of the far distance
    // dark red fog colour (0..1)
    private static final float RED = 0.23F, GREEN = 0.02F, BLUE = 0.02F;
    // how fast it fades in/out when entering/leaving the biome (per tick, 0.05 = about 1 second)
    private static final float FADE_SPEED = 0.05F;

    private static float blend = 0.0F;
    private static float prevBlend = 0.0F;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        prevBlend = blend;
        boolean inside = mc.player != null && mc.level != null
                && mc.level.getBiome(mc.player.blockPosition()).is(CRYPT);
        blend = Mth.clamp(blend + (inside ? FADE_SPEED : -FADE_SPEED), 0.0F, 1.0F);
    }

    private static float amount(double partialTick) {
        return Mth.lerp((float) partialTick, prevBlend, blend);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        float amount = amount(event.getPartialTick());
        if (amount <= 0.0F) return;
        if (event.getType() != FogType.NONE) return;          // leave water / lava / powder snow alone
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;   // not the sky fog

        Camera camera = event.getCamera();
        float vertical = Math.abs(Mth.sin(camera.getXRot() * Mth.DEG_TO_RAD));   // 0 = level, 1 = straight up/down
        float far = Mth.lerp(vertical, HORIZONTAL_FAR, VERTICAL_FAR);
        float near = far * NEAR_FRACTION;

        float newFar = Mth.lerp(amount, event.getFarPlaneDistance(), Math.min(event.getFarPlaneDistance(), far));
        float newNear = Mth.lerp(amount, event.getNearPlaneDistance(), Math.min(event.getNearPlaneDistance(), near));
        event.setFarPlaneDistance(newFar);
        event.setNearPlaneDistance(newNear);
        event.setFogShape(FogShape.SPHERE);   // include height in the distance
        event.setCanceled(true);              // tell the game we set the values ourselves
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float amount = amount(event.getPartialTick());
        if (amount <= 0.0F) return;
        event.setRed(Mth.lerp(amount, event.getRed(), RED));
        event.setGreen(Mth.lerp(amount, event.getGreen(), GREEN));
        event.setBlue(Mth.lerp(amount, event.getBlue(), BLUE));
    }
}