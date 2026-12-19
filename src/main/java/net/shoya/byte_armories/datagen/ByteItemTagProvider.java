package net.shoya.byte_armories.datagen;

import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.items.weaponItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import org.jetbrains.annotations.NotNull;
import javax.annotation.Nullable;

import java.util.concurrent.CompletableFuture;

public class ByteItemTagProvider extends ItemTagsProvider {
    public ByteItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, RhenTutorial.MODID, existingFileHelper);
    }
    @Override
    public void addTags(HolderLookup.@NotNull Provider provider) {
        Item[] swords = {
                weaponItems.radioactive_scythe.get(),
                weaponItems.winterfrost_katana.get(),
                weaponItems.bloodburst.get(),
                weaponItems.crimson_fang.get()
        };
        Item keep = weaponItems.peridots_keep.get();
        Item sunpiercer = weaponItems.sunpiercer.get();

        // Swords: in the "swords" tag and enchantable like swords (sharpness, fire aspect...).
        // In 1.21.1 Sweeping Edge is allowed by the SWORD_ENCHANTABLE tag.
        tag(ItemTags.SWORDS).add(swords);
        tag(ItemTags.SWORD_ENCHANTABLE).add(swords);
        tag(ItemTags.SHARP_WEAPON_ENCHANTABLE).add(swords);
        tag(ItemTags.WEAPON_ENCHANTABLE).add(swords);
        tag(ItemTags.FIRE_ASPECT_ENCHANTABLE).add(swords);

        // Peridot's Keep: a mace (density, breach, wind burst) that also sweeps
        tag(ItemTags.MACE_ENCHANTABLE).add(keep);
        tag(ItemTags.WEAPON_ENCHANTABLE).add(keep);
        tag(ItemTags.FIRE_ASPECT_ENCHANTABLE).add(keep);
        tag(ItemTags.SWORD_ENCHANTABLE).add(keep);   // lets it take Sweeping Edge

        // Sunpiercer
        tag(ItemTags.WEAPON_ENCHANTABLE).add(sunpiercer);
        tag(ItemTags.SHARP_WEAPON_ENCHANTABLE).add(sunpiercer);
        tag(ItemTags.FIRE_ASPECT_ENCHANTABLE).add(sunpiercer);
    }
}