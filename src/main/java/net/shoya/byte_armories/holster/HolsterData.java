package net.shoya.byte_armories.holster;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** What a player has stored in the two holster slots. Immutable: always replace it with setData. */
public record HolsterData(ItemStack back, ItemStack hip) {

    public static final HolsterData EMPTY = new HolsterData(ItemStack.EMPTY, ItemStack.EMPTY);

    public static final Codec<HolsterData> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.OPTIONAL_CODEC.optionalFieldOf("back", ItemStack.EMPTY).forGetter(HolsterData::back),
            ItemStack.OPTIONAL_CODEC.optionalFieldOf("hip", ItemStack.EMPTY).forGetter(HolsterData::hip)
    ).apply(i, HolsterData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HolsterData> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, HolsterData::back,
            ItemStack.OPTIONAL_STREAM_CODEC, HolsterData::hip,
            HolsterData::new);
}
