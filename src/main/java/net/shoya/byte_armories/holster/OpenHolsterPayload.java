package net.shoya.byte_armories.holster;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.shoya.byte_armories.RhenTutorial;

/** Client -> server: "open my holster menu" (sent by the keybind). */
public record OpenHolsterPayload() implements CustomPacketPayload {

    public static final Type<OpenHolsterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RhenTutorial.MODID, "open_holster"));
    public static final StreamCodec<FriendlyByteBuf, OpenHolsterPayload> CODEC =
            StreamCodec.unit(new OpenHolsterPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
