package net.shoya.byte_armories.holster;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** Server-side 2-slot container that reads from and writes back to the player's holster data. */
public class HolsterContainer extends SimpleContainer {

    private final ServerPlayer player;
    private boolean ready = false;

    public HolsterContainer(ServerPlayer player) {
        super(2);
        this.player = player;
        HolsterData data = player.getData(Holster.DATA);
        setItem(0, data.back().copy());
        setItem(1, data.hip().copy());
        this.ready = true;
    }

    @Override
    public int getMaxStackSize() {
        return 1;   // one weapon per slot
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (ready) {
            player.setData(Holster.DATA, new HolsterData(getItem(0).copy(), getItem(1).copy()));
        }
    }
}
