package de.mari_023.ae2wtlib.api.gui;

import net.minecraft.resources.Identifier;

import de.mari_023.ae2wtlib.api.AE2wtlibAPI;

public final class AE2wtlibIcons {
    private AE2wtlibIcons() {}

    public static final Identifier BUTTON_BACKGROUND = icon("button_background");
    public static final Identifier BUTTON_BACKGROUND_HOVERED = icon("button_background_hovered");
    public static final Identifier BUTTON_BACKGROUND_FOCUSED = icon("button_background_focused");
    public static final Identifier TERMINAL_SETTINGS = icon("terminal_settings");
    public static final Identifier MAGNET = icon("magnet");
    public static final Identifier TRASH = icon("trash");

    public static final Identifier PATTERN_ACCESS = icon("pattern_access");
    public static final Identifier PATTERN_ENCODING = icon("pattern_encoding");
    public static final Identifier CRAFTING = icon("crafting");

    public static final Identifier NO = icon("no");
    public static final Identifier YES = icon("yes");
    public static final Identifier UP = icon("up");
    public static final Identifier DOWN = icon("down");
    public static final Identifier SWITCH = icon("switch");

    public static final Identifier EMPTY_ARMOR_SLOT_HELMET = icon("empty_armor_slot_helmet");
    public static final Identifier EMPTY_ARMOR_SLOT_CHESTPLATE = icon("empty_armor_slot_chestplate");
    public static final Identifier EMPTY_ARMOR_SLOT_LEGGINGS = icon("empty_armor_slot_leggings");
    public static final Identifier EMPTY_ARMOR_SLOT_BOOTS = icon("empty_armor_slot_boots");
    public static final Identifier EMPTY_ARMOR_SLOT_SHIELD = icon("empty_armor_slot_shield");

    private static Identifier icon(String name) {
        return AE2wtlibAPI.apiId("icon/" + name);
    }
}
