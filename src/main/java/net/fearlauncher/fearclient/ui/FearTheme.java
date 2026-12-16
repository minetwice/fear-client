package net.fearlauncher.fearclient.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * The theme, in one place: a sky-island cloud fantasy - navy panels, cloud-white borders, blue
 * buttons, one green call to action.
 *
 * <p>Every screen draws from here, so the theme changes in one file instead of a dozen draw calls.
 */
public final class FearTheme {
    private FearTheme() {}

    /* One palette, taken from the reference art: near-black ground, red frame, cream text.
       Nothing blue is left - the cloud theme's cyan belonged to the other colourway. */
    public static final int NAVY_OUTER = 0xFF0A0606;
    public static final int NAVY_PANEL = 0xFF1A0E0E;
    public static final int NAVY_DEEP  = 0xFF060303;
    public static final int CLOUD      = 0xFF2A1414;
    public static final int ICE        = 0xFF3A1A1A;
    public static final int CYAN       = 0xFFE01B1B;   // labels
    public static final int BLUE_TOP   = 0xFFE01B1B;
    public static final int BLUE_BODY  = 0xFF8A1010;
    public static final int BLUE_DEEP  = 0xFF4A0808;
    public static final int GREEN      = 0xFFE01B1B;
    public static final int GREEN_HI   = 0xFFFF5A5A;
    public static final int GREEN_SH   = 0xFF7A0C0C;
    public static final int TEXT       = 0xFFF5EDED;
    public static final int ACCENT     = 0xFFFF4040;

    private static final Identifier PANEL_TEX =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/panel.png");
    private static final int TEX = 48, CORNER = 12;

    /**
     * A nine-slice panel from the red pixel-bevel texture.
     *
     * <p>The corners are drawn at their natural size and only the middle stretches, which is what
     * keeps a pixel border looking like a pixel border at any panel size. Stretching the whole
     * texture smears the bevel into a gradient.
     */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        int c = CORNER, t = TEX;
        int mw = Math.max(1, w - c * 2), mh = Math.max(1, h - c * 2);
        int mt = t - c * 2;

        // corners
        blit(g, x,           y,           0,     0,     c, c);
        blit(g, x + w - c,   y,           t - c, 0,     c, c);
        blit(g, x,           y + h - c,   0,     t - c, c, c);
        blit(g, x + w - c,   y + h - c,   t - c, t - c, c, c);

        // edges
        blitStretch(g, x + c, y,         c, 0, mt, c, mw, c);
        blitStretch(g, x + c, y + h - c, c, t - c, mt, c, mw, c);
        blitStretch(g, x, y + c,         0, c, c, mt, c, mh);
        blitStretch(g, x + w - c, y + c, t - c, c, c, mt, c, mh);

        // middle
        blitStretch(g, x + c, y + c, c, c, mt, mt, mw, mh);
    }

    private static void blit(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, PANEL_TEX, x, y, u, v, w, h, TEX, TEX);
    }

    private static void blitStretch(GuiGraphics g, int x, int y, int u, int v,
                                    int sw, int sh, int dw, int dh) {
        g.blit(RenderPipelines.GUI_TEXTURED, PANEL_TEX, x, y, dw, dh, u, v, sw, sh, TEX, TEX);
    }

    /** The promo card: the same nine-slice frame with a thumbnail strip on the left. */
    public static void promo(GuiGraphics g, int x, int y, int w, int h) {
        panel(g, x, y, w, h);
        g.fill(x + 5, y + 5, x + 40, y + h - 5, 0xFF1A0A0A);
        g.fill(x + 5, y + 5, x + 40, y + 6, ACCENT);
    }

    /** Cream text with the dark outline the reference uses. */
    public static void text(GuiGraphics g, net.minecraft.client.gui.Font font,
                            String s, int x, int y, int colour) {
        g.drawString(font, s, x + 1, y + 1, NAVY_DEEP, false);
        g.drawString(font, s, x, y, colour, false);
    }
}
