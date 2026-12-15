package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearClientScreen;
import net.fearlauncher.fearclient.ui.FearTheme;

import java.util.ArrayList;
import java.util.List;

/**
 * The title screen laid out the way the reference does it, in the launcher's colours.
 *
 * <p>The rhythm is the point: one full-width call to action, then rows of two, then a wide one, then
 * a card at the bottom. A stack of identical buttons is what vanilla does and what every client that
 * copies vanilla does; the rhythm is what makes the screen look designed.
 *
 * <p>Vanilla's buttons are moved into that rhythm, never replaced - setX/setY/setWidth on the
 * widgets already there. Singleplayer, multiplayer, options and quit keep their own behaviour, and
 * so does every button a mod adds to this screen.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final int W        = 300;   // content width
    private static final int CTA_H    = 30;
    private static final int BTN_H    = 24;
    private static final int GAP      = 8;
    private static final int COL_GAP  = 6;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearLayout(CallbackInfo ci) {
        try {
            List<Button> buttons = new ArrayList<>();
            for (GuiEventListener child : this.children()) {
                if (child instanceof Button b) buttons.add(b);
            }

            int left = (this.width - W) / 2;
            int y = this.height / 2 - 40;

            int i = 0;
            while (i < buttons.size()) {
                int remaining = buttons.size() - i;

                if (i == 0) {
                    // the call to action: full width, taller
                    Button b = buttons.get(i);
                    b.setX(left); b.setWidth(W); b.setY(y); b.setHeight(CTA_H);
                    y += CTA_H + GAP;
                    i++;
                } else if (remaining >= 2 && remaining != 3) {
                    // a row of two
                    int half = (W - COL_GAP) / 2;
                    Button a = buttons.get(i), b = buttons.get(i + 1);
                    a.setX(left); a.setWidth(half); a.setY(y); a.setHeight(BTN_H);
                    b.setX(left + half + COL_GAP); b.setWidth(half); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP;
                    i += 2;
                } else {
                    // a wide one
                    Button b = buttons.get(i);
                    b.setX(left); b.setWidth(W); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP;
                    i++;
                }
            }

            this.addRenderableWidget(Button.builder(Component.literal("Fear Client"),
                    btn -> this.minecraft.setScreen(new FearClientScreen(this)))
                    .bounds(4, 4, 96, 20)
                    .build());
        } catch (Throwable ignored) {}
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void fearBackdrop(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;
            g.fill(0, 0, w, h, FearTheme.BG);

            // banner, top centre
            int bw = 260, bx = (w - bw) / 2, by = 34;
            g.fill(bx, by, bx + bw, by + 46, FearTheme.CARD);
            g.fill(bx, by, bx + bw, by + 2, FearTheme.ACCENT);

            g.pose().pushMatrix();
            g.pose().scale(2.0f, 2.0f);
            int tw = this.font.width("FEAR CLIENT");
            g.drawString(this.font, "FEAR CLIENT", bx / 2 + (bw - tw) / 2, (by + 12) / 2,
                    FearTheme.ACCENT, false);
            g.pose().popMatrix();

            g.drawCenteredString(this.font, "fear launcher", w / 2, by + 32, FearTheme.DIM);

            // promo card, bottom
            int pw = W, px = (w - pw) / 2, py = h - 92;
            g.fill(px, py, px + pw, py + 44, FearTheme.CARD);
            g.fill(px, py, px + 2, py + 44, FearTheme.ACCENT);
            g.drawString(this.font, "FEAR LAUNCHER", px + 12, py + 8, FearTheme.TEXT, false);
            g.drawString(this.font, "renderer built in - open Fear Client above",
                    px + 12, py + 24, FearTheme.DIM, false);

            g.drawString(this.font, "fear client", w - 4 - this.font.width("fear client"),
                    h - 14, FearTheme.DIM, false);
        } catch (Throwable ignored) {}
    }
}
