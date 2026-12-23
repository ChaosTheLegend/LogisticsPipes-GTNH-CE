package logisticspipes.mixins.late.buildcraft;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import buildcraft.api.core.EnumColor;
import buildcraft.api.transport.IPipe;
import buildcraft.api.transport.IPipeConnection;
import buildcraft.api.transport.IPipeTile;
import buildcraft.api.transport.pluggable.PipePluggable;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.proxy.buildcraft.subproxies.IBCPipePluggable;

/**
 * Makes the logistics pipe tile a BuildCraft pipe tile, so gates, wires, pluggables, robots and BC pipes see it.
 * Applied only when BuildCraft is loaded (see LogisticsPipesLateMixins); without BC the tile knows nothing of BC.
 * <p>
 * getWorld(), isPipeConnected, injectItem(ItemStack, boolean, ForgeDirection), scheduleNeighborChange and
 * scheduleRenderUpdate come from the tile itself.
 */
@Mixin(value = LogisticsTileGenericPipe.class, remap = false)
public abstract class MixinLogisticsTileGenericPipe implements IPipeTile, IPipeConnection {

    @Unique
    private LogisticsTileGenericPipe lp$self() {
        return (LogisticsTileGenericPipe) (Object) this;
    }

    @Override
    public PipeType getPipeType() {
        return (PipeType) SimpleServiceLocator.buildCraftProxy.getLPPipeType();
    }

    @Override
    public int injectItem(ItemStack payload, boolean doAdd, ForgeDirection from, EnumColor color) {
        return lp$self().injectItem(payload, doAdd, from);
    }

    @Override
    public boolean canInjectItems(ForgeDirection from) {
        return lp$self().isPipeConnected(from);
    }

    @Override
    public IPipe getPipe() {
        return (IPipe) lp$self().tilePart.getBCPipePart().getOriginal();
    }

    @Override
    public int x() {
        return lp$self().xCoord;
    }

    @Override
    public int y() {
        return lp$self().yCoord;
    }

    @Override
    public int z() {
        return lp$self().zCoord;
    }

    @Override
    public Block getNeighborBlock(ForgeDirection dir) {
        return lp$self().getBlock(dir);
    }

    @Override
    public TileEntity getNeighborTile(ForgeDirection dir) {
        return lp$self().getTile(dir);
    }

    @Override
    public IPipe getNeighborPipe(ForgeDirection dir) {
        TileEntity tile = lp$self().getTile(dir);
        return tile instanceof IPipeTile ? ((IPipeTile) tile).getPipe() : null;
    }

    @Override
    public int getPipeColor() {
        return 0;
    }

    @Override
    public PipePluggable getPipePluggable(ForgeDirection direction) {
        IBCPipePluggable pluggable = lp$self().tilePart.getBCPipePluggable(direction);
        return pluggable == null ? null : (PipePluggable) pluggable.getOriginal();
    }

    @Override
    public boolean hasPipePluggable(ForgeDirection direction) {
        return lp$self().tilePart.getBCPipePluggable(direction) != null;
    }

    @Override
    public boolean hasBlockingPluggable(ForgeDirection direction) {
        IBCPipePluggable pluggable = lp$self().tilePart.getBCPipePluggable(direction);
        return pluggable != null && pluggable.isBlocking();
    }

    @Override
    public ConnectOverride overridePipeConnection(PipeType pipeType, ForgeDirection direction) {
        LogisticsTileGenericPipe self = lp$self();
        if (self.pipe != null && self.pipe.isFluidPipe() && pipeType == PipeType.FLUID) {
            return ConnectOverride.CONNECT;
        }
        return ConnectOverride.DEFAULT;
    }
}
