package net.shoya.byte_armories.holster;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** 2 holster slots (0 = back, 1 = hip) + the player's inventory. */
public class HolsterMenu extends AbstractContainerMenu {

    public static final int HOLSTER_SLOTS = 2;
    /** Top of the player-inventory block, in menu pixels (also used by the screen). */
    public static final int INVENTORY_Y = 56;

    /** Client constructor (the server fills the slots and syncs them). */
    public HolsterMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(HOLSTER_SLOTS) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
    }

    public HolsterMenu(int containerId, Inventory inventory, Container holster) {
        super(Holster.MENU.get(), containerId);
        checkContainerSize(holster, HOLSTER_SLOTS);

        addSlot(new Slot(holster, 0, 53, 22));    // back
        addSlot(new Slot(holster, 1, 107, 22));   // hip

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, INVENTORY_Y + 58));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < HOLSTER_SLOTS) {
                if (!moveItemStackTo(stack, HOLSTER_SLOTS, this.slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, HOLSTER_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
