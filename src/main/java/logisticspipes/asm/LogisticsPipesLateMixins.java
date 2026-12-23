package logisticspipes.asm;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;

@LateMixin
public class LogisticsPipesLateMixins implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.LogisticsPipes.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        // same mods the BuildCraft proxy needs (ProxyManager); drop this line to run LP with no BC hooks at all
        if (loadedMods.contains("BuildCraft|Transport") && loadedMods.contains("BuildCraft|Silicon")
                && loadedMods.contains("BuildCraft|Robotics")) {
            mixins.add("buildcraft.MixinLogisticsTileGenericPipe");
        }
        if (loadedMods.contains("ComputerCraft")) {
            mixins.add("computercraft.MixinLuaJLuaMachine");
        }
        if (loadedMods.contains("ThermalDynamics")) {
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("thermaldynamics.MixinRenderDuctItems");
            }
            mixins.add("thermaldynamics.MixinTileTDBase");
            mixins.add("thermaldynamics.MixinTravelingItem");
        }
        return mixins;
    }
}
