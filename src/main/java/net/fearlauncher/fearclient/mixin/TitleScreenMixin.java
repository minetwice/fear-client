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
 * The title screen from the reference: two full-width rows, then two rows of pairs, then the Fear
 * Client mark at the bottom.
 *
 * <p>Each button's art is drawn over the button itself, at the end of render. That is what makes the
 * baked-in label work: vanilla draws its own widget and its own text first, and this covers both.
 * Drawing at the head would have left vanilla's label showing through.
 *
 * <p>Only vanilla's 200x20 buttons are touched. The launcher's Debug, Chat, Keyboard, Tab and Mouse
 * are its own and are left alone.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final Identifier BG =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_castle.png");

    /** One sweep across every button, then a pause before the next. */
    private static final long SHINE_PERIOD_MS = 2600L;
    private static final int SHINE_HALF = 22;      // half-width of the band, in pixels
    private static final int SHINE_STEP = 2;

    /** Per-button art, in menu order: Singleplayer, Multiplayer, Realms, Mods. */
    private static final Identifier[] BTN_ART = {
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/btn_single.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/btn_multi.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/btn_realms.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/btn_mods.png")
    };
    private static final Identifier LOGO =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/logo_fear.png");
    private static final Identifier IC_DISCORD =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/ic_discord.png");
    private static final Identifier IC_GEAR =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/ic_gear.png");

    private static final int ICON = 26;
    private Button mDiscord, mSettings;

    private static final float COL_X = 0.28f, COL_W = 0.44f;
    private static final float ROW_TOP = 0.10f;
    private static final int BTN_H = 42, GAP = 5;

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

            /* The two icon buttons flank the mark at the bottom, which is where the reference puts
               them. Added before the menu is laid out so they are not swept into the rhythm. */
            int lw = Math.round(this.width * 0.44f), lh = Math.round(lw / 3.38f);
            int logoY = this.height - lh - 4;

            mDiscord = Button.builder(Component.literal(""), b -> {})
                    .bounds((this.width - lw) / 2 - ICON - 8, logoY + lh / 2 - ICON / 2, ICON, ICON)
                    .build();
            mSettings = Button.builder(Component.literal(""), b -> {})
                    .bounds((this.width + lw) / 2 + 8, logoY + lh / 2 - ICON / 2, ICON, ICON)
                    .build();
            this.addRenderableWidget(mDiscord);
            this.addRenderableWidget(mSettings);

            int i = 0;
            while (i < menu.size()) {
                int remaining = menu.size() - i;
                // the first two rows are full width, as in the reference
                if (i < 2) {
                    Button b = menu.get(i);
                    b.setX(left); b.setWidth(colW); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP; i++;
                } else if (remaining >= 2) {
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
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BG, 0, 0, 0, 0, this.width, this.height, 640, 360);
        } catch (Throwable ignored) {}
    }

    /**
     * A band of light travelling left to right across a button.
     *
     * <p>Built from vertical fills rather than a shader or a texture: a shader needs the render
     * pipeline this version exposes and a texture would have to be generated per width. Twelve
     * strips at two pixels each is cheap and reads as a sweep at this size.
     */
    private void shine(GuiGraphics g, Button b, long now) {
        float phase = (now % SHINE_PERIOD_MS) / (float) SHINE_PERIOD_MS;
        int bandX = b.getX() - SHINE_HALF
                + Math.round((b.getWidth() + SHINE_HALF * 2) * phase);

        for (int off = -SHINE_HALF; off <= SHINE_HALF; off += SHINE_STEP) {
            int x = bandX + off;
            if (x < b.getX() || x >= b.getX() + b.getWidth()) continue;

            // brightest at the band's centre, fading to nothing at its edges
            int alpha = 0x22 - Math.abs(off) * 0x22 / SHINE_HALF;
            if (alpha <= 2) continue;

            g.fill(x, b.getY(), Math.min(x + SHINE_STEP, b.getX() + b.getWidth()),
                    b.getY() + b.getHeight(), (alpha << 24) | 0xFFFFFF);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void fearArt(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;
            List<Button> menu = new ArrayList<>();
            for (GuiEventListener child : this.children()) {
                if (child instanceof Button b && b.getWidth() != 200) menu.add(b);
            }
            menu.sort((a, b) -> {
                int d = Integer.compare(a.getY(), b.getY());
                return d != 0 ? d : Integer.compare(a.getX(), b.getX());
            });

            // each button's own art over it, which covers vanilla's label as well
            for (int i = 0; i < menu.size() && i < BTN_ART.length; i++) {
                Button b = menu.get(i);
                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                        BTN_ART[i], b.getX(), b.getY(), 0, 0,
                        b.getWidth(), b.getHeight(), 1700, 300);
            }

            // the sweep, over every button including the ones without their own art
            long now = System.currentTimeMillis();
            for (Button b : menu) shine(g, b, now);

            // the mark at the bottom
            int lw = Math.round(w * 0.44f), lh = Math.round(lw / 3.38f);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    LOGO, (w - lw) / 2, h - lh - 4, 0, 0, lw, lh, 1728, 512);

            // the icon buttons, drawn over the widgets so only the icon shows
            for (Button b : new Button[]{mDiscord, mSettings}) {
                if (b == null || !this.children().contains(b)) continue;
                Identifier ic = (b == mDiscord) ? IC_DISCORD : IC_GEAR;
                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                        ic, b.getX(), b.getY(), 0, 0, b.getWidth(), b.getHeight(), 155, 117);
            }
        } catch (Throwable ignored) {}
    }
}
