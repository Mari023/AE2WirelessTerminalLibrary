package de.mari_023.ae2wtlib.wct.magnet_card;

import de.mari_023.ae2wtlib.api.gui.AE2wtlibIcon;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import appeng.api.config.IncludeExclude;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.implementations.AESubScreen;
import appeng.client.gui.style.ScreenStyle;

import de.mari_023.ae2wtlib.api.TextConstants;
import de.mari_023.ae2wtlib.api.gui.IconButton;

public class MagnetScreen extends AEBaseScreen<MagnetMenu> {
    public MagnetScreen(MagnetMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        AESubScreen.addBackButton(menu, "back", widgets);
        if (menu.getMagnetHost() == null)
            return;

        widgets.add("pickup_mode", new IconButton(_ -> menu.togglePickupMode(), AE2wtlibIcon.YES) {
            @Override
            protected Identifier getIcon() {
                return icon(menu.getMagnetHost().getPickupMode());
            }

            @Override
            public Component getMessage() {
                return TextConstants.getPickupMode(menu.getMagnetHost().getPickupMode());
            }
        });

        widgets.add("insert_mode", new IconButton(_ -> menu.toggleInsertMode(), AE2wtlibIcon.YES) {
            @Override
            protected Identifier getIcon() {
                return icon(menu.getMagnetHost().getInsertMode());
            }

            @Override
            public Component getMessage() {
                return TextConstants.getInsertMode(menu.getMagnetHost().getInsertMode());
            }
        });

        widgets.add("copy_up", new IconButton(_ -> menu.copyUp(), AE2wtlibIcon.UP).withTooltip(TextConstants.COPY_PICKUP));

        widgets.add("copy_down",
                new IconButton(_ -> menu.copyDown(), AE2wtlibIcon.DOWN).withTooltip(TextConstants.COPY_INSERT));

        widgets.add("switch",
                new IconButton(_ -> menu.switchInsertPickup(), AE2wtlibIcon.SWITCH).withTooltip(TextConstants.SWITCH));
    }

    private Identifier icon(IncludeExclude includeExclude) {
        return switch (includeExclude) {
            case WHITELIST -> AE2wtlibIcon.YES.getSprite();
            case BLACKLIST -> AE2wtlibIcon.NO.getSprite();
        };
    }

    // Added to remove the VerticalButtonBar for this Screen - Rid
    @Override
    protected boolean shouldAddToolbar() {
        return false;
    }
}
