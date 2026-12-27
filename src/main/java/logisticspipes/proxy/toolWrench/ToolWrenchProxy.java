package logisticspipes.proxy.toolWrench;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import appeng.api.implementations.items.IAEWrench;
import buildcraft.api.tools.IToolWrench;
import cofh.api.item.IToolHammer;
import crazypants.enderio.api.tool.ITool;
import ic2.core.item.tool.ItemToolWrench;
import logisticspipes.items.ItemLegacyWrench;
import logisticspipes.proxy.interfaces.IToolWrenchProxy;

/**
 * Wrenches of any installed mod, through whichever wrench APIs are present; the LP debug wrench always counts.
 * <p>
 * No single API covers them all: GregTech tools only implement BuildCraft's and Ender IO's interfaces while those mods
 * are loaded (AE2's always), and IC2 wrenches implement none.
 */
public class ToolWrenchProxy implements IToolWrenchProxy {

    private final List<WrenchApi> apis = new ArrayList<>();

    public ToolWrenchProxy() {
        addIfPresent("buildcraft.api.tools.IToolWrench", BuildCraftApi::new);
        addIfPresent("crazypants.enderio.api.tool.ITool", EnderIOApi::new);
        addIfPresent("cofh.api.item.IToolHammer", CoFHApi::new);
        addIfPresent("appeng.api.implementations.items.IAEWrench", AE2Api::new);
        addIfPresent("ic2.core.item.tool.ItemToolWrench", IC2Api::new);
    }

    private void addIfPresent(String className, Supplier<WrenchApi> api) {
        try {
            Class.forName(className, false, ToolWrenchProxy.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            return; // the mod is not installed
        }
        apis.add(api.get());
    }

    /** The first API that accepts the stack as a wrench at the position, or null. */
    private WrenchApi findApi(ItemStack held, EntityPlayer player, int x, int y, int z) {
        for (WrenchApi api : apis) {
            if (api.canWrench(held, player, x, y, z)) {
                return api;
            }
        }
        return null;
    }

    @Override
    public boolean isWrenchEquipped(EntityPlayer entityplayer) {
        // ask the API, not only the item class: all GregTech tools share one class that implements the wrench APIs
        return canWrench(
                entityplayer,
                MathHelper.floor_double(entityplayer.posX),
                MathHelper.floor_double(entityplayer.posY),
                MathHelper.floor_double(entityplayer.posZ));
    }

    @Override
    public boolean canWrench(EntityPlayer entityplayer, int x, int y, int z) {
        ItemStack held = entityplayer.getCurrentEquippedItem();
        if (held == null || held.getItem() == null) {
            return false;
        }
        return held.getItem() instanceof ItemLegacyWrench || findApi(held, entityplayer, x, y, z) != null;
    }

    @Override
    public void wrenchUsed(EntityPlayer entityplayer, int x, int y, int z) {
        ItemStack held = entityplayer.getCurrentEquippedItem();
        if (held == null || held.getItem() == null) {
            return;
        }
        WrenchApi api = findApi(held, entityplayer, x, y, z);
        if (api != null) {
            api.wrenchUsed(held, entityplayer, x, y, z);
        }
    }

    /**
     * One mod's wrench API. Each implementation is a class of its own, only instantiated when the API is present, so
     * a missing mod is never touched.
     */
    private interface WrenchApi {

        boolean canWrench(ItemStack held, EntityPlayer player, int x, int y, int z);

        default void wrenchUsed(ItemStack held, EntityPlayer player, int x, int y, int z) {}
    }

    private static class BuildCraftApi implements WrenchApi {

        @Override
        public boolean canWrench(ItemStack held, EntityPlayer player, int x, int y, int z) {
            return held.getItem() instanceof IToolWrench && ((IToolWrench) held.getItem()).canWrench(player, x, y, z);
        }

        @Override
        public void wrenchUsed(ItemStack held, EntityPlayer player, int x, int y, int z) {
            ((IToolWrench) held.getItem()).wrenchUsed(player, x, y, z);
        }
    }

    private static class EnderIOApi implements WrenchApi {

        @Override
        public boolean canWrench(ItemStack held, EntityPlayer player, int x, int y, int z) {
            return held.getItem() instanceof ITool && ((ITool) held.getItem()).canUse(held, player, x, y, z);
        }

        @Override
        public void wrenchUsed(ItemStack held, EntityPlayer player, int x, int y, int z) {
            ((ITool) held.getItem()).used(held, player, x, y, z);
        }
    }

    private static class CoFHApi implements WrenchApi {

        @Override
        public boolean canWrench(ItemStack held, EntityPlayer player, int x, int y, int z) {
            return held.getItem() instanceof IToolHammer
                    && ((IToolHammer) held.getItem()).isUsable(held, player, x, y, z);
        }

        @Override
        public void wrenchUsed(ItemStack held, EntityPlayer player, int x, int y, int z) {
            ((IToolHammer) held.getItem()).toolUsed(held, player, x, y, z);
        }
    }

    private static class AE2Api implements WrenchApi {

        @Override
        public boolean canWrench(ItemStack held, EntityPlayer player, int x, int y, int z) {
            return held.getItem() instanceof IAEWrench
                    && ((IAEWrench) held.getItem()).canWrench(held, player, x, y, z);
        }
    }

    /** IC2 has no wrench API; the electric wrench extends the plain one. Setting up a pipe costs no durability. */
    private static class IC2Api implements WrenchApi {

        @Override
        public boolean canWrench(ItemStack held, EntityPlayer player, int x, int y, int z) {
            return held.getItem() instanceof ItemToolWrench;
        }
    }
}
