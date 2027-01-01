package de.mari_023.ae2wtlib.wct.magnet_card;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.google.common.collect.Maps;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;

import appeng.api.config.IncludeExclude;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.upgrades.IUpgradeableItem;

import de.mari_023.ae2wtlib.AE2wtlibAdditionalComponents;
import de.mari_023.ae2wtlib.AE2wtlibConfig;
import de.mari_023.ae2wtlib.AE2wtlibItems;
import de.mari_023.ae2wtlib.api.AE2wtlibComponents;
import de.mari_023.ae2wtlib.networking.RestockAmountPacket;
import de.mari_023.ae2wtlib.wct.CraftingTerminalHandler;

public class MagnetHandler {
    private static final WeakHashMap<ServerPlayer, Integer> players = new WeakHashMap<>();
    private static final Map<ServerLevel, Set<ServerPlayer>> pendingMagnets = new IdentityHashMap<>();

    public static void handle(ServerPlayer player, ItemStack terminal) {
        if (players.containsKey(player) && players.get(player) == getTick(player))
            return;
        sendRestockAble(player, terminal);
        queueMagnet(player, terminal);
        players.put(player, getTick(player));
    }

    private static int getTick(ServerPlayer player) {
        return player.level().getServer().getTickCount();
    }

    private static void sendRestockAble(ServerPlayer player, ItemStack terminal) {
        if (player.isCreative())
            return;
        if (!terminal.getOrDefault(AE2wtlibComponents.RESTOCK, false))
            return;
        sendRestockAble(player);
    }

