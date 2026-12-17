package de.mari_023.ae2wtlib.api.gui;

public record UpgradeBackground(LegacyIcon top, LegacyIcon middle, LegacyIcon bottom) {

    private static final UpgradeBackground SCROLLING = new UpgradeBackground(LegacyIcon.UPGRADE_BACKGROUND_SCROLLING_TOP,
            LegacyIcon.UPGRADE_BACKGROUND_SCROLLING_MIDDLE, LegacyIcon.UPGRADE_BACKGROUND_SCROLLING_BOTTOM);
    private static final UpgradeBackground FIXED = new UpgradeBackground(LegacyIcon.UPGRADE_BACKGROUND_TOP,
            LegacyIcon.UPGRADE_BACKGROUND_MIDDLE, LegacyIcon.UPGRADE_BACKGROUND_BOTTOM);
    public static UpgradeBackground get(boolean scrolling) {
        return scrolling ? SCROLLING : FIXED;
    }
}
