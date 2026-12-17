package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearClientScreen;

/**
 * The title screen: the animated border, and Fear Client's dragon button.
 *
 * <p>The border is drawn at the end of renderBackground - the panorama is drawn there, and render
 * runs after it, so anything painted at the head of render is covered by the panorama and never
 * seen.
 *
 * <p>Vanilla's own menu is left exactly where vanilla puts it. The dragon button goes in the empty
 * space to its right, where nothing can overlap: it is 380x99 with the dragon reaching about a
 * hundred pixels above the bar, and the right side of this screen carries no controls.
 *
 * <p>The dragon and the frame are two draws from one overlay. The overlay still carries the source
 * bar's bottom bevel, which could not be cleaned out - it is flood-connected to the dragon - so the
 * frame is drawn over it and hides it, and the dragon's own part above the bar is drawn again in
 * front.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final Identifier[] BG = {
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_1.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_2.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_3.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_4.png")
    };
    private static final long FRAME_MS = 400L;

    private static final Identifier DRAGON_IDLE =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/dragon_idle.png");
    private static final Identifier DRAGON_FIRE =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/dragon_fire.png");
    private static final Identifier PROMO =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/promo_card.png");
    private static final Identifier BAR_DRAGON =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bar_dragon.png");
    private static final Identifier BAR_CHARS =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bar_chars.png");

    private static final Identifier HEADER =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/header.png");

    private static final Identifier BUTTON_FRAME =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/button_frame_9slice.png");

    /* anchor.json */
    private static final int OV_W = 1024, OV_H = 640;
    private static final int BAR_Y0 = 400, BAR_W = 706, BAR_H = 184;
    private static final int FR_W = 800, FR_H = 170, CAP = 44, BEV = 12;
    private static final int FRONT_CLIP_Y = 548;

    /* Normal menu width. The bar's own ratio (706:184) sets the height, so the dragon overlay lands
       exactly on it - but the width does not have to be large for that to hold: at 200 wide the
       dragon reaches about 53px above, which is the proportion the reference art has anyway. */
    private static final int HERO_W = 200;
    private static final int HERO_H = Math.round(BAR_H * HERO_W / (float) BAR_W);   // 52

    /** Held by reference: its message is empty, so it cannot be found by text. */
    private Button mHero;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearHero(CallbackInfo ci) {
        try {
            // right of the menu column, which is empty on this screen
            int x = this.width - HERO_W - 40;
            int y = this.height / 2 - 20;

            mHero = Button.builder(Component.literal(""),
                    b -> this.minecraft.setScreen(new FearClientScreen(this)))
                    .bounds(x, y, HERO_W, HERO_H)
                    .build();
            this.addRenderableWidget(mHero);
        } catch (Throwable ignored) {}
    }

    @Inject(method = "renderBackground", at = @At("RETURN"))
    private void fearBackdrop(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int frame = (int) ((System.currentTimeMillis() / FRAME_MS) % BG.length);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BG[frame], 0, 0, 0, 0, this.width, this.height, 640, 360);
        } catch (Throwable ignored) {}
    }

    /**
     * The three decorative panels, each in a zone this screen leaves empty.
     *
     * <p>Placed by measurement, not by eye: the menu column runs x 590..1050 and y 130..480, the
     * hero button sits at the right around y 340..439, the launcher's control pads take the left
     * below y 290, and the header owns the top. What is left is a strip under the menu and two
     * bands on the right, and each panel is drawn at its own aspect ratio inside one of them.
     */
    @Inject(method = "render", at = @At("RETURN"))
    private void fearPanels(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;

            // the promo card, under the menu column
            int pw = Math.min(760, w - 640);
            int ph = Math.round(pw / 4.08f);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    PROMO, 300, h - ph - 16, 0, 0, pw, ph, 1720, 422);

            // the characters bar, right side, above the hero
            int cw = Math.min(380, w - 1180);
            int ch = Math.round(cw / 9.42f);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BAR_CHARS, w - cw - 40, 210, 0, 0, cw, ch, 1658, 176);

            // the red dragon bar, right side, below the hero
            int dw = Math.min(380, w - 1180);
            int dh = Math.round(dw / 4.4f);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BAR_DRAGON, w - dw - 40, h - dh - 150, 0, 0, dw, dh, 1700, 386);
        } catch (Throwable ignored) {}
    }

    /**
     * The header: the cloud-framed banner with the launcher's name on it.
     *
     * <p>Drawn at the end of render, so it covers vanilla's logo rather than sitting under it. The
     * banner is sized to the logo's footprint and the name sits on its plaque, at twice the font
     * size so it reads as a title rather than as another label.
     */
    @Inject(method = "render", at = @At("RETURN"))
    private void fearHeader(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int hw = Math.min(760, this.width - 80);
            int hh = Math.round(hw / 4.39f);          // header.png is 1711x390
            int hx = (this.width - hw) / 2;
            int hy = 12;

            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    HEADER, hx, hy, 0, 0, hw, hh, 1711, 390);

            String title = "FEAR LAUNCHER";
            float scale = 2.0f;
            int tw = Math.round(this.font.width(title) * scale);

            g.pose().pushMatrix();
            g.pose().scale(scale, scale);
            int tx = Math.round((this.width - tw) / 2f / scale);
            int ty = Math.round((hy + hh * 0.64f - 4) / scale);
            // a dark pass under a light one, so it stays readable on the plaque's red
            g.drawString(this.font, title, tx + 1, ty + 1, 0xFF2A0808, false);
            g.drawString(this.font, title, tx, ty, 0xFFFFE9E9, false);
            g.pose().popMatrix();
        } catch (Throwable ignored) {}
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void fearHeroArt(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            Button b = mHero;
            if (b == null || !this.children().contains(b)) return;

            boolean hot = mouseX >= b.getX() && mouseX < b.getX() + b.getWidth()
                    && mouseY >= b.getY() && mouseY < b.getY() + b.getHeight();
            Identifier tex = hot ? DRAGON_FIRE : DRAGON_IDLE;

            float sc = b.getHeight() / (float) BAR_H;
            int ovW = Math.round(OV_W * sc), ovH = Math.round(OV_H * sc);
            int ovX = b.getX() + b.getWidth() - Math.round(BAR_W * sc);
            int ovY = b.getY() - Math.round(BAR_Y0 * sc);

            // pass 1: the overlay, bottom clamped to the button so the residue cannot peek out
            int drawH = Math.round((BAR_Y0 + BAR_H) * sc);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    tex, ovX, ovY, 0, 0, ovW, drawH, OV_W, OV_H);

            // pass 2: the frame over it
            nineSlice(g, b.getX(), b.getY(), b.getWidth(), b.getHeight());

            // pass 3: the dragon above the bar, in front of the frame
            int clipH = Math.round(FRONT_CLIP_Y * sc);
            g.enableScissor(ovX, ovY, ovX + ovW, ovY + clipH);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    tex, ovX, ovY, 0, 0, ovW, clipH, OV_W, OV_H);
            g.disableScissor();

            // the label last, so the flaming dragon cannot cover it
            g.drawString(this.font, "Fear Client",
                    b.getX() + 20, b.getY() + (b.getHeight() - 8) / 2, 0xFFF5EDED, false);
        } catch (Throwable ignored) {}
    }

    private void nineSlice(GuiGraphics g, int x, int y, int w, int h) {
        int c = Math.min(w / 4, 22);
        int bv = Math.min(h / 5, 6);
        int smw = FR_W - CAP * 2;

        blit(g, x,         y, 0,          0,           c, h);
        blit(g, x + w - c, y, FR_W - CAP, 0,           c, h);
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
}
