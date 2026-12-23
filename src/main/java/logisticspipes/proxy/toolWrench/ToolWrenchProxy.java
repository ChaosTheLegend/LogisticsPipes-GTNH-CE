package logisticspipes.proxy.toolWrench;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import buildcraft.api.tools.IToolWrench;
import logisticspipes.items.ItemLegacyWrench;
import logisticspipes.proxy.DontLoadProxy;
import logisticspipes.proxy.interfaces.IToolWrenchProxy;

/** Wrenches through the BuildCraft wrench API; the LP debug wrench always counts. */
public class ToolWrenchProxy implements IToolWrenchProxy {

    public ToolWrenchProxy() {
        try {
            IToolWrench.class.getName();
        } catch (Throwable e) {
            throw new DontLoadProxy();
        }
    }

    @Override
    public boolean isWrenchEquipped(EntityPlayer entityplayer) {
        ItemStack held = entityplayer.getCurrentEquippedItem();
        return held != null && isWrench(held.getItem());
    }

    @Override
    public boolean canWrench(EntityPlayer entityplayer, int x, int y, int z) {
        ItemStack held = entityplayer.getCurrentEquippedItem();
        if (held == null) {
            return false;
        }
        if (held.getItem() instanceof ItemLegacyWrench) {
            return true;
        }
        return held.getItem() instanceof IToolWrench
                && ((IToolWrench) held.getItem()).canWrench(entityplayer, x, y, z);
    }

    @Override
    public void wrenchUsed(EntityPlayer entityplayer, int x, int y, int z) {
        ItemStack held = entityplayer.getCurrentEquippedItem();
        if (held != null && held.getItem() instanceof IToolWrench) {
            ((IToolWrench) held.getItem()).wrenchUsed(entityplayer, x, y, z);
        }
    }

    @Override
    public boolean isWrench(Item item) {
        return item instanceof ItemLegacyWrench || item instanceof IToolWrench;
    }
}
