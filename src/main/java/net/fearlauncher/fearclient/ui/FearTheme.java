package net.fearlauncher.fearclient.ui;

import net.minecraft.client.gui.GuiGraphics;

/**
 * The launcher's colours, in one place.
 *
 * <p>Black and red. Every screen draws from here so the theme can change in one file instead of
 * being scattered across a dozen draw calls.
 */
public final class FearTheme {
    private FearTheme() {}

    public static final int BG      = 0xFF050505;
    public static final int CARD    = 0xFF121012;
    public static final int CARD_HI = 0xFF2A1010;
    public static final int EDGE    = 0xFF3A2A2A;
    public static final int ACCENT  = 0xFFE01B1B;
    public static final int TEXT    = 0xFFE8E4E4;
    public static final int DIM     = 0xFF7A7070;

    /** A button card: dark body, a left edge that lights up under the cursor. */
    public static void card(GuiGraphics g, int x, int y, int w, int h, boolean hot) {
        g.fill(x, y, x + w, y + h, hot ? CARD_HI : CARD);
        g.fill(x, y, x + 2, y + h, hot ? ACCENT : EDGE);
    }

    /** A panel: the same shape, without the lit edge. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, CARD);
        g.fill(x, y, x + 2, y + h, EDGE);
    }
}
