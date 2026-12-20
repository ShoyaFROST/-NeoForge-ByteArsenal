package net.shoya.byte_armories.items;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.component.ByteComponent;

public class weaponItems {

    public weaponItems(IEventBus modEventBus, ModContainer modContainer) {
    }

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(RhenTutorial.MODID);
    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }


    //Item register
    public static final DeferredItem<SwordItem> radioactive_scythe = ITEMS.register("radioactive_scythe",
            () -> new RadioactiveScythe(ToolTiers.ExpandedWeaponTier, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ToolTiers.ExpandedWeaponTier, 7, -3F))));
    public static final DeferredItem<SwordItem> winterfrost_katana = ITEMS.register("winterfrost_katana",
            () -> new SwordItem(ToolTiers.ExpandedWeaponTier, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ToolTiers.ExpandedWeaponTier, 4, -2F))));
    public static final DeferredItem<SwordItem> bloodburst = ITEMS.register("bloodburst",
            () -> new SwordItem(ToolTiers.ExpandedWeaponTier, new Item.Properties()
                    .attributes(SwordItem.createAttributes(ToolTiers.ExpandedWeaponTier, 4, -2F))));

    // Data-driven abilities: just add the components, no subclass needed.
    //   OFFHAND_ATTACK  -> attacks on right click while held in the off hand
    //   IGNORE_IFRAMES  -> its hits ignore the target's invulnerability frames
    public static final DeferredItem<SwordItem> crimson_fang = ITEMS.register("crimson_fang",
            () -> new SwordItem(ToolTiers.ExpandedWeaponTier, new Item.Properties()
                    .component(ByteComponent.OFFHAND_ATTACK.get(), Unit.INSTANCE)
                    .component(ByteComponent.IGNORE_IFRAMES.get(), Unit.INSTANCE)
                    .attributes(SwordItem.createAttributes(ToolTiers.ExpandedWeaponTier, 4, -2F))));

    public static final DeferredItem<PeridotsKeep> peridots_keep = ITEMS.register("peridots_keep",
            () -> new PeridotsKeep(new Item.Properties()
                    .stacksTo(1)
                    .component(DataComponents.TOOL, MaceItem.createToolProperties())
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(false))
                    .component(ByteComponent.OFFHAND_ATTACK.get(), Unit.INSTANCE)
                    .attributes(MaceItem.createAttributes())));   // vanilla damage and speed

    public static final DeferredItem<SunpiercerItem> sunpiercer = ITEMS.register("sunpiercer",
            () -> new SunpiercerItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(false))
                    .attributes(SunpiercerItem.createAttributes())));

    /**
     * Model-only item: the thrown Sunpiercer is drawn with THIS item's model, so the flying spear can use
     * a different texture / shape from the one in your hand. Not in the creative tab; it is never given out.
     * Edit models/item/sunpiercer_thrown.json to change what it looks like.
     */
    public static final DeferredItem<Item> sunpiercer_thrown = ITEMS.register("sunpiercer_thrown",
            () -> new Item(new Item.Properties().stacksTo(1)));
}