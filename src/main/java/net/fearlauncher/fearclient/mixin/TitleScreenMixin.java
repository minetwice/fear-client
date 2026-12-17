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
    private static final Identifier FEAR_BTN =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/fear_btn.png");
    private static final Identifier FEAR_BTN_FIRE =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/fear_btn_fire.png");

    private static final int COL_W   = 300;
    private static final int CTA_H   = 30;
    private static final int BTN_H   = 24;
    private static final int GAP     = 8;
    private static final int COL_GAP = 8;
    private static final int PROMO_H = 44;

    /** The Fear Client button, bottom-right, clear of the launcher's own row along the top. */
    private static final int FEAR_W = 150;
    private static final int FEAR_H = 78;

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
            this.addRenderableWidget(Button.builder(Component.literal("Fear Client"),
                    btn -> this.minecraft.setScreen(new FearClientScreen(this)))
                    .bounds(this.width - FEAR_W - 6, this.height - FEAR_H - 6, FEAR_W, 20)
                    .build());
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

            for (GuiEventListener child : this.children()) {
                if (!(child instanceof Button b)) continue;
                if (!"Fear Client".equals(b.getMessage().getString())) continue;

                boolean hot = mouseX >= b.getX() && mouseX < b.getX() + b.getWidth()
                        && mouseY >= b.getY() && mouseY < b.getY() + b.getHeight();

                // the art is 344x176; the bar sits in its lower third, so it is drawn up and to the
                // left of the button to line the bar up with it
                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                        hot ? FEAR_BTN_FIRE : FEAR_BTN,
                        b.getX() - 30, b.getY() - 42, 0, 0, FEAR_W, FEAR_H, 344, 176);
            }
        } catch (Throwable ignored) {}
    }
}
