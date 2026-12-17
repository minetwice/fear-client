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
 * The title screen in the reference's rhythm: a banner, then one full-width row, then pairs of
 * half-width ones, then a promo card.
 *
 * <p>Everything is a fraction of this.width and this.height. This.width is in GUI units - about 725
 * on this phone while the display is 1560 pixels - so absolute numbers come out twice the size
 * intended and fill the screen, which is what wrecked the earlier attempt.
 *
 * <p>Only vanilla's own menu buttons are moved: the 200x20 ones. The launcher adds Debug, Chat,
 * Keyboard, Tab and Mouse to this screen, and sweeping those into the rhythm collapsed them into
 * each other.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final Identifier[] BG = {
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_1.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_2.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_3.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_4.png")
    };
    private static final Identifier HEADER =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/header.png");
    private static final Identifier PROMO =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/promo_card.png");
    private static final Identifier ART_DRAGON =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bar_dragon.png");

    private static final long FRAME_MS = 400L;

    /** Column geometry, as fractions of the screen. */
    private static final float COL_X = 0.22f, COL_W = 0.56f;
    private static final float ROW_TOP = 0.31f;
    private static final int BTN_H = 16, GAP = 6;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearLayout(CallbackInfo ci) {
        try {
            List<Button> menu = new ArrayList<>();
            for (GuiEventListener child : this.children()) {
                if (child instanceof Button b && b.getWidth() == 200 && b.getHeight() == 20) {
                    menu.add(b);
                }
            }
            if (menu.isEmpty()) return;

            int left = Math.round(this.width * COL_X);
            int colW = Math.round(this.width * COL_W);
            int y = Math.round(this.height * ROW_TOP);

            int i = 0;
            boolean first = true;
            while (i < menu.size()) {
                int remaining = menu.size() - i;
                if (first) {
                    Button b = menu.get(i);
                    b.setX(left); b.setWidth(colW); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP; i++; first = false;
                } else if (remaining >= 2 && remaining != 3) {
                    int half = (colW - GAP) / 2;
                    Button a = menu.get(i), b = menu.get(i + 1);
                    a.setX(left); a.setWidth(half); a.setY(y); a.setHeight(BTN_H);
                    b.setX(left + half + GAP); b.setWidth(half); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP; i += 2;
                } else {
                    Button b = menu.get(i);
                    b.setX(left); b.setWidth(colW); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP; i++;
                }
            }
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

    @Inject(method = "render", at = @At("RETURN"))
    private void fearArt(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;
            int left = Math.round(w * COL_X);
            int colW = Math.round(w * COL_W);

            // banner, top centre
            int bw = Math.round(w * 0.42f), bh = Math.round(bw / 4.39f);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    HEADER, (w - bw) / 2, 4, 0, 0, bw, bh, 1711, 390);

            // the dragon on the right end of the first row
            int firstY = Math.round(h * ROW_TOP);
            /* Twice the button height, not three: at three the dragon's head reached the banner's
               bottom edge and the two overlapped by about eleven units. */
            int dh = BTN_H * 2, dw = Math.round(dh * 4.4f);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    ART_DRAGON, left + colW - dw, firstY + BTN_H - dh, 0, 0, dw, dh, 1700, 386);

            // promo card, under the last row
            /* Sized from the height left under the last row, not from the column width: at column
               width the card was 131 tall, started above the last row and overlapped it. */
            int ph = Math.round(h * 0.36f), pw = Math.round(ph * 4.08f);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    PROMO, left + (colW - pw) / 2, h - ph - 6, 0, 0, pw, ph, 1720, 422);
        } catch (Throwable ignored) {}
    }
}
