package net.fearlauncher.fearclient.ui;

import net.minecraft.client.gui.GuiGraphics;

/**
 * The theme, in one place: a sky-island cloud fantasy - navy panels, cloud-white borders, blue
 * buttons, one green call to action.
 *
 * <p>Every screen draws from here, so the theme changes in one file instead of a dozen draw calls.
 */
public final class FearTheme {
    private FearTheme() {}

    public static final int NAVY_OUTER = 0xFF0D1B2A;
    public static final int NAVY_PANEL = 0xFF102A45;
    public static final int NAVY_DEEP  = 0xFF0A1624;
    public static final int CLOUD      = 0xFFF2FBFF;
    public static final int ICE        = 0xFFC9EDFF;
    public static final int CYAN       = 0xFF7BB8E0;
    public static final int BLUE_TOP   = 0xFF3B96D6;
    public static final int BLUE_BODY  = 0xFF1E6FA8;
    public static final int BLUE_DEEP  = 0xFF134B78;
    public static final int GREEN      = 0xFF8FD14F;
    public static final int GREEN_HI   = 0xFFC4F08A;
    public static final int GREEN_SH   = 0xFF4B8B2B;
    public static final int TEXT       = 0xFFFFF8D6;
    public static final int ACCENT     = 0xFFFFE066;

    /** A panel: navy body, cloud-white frame, dark outline. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, NAVY_OUTER);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, CLOUD);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, NAVY_PANEL);
        g.fill(x + 3, y + 3, x + w - 3, y + 4, CYAN);
    }

    /** The promo card: navy, cloud frame, a red-free accent strip on the left. */
    public static void promo(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, NAVY_OUTER);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, CLOUD);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, NAVY_PANEL);
        g.fill(x + 3, y + 3, x + 40, y + h - 3, BLUE_DEEP);
        g.fill(x + 3, y + 3, x + 40, y + 4, CYAN);
    }

    /** Cream text with the dark outline the reference uses. */
    public static void text(GuiGraphics g, net.minecraft.client.gui.Font font,
                            String s, int x, int y, int colour) {
        g.drawString(font, s, x + 1, y + 1, NAVY_DEEP, false);
        g.drawString(font, s, x, y, colour, false);
    }
}
