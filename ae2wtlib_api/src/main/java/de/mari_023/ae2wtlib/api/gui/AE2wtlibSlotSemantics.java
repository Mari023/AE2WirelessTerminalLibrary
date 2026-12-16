package de.mari_023.ae2wtlib.api.gui;

import net.minecraft.world.inventory.Slot;

import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;

public class AE2wtlibSlotSemantics {
    private AE2wtlibSlotSemantics() {}

    public static final SlotSemantic HELMET = register("HELMET", Slot.Section.EQUIPMENT);
    public static final SlotSemantic CHESTPLATE = register("CHESTPLATE", Slot.Section.EQUIPMENT);
    public static final SlotSemantic LEGGINGS = register("LEGGINGS", Slot.Section.EQUIPMENT);
    public static final SlotSemantic BOOTS = register("BOOTS", Slot.Section.EQUIPMENT);

    public static final SlotSemantic OFFHAND = register("OFFHAND", Slot.Section.EQUIPMENT);

    public static final SlotSemantic TRASH = register("TRASH", Slot.Section.CONTAINER);
    public static final SlotSemantic SINGULARITY = register("SINGULARITY", Slot.Section.EQUIPMENT);

    public static final SlotSemantic PICKUP_CONFIG = register("PICKUP_CONFIG", Slot.Section.CONTAINER);
    public static final SlotSemantic INSERT_CONFIG = register("INSERT_CONFIG", Slot.Section.CONTAINER);

    private static SlotSemantic register(String id, Slot.Section section) {
        return SlotSemantics.register("AE2WTLIB_" + id, false, section);
    }
}
