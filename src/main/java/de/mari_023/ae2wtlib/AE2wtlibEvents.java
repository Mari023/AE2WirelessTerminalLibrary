package de.mari_023.ae2wtlib;

import java.util.function.Consumer;

import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import appeng.api.config.Actionable;
import appeng.api.config.IncludeExclude;
import appeng.api.stacks.AEItemKey;
import appeng.me.helpers.PlayerSource;
import appeng.menu.me.crafting.CraftAmountMenu;

import de.mari_023.ae2wtlib.api.AE2wtlibComponents;
import de.mari_023.ae2wtlib.api.AE2wtlibTags;
import de.mari_023.ae2wtlib.networking.PickBlockPacket;
import de.mari_023.ae2wtlib.networking.UpdateRestockPacket;
import de.mari_023.ae2wtlib.wct.CraftingTerminalHandler;
import de.mari_023.ae2wtlib.wct.magnet_card.MagnetHandler;
import de.mari_023.ae2wtlib.wct.magnet_card.MagnetHost;

public class AE2wtlibEvents {
    /**
     * Attempts to restock an item in a player's inventory from the ME system.
     *
     * @param player   The ServerPlayer
     * @param item     The ItemStack that should be restocked
     * @param now      The ItemStack that is now there
     * @param setStack A callback for setting the final modified item stack
     */
    public static void restock(ServerPlayer player, ItemStack item, ItemStack now, Consumer<ItemStack> setStack) {
        restock(player, item, now, setStack, item.getMaxStackSize(), true);
    }

    /**
     * Replaces only what was used from a stack that is not in the player's inventory, without topping it up to a full
     * stack.
     * <p>
     * Some mods fire {@code LivingEntityUseItemEvent.Finish} for food eaten from their own storage: Sophisticated
     * Backpacks' feeding upgrade eats a one-item copy of a backpack stack, then stores the event's result back in the
     * backpack and gives any overflow to the player. Topping that copy up to a full stack pulled a whole stack out of
     * the ME system per bite and filled the player's inventory with it.
     *
     * @param item     The ItemStack as it was before it was used
     * @param now      The ItemStack that is now there
     * @param setStack A callback for setting the final modified item stack
     */
    public static void replaceUsed(ServerPlayer player, ItemStack item, ItemStack now, Consumer<ItemStack> setStack) {
        // No sync packet: the stack is in no inventory slot, and syncing it would overwrite whichever slot happens
        // to hold the same item on the client.
        restock(player, item, now, setStack, item.getCount(), false);
    }

    private static void restock(ServerPlayer player, ItemStack item, ItemStack now, Consumer<ItemStack> setStack,
            int target, boolean inInventory) {
        int count = now.getCount();
        if (player.isCreative())
            return;
        if (item.isEmpty())
            return;
        if (item.is(AE2wtlibTags.NO_RESTOCK)) {
            return;
        }

        CraftingTerminalHandler cTHandler = CraftingTerminalHandler.getCraftingTerminalHandler(player);
        if (!cTHandler.inRange())
            return;
        ItemStack hostItem = cTHandler.getCraftingTerminal();
        if (!(boolean) hostItem.getOrDefault(AE2wtlibComponents.RESTOCK, false))
            return;
        if (cTHandler.getTargetGrid() == null)
            return;
        if (cTHandler.getTargetGrid().getStorageService() == null)
            return;

        int toAdd = target - count;
        if (toAdd == 0)
            return;
        if (!now.isEmpty() && !ItemStack.isSameItemSameComponents(item, now))
            return;

        long changed;
        if (toAdd > 0)
            changed = cTHandler.getTargetGrid().getStorageService().getInventory().extract(
                    AEItemKey.of(item), toAdd, Actionable.MODULATE,
                    new PlayerSource(player));
        else
            changed = -cTHandler.getTargetGrid().getStorageService().getInventory().insert(
                    AEItemKey.of(item), -toAdd, Actionable.MODULATE,
                    new PlayerSource(player));

        item.setCount(count + (int) changed);
        setStack.accept(item);
        if (!inInventory)
            return;

        int slot = player.getInventory().findSlotMatchingUnusedItem(item);
        if (slot == -1) {
            if (player.getInventory().offhand.contains(item))
                slot = Inventory.INVENTORY_SIZE;
        }
        PacketDistributor.sendToPlayer(player, new UpdateRestockPacket(slot, item.getCount()));
    }

