package logisticspipes.items;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;


/**
 * Debug wrench. LP's tool wrench handlers treat it as a wrench; it does not implement any other mod's wrench API.
 */
public class ItemLegacyWrench extends LogisticsItem {

    @Override
    public int getItemStackLimit() {
        return 1;
    }

    @Override
    public CreativeTabs getCreativeTab() {
        return CreativeTabs.tabTools;
    }

    // a sneak click reaches the block, as with the BuildCraft and GregTech wrenches: shift + wrench on a pipe connects
    // and disconnects its sides
    @Override
    public boolean doesSneakBypassUse(World world, int x, int y, int z, EntityPlayer player) {
        return true;
    }
}
