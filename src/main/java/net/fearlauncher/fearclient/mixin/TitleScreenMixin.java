package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearClientScreen;

import java.util.ArrayList;
import java.util.List;

/**
 * The title screen, laid out in the reference's rhythm.
 *
 * <p>Every rectangle on this screen is placed from a running cursor and a known block height, and
 * nothing is drawn that would not fit: the menu is measured first, then centred, and the promo card
 * is only drawn if the space below it is actually free. Overlapping widgets are what made the last
 * version unreadable - the Fear Client button sat on the launcher's Debug and Chat buttons, and the
 * promo card sat on Options and Quit.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final Identifier BANNER =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/banner.png");
    private static final Identifier DRAGON_IDLE =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/dragon_idle.png");
    private static final Identifier DRAGON_FIRE =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/dragon_fire.png");
    private static final Identifier BUTTON_FRAME =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/button_frame_9slice.png");

    /* anchor.json: both dragons sit on a 1024x640 canvas with their perch at (700,400); the frame
       is 800x170 with 44px caps and 12px bevels. */
    private static final int OV_W = 1024, OV_H = 640, PERCH_X = 700, PERCH_Y = 400;
    private static final int FR_W = 800, FR_H = 170, CAP = 44, BEV = 12;

    /* barCanvasRect from anchor.json: the source bar occupies 706x184 in the overlay canvas.
       Scale is tied to the button's HEIGHT against the bar's height, not to its width against the
       frame's - width against the frame squashed the bar vertically and let the residue peek out
       below the button. */
    private static final int BAR_X0 = 0, BAR_Y0 = 400, BAR_W = 706, BAR_H = 184;

    /* Pass 3 re-draws the overlay above this line, over the frame, so paws, claws and the tail that
       curl over the top bevel and the right cap stay in front of it. 520 sits below the bar's top
       edge (400) and above the baked residue (560..584): anything higher would leave those overlaps
       hidden behind the frame, anything lower would bring the residue back. */
    /* 548: the baked residue starts at 560, so this leaves 12px of margin for rounding at the
       scissor edge while still taking the tail as far down as it goes. */
    private static final int FRONT_CLIP_Y = 548;

    /* Padding taken from the dragons' bounding boxes, not guessed: fire reaches canvas y=212 and
       x=0, the bar's top is 400 and its right edge 706, so the overlay sticks out above and left of
       the button. A scissor clamped to the button rect would cut the flame and the horns. */
    private static final int DRAGON_MIN_Y = 212, DRAGON_MIN_X = 0;
    private static final int DRAGON_MAX_X = 700, DRAGON_MAX_Y = 583;

    private static final int COL_W   = 300;
    private static final int CTA_H   = 30;
    private static final int BTN_H   = 24;
    private static final int GAP     = 8;
    private static final int COL_GAP = 8;
    private static final int PROMO_H = 44;

    /** The Fear Client button, bottom-right, clear of the launcher's own row along the top. */
    private static final int FEAR_W = 150;
    /* height from the bar's own ratio, so sc = h/BAR_H lands the bar exactly on the button */
    private static final int FEAR_H = 39;

    /** The hero button. Held here because its message is empty, so it cannot be found by text. */
    private Button mHero;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearLayout(CallbackInfo ci) {
        try {
            List<Button> menu = vanillaMenu();
            if (menu.isEmpty()) return;

            int rows = countRows(menu.size());
            int blockH = CTA_H + (rows - 1) * (BTN_H + GAP);
            int top = Math.max(70, (this.height - blockH) / 2 - 20);
            int left = (this.width - COL_W) / 2;

            int y = top;
            int i = 0;
            boolean first = true;
            while (i < menu.size()) {
                int remaining = menu.size() - i;
                if (first) {
                    Button b = menu.get(i);
                    b.setX(left); b.setWidth(COL_W); b.setY(y); b.setHeight(CTA_H);
                    y += CTA_H + GAP; i++; first = false;
                } else if (remaining >= 2 && remaining != 3) {
                    int half = (COL_W - COL_GAP) / 2;
                    Button a = menu.get(i), b = menu.get(i + 1);
                    a.setX(left); a.setWidth(half); a.setY(y); a.setHeight(BTN_H);
                    b.setX(left + half + COL_GAP); b.setWidth(half); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP; i += 2;
                } else {
                    Button b = menu.get(i);
                    b.setX(left); b.setWidth(COL_W); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP; i++;
                }
            }

            /* Bottom-right: the launcher puts Debug, Chat, Keyboard, Tab and Mouse along the top,
               so this corner is the one that is free on every screen size. */
            /* The dragon reaches ~40px above the bar, so the hero row reserves that plus a gap -
               otherwise it collides with whatever is above it. The label is drawn by hand, left of
               the dragon, because a centred one sits underneath it. */
            int heroX = (this.width - FEAR_W) / 2;
            int heroY = this.height - FEAR_H - Math.max(12, Math.round(188 * (FEAR_H / (float) BAR_H))) - 8;

            mHero = Button.builder(Component.literal(""),
                    btn -> this.minecraft.setScreen(new FearClientScreen(this)))
                    .bounds(heroX, heroY, FEAR_W, FEAR_H)
                    .build();
            this.addRenderableWidget(mHero);
        } catch (Throwable ignored) {}
    }

    /** Vanilla's menu buttons: 200x20 before this runs, and not ours. */
    private List<Button> vanillaMenu() {
        List<Button> out = new ArrayList<>();
        for (GuiEventListener child : this.children()) {
            if (child instanceof Button b
                    && b.getWidth() == 200 && b.getHeight() == 20
                    && !"Fear Client".equals(b.getMessage().getString())) {
                out.add(b);
            }
        }
        return out;
    }

    private static int countRows(int n) {
        int rows = 1, i = 1;
        while (i < n) {
            int remaining = n - i;
            if (remaining >= 2 && remaining != 3) { rows++; i += 2; }
            else { rows++; i++; }
        }
        return rows;
    }


    /** The frame, nine-sliced so the caps stay square and only the middle stretches. */
    private void nineSlice(GuiGraphics g, int x, int y, int w, int h) {
        int c = Math.min(w / 3, 10);
        int bv = Math.min(h / 4, 4);
        int smw = FR_W - CAP * 2;

        blit(g, x,         y, 0,           0,           c, h);
        blit(g, x + w - c, y, FR_W - CAP,  0,           c, h);
        blitStretch(g, x + c, y, CAP, 0, smw, FR_H, w - c * 2, h);
        blitStretch(g, x + c, y, CAP, 0, smw, BEV, w - c * 2, bv);
        blitStretch(g, x + c, y + h - bv, CAP, FR_H - BEV, smw, BEV, w - c * 2, bv);
    }

    private void blit(GuiGraphics g, int x, int y, int u, int v, int w, int h) {
        g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                BUTTON_FRAME, x, y, u, v, w, h, FR_W, FR_H);
    }

    private void blitStretch(GuiGraphics g, int x, int y, int u, int v,
                             int sw, int sh, int dw, int dh) {
        g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                BUTTON_FRAME, x, y, dw, dh, u, v, sw, sh, FR_W, FR_H);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void fearBackdrop(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;

            int bw = 220, bh = 207;
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BANNER, (w - bw) / 2, 2, 0, 0, bw, bh, 511, 482);
        } catch (Throwable ignored) {}
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void fearOverlay(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;

            {
                Button b = mHero;
                if (b == null || !this.children().contains(b)) return;

                boolean hot = mouseX >= b.getX() && mouseX < b.getX() + b.getWidth()
                        && mouseY >= b.getY() && mouseY < b.getY() + b.getHeight();

                /* Two passes: the dragon first, the frame over it.
                   The overlay still carries the source bar's bottom bevel and right cap. Three
                   cleanup passes could not remove them, because they are flood-connected to the
                   dragon - the flood that finds the dragon runs down the bar's stroke and the
                   stroke becomes part of the dragon. The frame covers exactly that band, so the
                   residue is hidden instead of removed, and the tail outside the frame stays. */
                float sc = b.getHeight() / (float) BAR_H;

                /* The bar is 706 wide at this scale. If the button is not that wide - a resize, a
                   different GUI scale, a wider row - the bar would sit left of the button and the
                   dragon would drift into the middle. Clamp the hero button to the bar's width
                   first, then anchor on the right edge, which is where the dragon sits. */
                int wantW = Math.round(BAR_W * sc);
                if (Math.abs(b.getWidth() - wantW) > 4) {
                    // keep the column's centred X; shoving it to the right edge would break the row
                    int centre = b.getX() + b.getWidth() / 2;
                    b.setWidth(wantW);
                    b.setX(Math.max(4, Math.min(this.width - wantW - 4, centre - wantW / 2)));
                }

                int ovW = Math.round(OV_W * sc), ovH = Math.round(OV_H * sc);
                int ovX = b.getX() + b.getWidth() - Math.round(BAR_W * sc);
                int ovY = b.getY() - Math.round(BAR_Y0 * sc);

                Identifier tex = hot ? DRAGON_FIRE : DRAGON_IDLE;

                int padTop    = Math.round((BAR_Y0 - DRAGON_MIN_Y) * sc);
                int padLeft   = Math.round(Math.max(0, BAR_X0 - DRAGON_MIN_X) * sc) + 2;
                int padRight  = Math.round(Math.max(0, DRAGON_MAX_X - BAR_W) * sc) + 2;
                int padBottom = Math.round(Math.max(0, DRAGON_MAX_Y - (BAR_Y0 + BAR_H)) * sc) + 2;

                // pass 1: the whole overlay. The bottom is clamped to the button so the residue
                // cannot peek below it; top and left are allowed out, because the dragon lives there.
                // ovY + this == b.y + b.h exactly, because ovY is b.y - BAR_Y0*sc
                int drawH = Math.round((BAR_Y0 + BAR_H) * sc);
                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                        tex, ovX, ovY, 0, 0, ovW, drawH, OV_W, OV_H);

                // pass 2: the frame over it, which covers the baked bar and its residue
                nineSlice(g, b.getX(), b.getY(), b.getWidth(), b.getHeight());

                /* pass 3: the overlay from canvas 0 down to FRONT_CLIP_Y, drawn again over the
                   frame so paws, claws and the tail stay in front of it. The clip starts at ovY,
                   not at b.y - the overlay's own origin is 400 canvas pixels above the button, so
                   clipping from b.y cut the top of the dragon off and let the bottom through. */
                int clipH = Math.round(FRONT_CLIP_Y * sc);
                if (clipH > 0) {
                    g.enableScissor(ovX - padLeft, ovY,
                            ovX + wantW + padRight, ovY + clipH);
                    g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                            tex, ovX, ovY, 0, 0, ovW, clipH, OV_W, OV_H);
                    g.disableScissor();
                }

                /* The label last, so the flaming dragon on hover cannot cover it. The button's own
                   message is empty - a centred one sat underneath the dragon on the top-right. */
                g.drawString(this.font, "Fear Client",
                        b.getX() + 10, b.getY() + (b.getHeight() - 8) / 2,
                        0xFFF5EDED, false);
            }
        } catch (Throwable ignored) {}
    }
}