    /**
     * Attempts to insert an item stack from a player's inventory into an ME system linked to a terminal the player
     * carries.
     *
     * @param entity The item stack entity being inserted
     * @param player The player attempting the insertion
     */
    public static void insertStackInME(ItemEntity entity, Player player) {
        ItemStack stack = entity.getItem();
        if (stack.isEmpty())
            return;
        if (player.level().isClientSide())
            return;

        if (!canInsert(stack, player))
            return;

        CraftingTerminalHandler cTHandler = CraftingTerminalHandler.getCraftingTerminalHandler(player);
        if (!cTHandler.inRange())
            return;

        if (cTHandler.getTargetGrid() == null)
            return;
        if (cTHandler.getTargetGrid().getStorageService() == null)
            return;

        long inserted = cTHandler.getTargetGrid().getStorageService().getInventory().insert(AEItemKey.of(stack),
                stack.getCount(), Actionable.MODULATE, new PlayerSource(player));
        int leftover = (int) (stack.getCount() - inserted);

        player.awardStat(Stats.ITEM_PICKED_UP.get(stack.getItem()), (int) inserted);
        player.onItemPickup(entity);

        stack.setCount(leftover);
    }

    private static boolean canInsert(ItemStack stack, Player player) {
        CraftingTerminalHandler cTHandler = CraftingTerminalHandler.getCraftingTerminalHandler(player);
        ItemStack terminal = cTHandler.getCraftingTerminal();

        cTHandler.checkTerminal();
        if (cTHandler.isRestockEnabled() && isRestocking(stack, player))
            return true;

        if (player.isShiftKeyDown())
            return false;

        if (!(MagnetHandler.getMagnetMode(terminal).pickupToME()))
            return false;

        MagnetHost magnetHost = cTHandler.getMagnetHost();
        if (magnetHost == null)
            return false;

        // if the filter is empty, it will match anything, even in whitelist mode
        if (magnetHost.getInsertFilter().isEmpty() && magnetHost.getInsertMode() == IncludeExclude.WHITELIST)
            return false;
        if (!magnetHost.getInsertFilter().matchesFilter(AEItemKey.of(stack), magnetHost.getInsertMode()))
            return false;

        return true;
    }

    private static boolean isRestocking(ItemStack stack, Player player) {
        if (stack.is(AE2wtlibTags.NO_RESTOCK)) {
            return false;
        }
        if (stack.getMaxStackSize() == 1) {
            return false;
        }
        for (int i = 0; i < 9; i++) {
            if (ItemStack.isSameItemSameComponents(stack, player.getInventory().getItem(i)))
                return true;
        }
        return false;
    }

    public static void pickBlock(ItemStack stack) {
        PacketDistributor.sendToServer(new PickBlockPacket(stack));
    }

    public static void pickBlock(ServerPlayer player, ItemStack stack) {
        var cTHandler = CraftingTerminalHandler.getCraftingTerminalHandler(player);
        ItemStack terminal = cTHandler.getCraftingTerminal();
        if (!terminal.getOrDefault(AE2wtlibComponents.PICK_BLOCK, false))
            return;

        if (cTHandler.getTargetGrid() == null)
            return;
        if (cTHandler.getTargetGrid().getStorageService() == null)
            return;
        var networkInventory = cTHandler.getTargetGrid().getStorageService().getInventory();
        var playerSource = new PlayerSource(player);

        var inventory = player.getInventory();
        int targetSlot = inventory.getSuitableHotbarSlot();
        var toReplace = inventory.getItem(targetSlot);

        var insert = networkInventory.insert(AEItemKey.of(toReplace), toReplace.getCount(), Actionable.SIMULATE,
                playerSource);
        if (insert < toReplace.getCount())
            return;
        int targetAmount = stack.getMaxStackSize();
        var what = AEItemKey.of(stack);
        var extracted = networkInventory.extract(what, targetAmount, Actionable.SIMULATE, playerSource);
        if (extracted == 0) {
            if (!terminal.getOrDefault(AE2wtlibComponents.CRAFT_IF_MISSING, false)
                    || cTHandler.getTargetGrid().getCraftingService().getCraftingFor(what).isEmpty())
                return;
            CraftAmountMenu.open(player, cTHandler.getLocator(), what, 1);
            return;
        }

        insert = networkInventory.insert(AEItemKey.of(toReplace), toReplace.getCount(), Actionable.MODULATE,
                playerSource);
        if (insert < toReplace.getCount()) {
            toReplace.setCount(toReplace.getCount() - (int) insert);
            inventory.setItem(targetSlot, toReplace);
            return;
        }

        extracted = networkInventory.extract(AEItemKey.of(stack), targetAmount, Actionable.MODULATE, playerSource);
        if (extracted == 0) {
            inventory.setItem(targetSlot, ItemStack.EMPTY);
            return;
        }
        stack.setCount((int) extracted);
        inventory.setItem(targetSlot, stack);
        inventory.selected = targetSlot;
        player.connection.send(new ClientboundSetCarriedItemPacket(player.getInventory().selected));
    }
}
