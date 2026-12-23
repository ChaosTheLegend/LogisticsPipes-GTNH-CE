package logisticspipes.proxy.buildcraft.subproxies;

import net.minecraftforge.common.util.ForgeDirection;

import buildcraft.transport.PipeTransportItems;
import buildcraft.transport.TravelingItem;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.proxy.MainProxy;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.proxy.buildcraft.LPRoutedBCTravelingItem;
import logisticspipes.routing.ItemRoutingInformation;
import logisticspipes.transport.LPTravelingItem.LPTravelingItemServer;
import logisticspipes.utils.item.ItemIdentifierStack;

public class LPBCPipeTransportsItems extends PipeTransportItems {

    private final LogisticsTileGenericPipe pipe;

    public LPBCPipeTransportsItems(LogisticsTileGenericPipe pipe) {
        this.pipe = pipe;
    }

    /**
     * Accepts an item from a BC pipe: a routed LP item keeps its routing, a plain BC item enters as a new LP item.
     */
    @Override
    public void injectItem(TravelingItem item, ForgeDirection dir) {
        if (!MainProxy.isServer(pipe.getWorldObj()) || pipe.pipe == null || pipe.pipe.transport == null) {
            return;
        }
        ItemRoutingInformation info = item instanceof LPRoutedBCTravelingItem
                ? ((LPRoutedBCTravelingItem) item).getRoutingInformation()
                : LPRoutedBCTravelingItem.restoreFromExtraNBTData(item);
        LPTravelingItemServer lpItem;
        if (info != null) {
            info.setItem(ItemIdentifierStack.getFromStack(item.getItemStack()));
            lpItem = new LPTravelingItemServer(info);
        } else {
            lpItem = SimpleServiceLocator.routedItemHelper.createNewTravelItem(item.getItemStack());
        }
        lpItem.setSpeed(item.getSpeed());
        pipe.pipe.transport.injectItem(lpItem, dir);
    }
}