    private static void sendRestockAble(ServerPlayer player) {
        CraftingTerminalHandler handler = CraftingTerminalHandler.getCraftingTerminalHandler(player);
        ItemStack hostItem = handler.getCraftingTerminal();
        if (!hostItem.getOrDefault(AE2wtlibComponents.RESTOCK, false) || !handler.inRange())
            return;
        HashMap<Item, Long> items = new HashMap<>();

        if (handler.getTargetGrid() == null)
            return;
        KeyCounter storageList = handler.getTargetGrid().getStorageService().getCachedInventory();

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty())
                continue;
            if (items.containsKey(stack.getItem()))
                continue;
            AEItemKey key = AEItemKey.of(stack);
            if (key == null)
                items.put(stack.getItem(), 0L);
            else
                items.put(stack.getItem(), storageList.get(key));
        }

        HashMap<Holder<Item>, Long> map = Maps.newHashMapWithExpectedSize(items.size());
        // noinspection deprecation
        items.forEach((item, count) -> map.put(item.builtInRegistryHolder(), count));
        PacketDistributor.sendToPlayer(player, new RestockAmountPacket(map));
    }

    private static void queueMagnet(ServerPlayer player, ItemStack terminal) {
        if (!player.isAlive() || player.isSpectator() || player.isShiftKeyDown())
            return;
        if (!getMagnetMode(terminal).magnet())
            return;
        pendingMagnets.computeIfAbsent(player.level(), _ -> new LinkedHashSet<>()).add(player);
    }

    public static void handleLevelTick(ServerLevel level) {
        Set<ServerPlayer> queuedPlayers = pendingMagnets.remove(level);
        if (queuedPlayers == null || queuedPlayers.isEmpty())
            return;

        double range = AE2wtlibConfig.CONFIG.magnetCardRange();
        if (queuedPlayers.size() == 1) {
            ActiveMagnet single = resolveActiveMagnet(queuedPlayers.iterator().next(), level, range);
            if (single != null)
                handleSinglePlayerMagnet(level, single);
            return;
        }

        List<ActiveMagnet> activeMagnets = new ArrayList<>(queuedPlayers.size());
        for (ServerPlayer player : queuedPlayers) {
            ActiveMagnet active = resolveActiveMagnet(player, level, range);
            if (active != null)
                activeMagnets.add(active);
        }

        if (activeMagnets.isEmpty())
            return;
        if (activeMagnets.size() == 1) {
            handleSinglePlayerMagnet(level, activeMagnets.getFirst());
            return;
        }

        handleMultiPlayerMagnet(level, activeMagnets);
    }

    public static void clearLevel(ServerLevel level) {
        pendingMagnets.remove(level);
    }

    public static void clearAll() {
        pendingMagnets.clear();
    }

    @Nullable
    private static ActiveMagnet resolveActiveMagnet(ServerPlayer player, ServerLevel level, double range) {
        if (!isCandidateStillValid(player, level))
            return null;
        CraftingTerminalHandler ctHandler = CraftingTerminalHandler.getCraftingTerminalHandler(player);
        if (!getMagnetMode(ctHandler.getCraftingTerminal()).magnet())
            return null;
        MagnetHost magnetHost = ctHandler.getMagnetHost();
        if (magnetHost == null)
            return null;

        // if the filter is empty, it will match anything, even in whitelist mode
        if (magnetHost.getPickupFilter().isEmpty() && magnetHost.getPickupMode() == IncludeExclude.WHITELIST)
            return null;

        return new ActiveMagnet(player, magnetHost, player.getBoundingBox().inflate(range));
    }

    private static void handleSinglePlayerMagnet(ServerLevel level, ActiveMagnet active) {
        List<ItemEntity> entityItems = level.getEntitiesOfClass(ItemEntity.class, active.searchBox(),
                EntitySelector.ENTITY_STILL_ALIVE);

        for (ItemEntity entityItemNearby : entityItems) {
            if (!isCandidateStillValid(active.player(), level))
                return;
            if (isItemStillPickable(entityItemNearby) && canMagnetPickup(active.magnetHost(), entityItemNearby))
                entityItemNearby.playerTouch(active.player());
        }
    }

    private static void handleMultiPlayerMagnet(ServerLevel level, List<ActiveMagnet> activeMagnets) {
        List<ItemEntity> discoveredItems = new ArrayList<>();
        Map<ItemEntity, List<ActiveMagnet>> candidatesByItem = new IdentityHashMap<>();

        for (ActiveMagnet active : activeMagnets) {
            List<ItemEntity> entityItems = level.getEntitiesOfClass(ItemEntity.class, active.searchBox(),
                    EntitySelector.ENTITY_STILL_ALIVE);

            for (ItemEntity entityItemNearby : entityItems) {
                if (!canMagnetPickup(active.magnetHost(), entityItemNearby))
                    continue;
                List<ActiveMagnet> candidates = candidatesByItem.get(entityItemNearby);
                if (candidates == null) {
                    candidates = new ArrayList<>(1);
                    candidatesByItem.put(entityItemNearby, candidates);
                    discoveredItems.add(entityItemNearby);
                }
                candidates.add(active);
            }
        }

        for (ItemEntity itemEntity : discoveredItems) {
            if (!isItemStillPickable(itemEntity))
                continue;
            List<ActiveMagnet> candidates = candidatesByItem.get(itemEntity);
            if (candidates.size() == 1) {
                ActiveMagnet candidate = candidates.getFirst();
                if (isCandidateStillValid(candidate.player(), level))
                    itemEntity.playerTouch(candidate.player());
                continue;
            }

            candidates.sort(Comparator.comparingDouble(candidate -> candidate.player().distanceToSqr(itemEntity)));
            for (ActiveMagnet candidate : candidates) {
                if (!isItemStillPickable(itemEntity))
                    break;
                if (!isCandidateStillValid(candidate.player(), level))
                    continue;
                itemEntity.playerTouch(candidate.player());
            }
        }
    }

    private static boolean canMagnetPickup(MagnetHost magnetHost, ItemEntity entityItemNearby) {
        if (entityItemNearby.getPersistentData().contains("PreventRemoteMovement"))
            return false;
        var item = AEItemKey.of(entityItemNearby.getItem());
        if (item == null)
            return false;
        return magnetHost.getPickupFilter().matchesFilter(item, magnetHost.getPickupMode());
    }

    private static boolean isCandidateStillValid(ServerPlayer player, ServerLevel level) {
        return player.isAlive() && !player.isSpectator() && !player.isShiftKeyDown() && player.level() == level;
    }

    private static boolean isItemStillPickable(ItemEntity itemEntity) {
        return itemEntity.isAlive() && !itemEntity.getItem().isEmpty();
    }

    private record ActiveMagnet(ServerPlayer player, MagnetHost magnetHost, AABB searchBox) {
    }

    public static void saveMagnetMode(ItemStack terminal, MagnetMode magnetSettings) {
        if (magnetSettings == MagnetMode.INVALID || magnetSettings == MagnetMode.NO_CARD)
            return;
        if (!(terminal.getItem() instanceof IUpgradeableItem upgradeableItem))
            return;
        if (!upgradeableItem.getUpgrades(terminal).isInstalled(AE2wtlibItems.MAGNET_CARD))
            return;
        terminal.set(AE2wtlibAdditionalComponents.MAGNET_SETTINGS, magnetSettings);
    }

    public static MagnetMode getMagnetMode(ItemStack terminal) {
        if (!(terminal.getItem() instanceof IUpgradeableItem upgradeableItem))
            return MagnetMode.INVALID;
        if (!upgradeableItem.getUpgrades(terminal).isInstalled(AE2wtlibItems.MAGNET_CARD))
            return MagnetMode.NO_CARD;
        return terminal.getOrDefault(AE2wtlibAdditionalComponents.MAGNET_SETTINGS, MagnetMode.OFF);
    }
}
