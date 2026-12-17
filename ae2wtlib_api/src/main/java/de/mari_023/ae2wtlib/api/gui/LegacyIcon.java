package de.mari_023.ae2wtlib.api.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import appeng.client.gui.style.Blitter;

import de.mari_023.ae2wtlib.api.AE2wtlibAPI;

/**
 * Edit in {@code assets/ae2wtlib_api/textures/guis/icons.png}.
 */
public record LegacyIcon(int x, int y, int width, int height, Texture texture) {

    private static final Texture TERMINAL_SWITCHER_TEXTURE = new Texture(
            AE2wtlibAPI.apiId("textures/guis/terminal_selection_panel_bg.png"), 128, 128);

    public static final LegacyIcon TERMINAL_SWITCHER_BORDER = new LegacyIcon(0, 0, 2, 72, TERMINAL_SWITCHER_TEXTURE);
    public static final LegacyIcon TERMINAL_SWITCHER_MIDDLE = new LegacyIcon(2, 0, 18, 72, TERMINAL_SWITCHER_TEXTURE);
    public static final LegacyIcon TERMINAL_SWITCHER_TRANSITION = new LegacyIcon(20, 0, 21, 72, TERMINAL_SWITCHER_TEXTURE);
    public static final LegacyIcon TERMINAL_SWITCHER_SINGLE = new LegacyIcon(41, 0, 21, 72, TERMINAL_SWITCHER_TEXTURE);

    private Blitter getBlitter() {
        return Blitter.texture(texture.location(), texture.width(), texture.height()).src(x, y, width, height);
    }

    public void blit(GuiGraphicsExtractor graphics, int x, int y) {
        getBlitter().dest(x, y, width, height).blit(graphics);
        //Blitter.guiSprite(((AE2wtlibIcon) (Object) this).getSprite()).dest(x, y).blit(graphics);
    }

    private record Texture(Identifier location, int width, int height) {
    }
}
