package de.mari_023.ae2wtlib.api.gui;

import java.util.Collections;
import java.util.List;

import appeng.client.gui.style.Blitter;
import appeng.util.Icon;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;

import appeng.client.gui.widgets.ITooltip;

public class IconButton extends Button implements ITooltip {
    private final Identifier icon;
    private final Identifier bg;
    private final Identifier bg_hovered;
    private final Identifier bg_focused;
    private final ButtonType type;
    @Nullable
    private List<Component> tooltip;

    public enum ButtonType {
        SMALL(16, 17),
        NORMAL(18, 20);

        public final int width;
        public final int height;

        ButtonType(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    public IconButton(OnPress onPress, AE2wtlibIcon icon) {
        this(onPress, icon.getSprite());
    }

    public IconButton(OnPress onPress, Identifier iconSprite) {
        this(onPress, iconSprite, AE2wtlibIcon.BUTTON_BACKGROUND.getSprite(), AE2wtlibIcon.BUTTON_BACKGROUND_HOVERED.getSprite(), AE2wtlibIcon.BUTTON_BACKGROUND_FOCUSED.getSprite(), ButtonType.SMALL);
    }

    private IconButton(OnPress onPress, Identifier icon, Identifier bg, Identifier bg_hovered, Identifier bg_focused, ButtonType type) {
        super(0, 0, 16, 16, Component.empty(), onPress, DEFAULT_NARRATION);
        this.icon = icon;
        this.bg = bg;
        this.bg_hovered = bg_hovered;
        this.bg_focused = bg_focused;
        this.type = type;
    }

    public static IconButton withAE2Background(OnPress onPress, Identifier iconSprite) {
        return new IconButton(onPress, iconSprite, Icon.TOOLBAR_BUTTON_BACKGROUND.getSprite(), Icon.TOOLBAR_BUTTON_BACKGROUND_HOVER.getSprite(),
                Icon.TOOLBAR_BUTTON_BACKGROUND_FOCUS.getSprite(), ButtonType.NORMAL);
    }

    public void setVisibility(boolean vis) {
        visible = vis;
        active = vis;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        if (!visible)
            return;

        var yOffset = isHovered() ? 1 : 0;
        var bg = getBG();
        var bgSizeOffset = type.width > 16 ? 1 : 0;

        int x = getX() - 1;
        int y = getY() + yOffset;
        Blitter.guiSprite(bg).dest(x, y).blit(graphics);
        Blitter.guiSprite(getIcon()).dest(getX() - 1 + bgSizeOffset, getY() + bgSizeOffset + yOffset).blit(graphics);
        graphics.nextStratum();
    }

    protected Identifier getIcon() {
        return icon;
    }

    private Identifier getBG() {
        return isHovered() ? bg_hovered : isFocused() ? bg_focused : bg;
    }

    @Override
    public List<Component> getTooltipMessage() {
        if (tooltip == null)
            return Collections.singletonList(getMessage());
        return tooltip;
    }

    @Override
    public Rect2i getTooltipArea() {
        return new Rect2i(
                getX(),
                getY(),
                type.width,
                type.height);
    }

    @Override
    public boolean isTooltipAreaVisible() {
        return visible;
    }

    @Contract("_ -> this")
    public IconButton withTooltip(Component message) {
        setMessage(message);
        return this;
    }

    @Contract("_ -> this")
    public IconButton withTooltip(List<Component> tooltip) {
        this.tooltip = tooltip;
        return this;
    }
}
