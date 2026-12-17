package de.mari_023.ae2wtlib.api.gui;

import de.mari_023.ae2wtlib.api.AE2wtlibAPI;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public enum AE2wtlibIcon {
    BUTTON_BACKGROUND,
    BUTTON_BACKGROUND_HOVERED,
    BUTTON_BACKGROUND_FOCUSED,
    TERMINAL_SETTINGS,
    MAGNET,
    TRASH,

    PATTERN_ACCESS,
    PATTERN_ENCODING,
    CRAFTING,

    NO,
    YES,
    UP,
    DOWN,
    SWITCH,

    EMPTY_ARMOR_SLOT_HELMET,
    EMPTY_ARMOR_SLOT_CHESTPLATE,
    EMPTY_ARMOR_SLOT_LEGGINGS,
    EMPTY_ARMOR_SLOT_BOOTS,
    EMPTY_ARMOR_SLOT_SHIELD;

    private final Identifier sprite;

    AE2wtlibIcon() {
        this.sprite = AE2wtlibAPI.apiId("icon/" + name().toLowerCase(Locale.ROOT));
    }

    /**
     * @return The id of the GUI sprite for this iconSprite.
     */
    public Identifier getSprite() {
        return sprite;
    }
}
