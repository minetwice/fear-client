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
import net.fearlauncher.fearclient.ui.FearTheme;

import java.util.ArrayList;
import java.util.List;

/**
 * The title screen laid out the way the reference does it.
 *
 * <p>The rhythm is the point: a cloud-framed banner, one full-width green call to action, rows of
 * two, a wide one, then a promo card. A stack of identical buttons is what vanilla does; the rhythm
 * is what makes the screen look designed.
 *
 * <p>Vanilla's buttons are moved into that rhythm, never replaced - setX/setY/setWidth on the
 * widgets already there - so singleplayer, multiplayer, options, quit and any button a mod adds keep
 * their own behaviour.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    /* Four frames of the reference's border art, cycled on a timer. Drawn at the screen's own size
       rather than the texture's, because the art is a frame that has to reach the edges. */
    private static final Identifier[] BG = {
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_1.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_2.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_3.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_4.png")
    };
    private static final long FRAME_MS = 400L;

    private static final Identifier BANNER =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/banner.png");
    private static final Identifier FEAR_BTN =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/fear_btn.png");
    private static final Identifier FEAR_BTN_FIRE =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/fear_btn_fire.png");
    private static final Identifier DRAGON =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/dragon.png");
    private static final Identifier CHARS =
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/chars.png");

    private static final int W       = 300;
    private static final int CTA_H   = 28;
    private static final int BTN_H   = 22;
    private static final int GAP     = 6;
    private static final int COL_GAP = 6;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearLayout(CallbackInfo ci) {
        try {
            /* Only vanilla's own menu buttons. The title screen also carries Debug, Chat, Keyboard,
               Tab and Mouse from the launcher, plus whatever mods add, and sweeping all of them into
               the rhythm is what collapsed them into each other. Vanilla's are the 200x20 ones. */
            List<Button> buttons = new ArrayList<>();
            for (GuiEventListener child : this.children()) {
                if (child instanceof Button b
                        && b.getWidth() == 200 && b.getHeight() == 20) {
                    buttons.add(b);
                }
            }

            int left = (this.width - W) / 2;
            int y = this.height / 2 - 44;

            int i = 0;
            while (i < buttons.size()) {
                int remaining = buttons.size() - i;

                if (i == 0) {
                    Button b = buttons.get(i);
                    b.setX(left); b.setWidth(W); b.setY(y); b.setHeight(CTA_H);
                    y += CTA_H + GAP;
                    i++;
                } else if (remaining >= 2 && remaining != 3) {
                    int half = (W - COL_GAP) / 2;
                    Button a = buttons.get(i), b = buttons.get(i + 1);
                    a.setX(left); a.setWidth(half); a.setY(y); a.setHeight(BTN_H);
                    b.setX(left + half + COL_GAP); b.setWidth(half); b.setY(y); b.setHeight(BTN_H);
                    y += BTN_H + GAP;
                    i += 2;
                } else {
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

            // the animated border, one frame at a time
            int frame = (int) ((System.currentTimeMillis() / FRAME_MS) % BG.length);
            /* The overload takes the pipeline first on this version - a bare Identifier is read as
               a RenderPipeline and does not convert. GUI_TEXTURED is the one for plain sprites. */
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BG[frame], 0, 0, 0, 0, w, h, 640, 359);

            /* The reference's own banner, drawn at its aspect ratio - a cloud frame that is not
               square stops reading as clouds. 240 wide keeps it above the first button on a phone
               screen without crowding it. */
            int bw = 240, bh = 226;
            int bx = (w - bw) / 2, by = -6;
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BANNER, bx, by, 0, 0, bw, bh, 511, 482);

            g.pose().pushMatrix();
            g.pose().scale(1.6f, 1.6f);
            int tw = this.font.width("FEAR CLIENT");
            FearTheme.text(g, this.font, "FEAR CLIENT",
                    (int) ((bx + (bw - tw * 1.6f) / 2) / 1.6f), (int) ((by + 96) / 1.6f),
                    FearTheme.TEXT);
            g.pose().popMatrix();

            /* The dragon sits on the top-right corner of the first button and the characters on the
               left of the third, which is where the reference puts them - they are part of the
               layout, not decoration on every button. */
            List<Button> laid = new ArrayList<>();
            for (GuiEventListener child : this.children()) {
                if (child instanceof Button b && b.getWidth() > 0) laid.add(b);
            }
            laid.sort((x, y2) -> Integer.compare(x.getY(), y2.getY()));

            if (laid.size() > 0) {
                Button first = laid.get(0);
                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                        DRAGON, first.getX() + first.getWidth() - 52, first.getY() - 46,
                        0, 0, 52, 48, 106, 98);
            }
            if (laid.size() > 2) {
                Button third = laid.get(2);
                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                        CHARS, third.getX() + 4, third.getY() + 1,
                        0, 0, 62, 35, 124, 70);
            }

            /* The Fear Client button gets the reference's own dragon button drawn over it - the
               resting dragon, and the fire-breathing one under the cursor. A sprite is global, so
               this is the only way one button can look different from the rest. */
            for (GuiEventListener child : this.children()) {
                if (!(child instanceof Button b)) continue;
                if (!"Fear Client".equals(b.getMessage().getString())) continue;

                boolean hot = mouseX >= b.getX() && mouseX < b.getX() + b.getWidth()
                        && mouseY >= b.getY() && mouseY < b.getY() + b.getHeight();

                /* 344x176 is the art's own ratio; drawing it at anything else squashes the dragon. */
                int fbw = 140, fbh = 72;
                int fbx = b.getX() - 22;
                int fby = b.getY() - 56;

                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                        hot ? FEAR_BTN_FIRE : FEAR_BTN, fbx, fby, 0, 0, fbw, fbh, fbw, fbh);
            }

            // promo card, bottom
            int pw = W, px = (w - pw) / 2, py = h - 74;
            FearTheme.promo(g, px, py, pw, 40);
            FearTheme.text(g, this.font, "SUPPORT FEAR LAUNCHER", px + 48, py + 8, FearTheme.TEXT);
            FearTheme.text(g, this.font, "renderer built in - open Fear Client",
                    px + 48, py + 22, FearTheme.ACCENT);

        } catch (Throwable ignored) {}
    }

    /**
     * Covers what vanilla writes over the backdrop.
     *
     * <p>The version line sits bottom-left and the splash text sits above the menu; both are drawn
     * after the backdrop, so drawing over them at the head of render does nothing. This runs at the
     * end instead, paints the corner back to the background colour and writes our own footer.
     */
    @Inject(method = "render", at = @At("RETURN"))
    private void fearCoverVanilla(GuiGraphics g, int mouseX, int mouseY, float delta,
                                  CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;

            // the version string, bottom-left, and its background
            g.fill(0, h - 20, 220, h, 0xFF0A1624);
            FearTheme.text(g, this.font, "fear client", 4, h - 14, FearTheme.CYAN);

            /* The splash text is left alone. Covering it with a filled rectangle was drawing a
               flat navy block across the middle of the art, which is the black layer that showed
               under the logo - a fill can never match a textured backdrop. */
        } catch (Throwable ignored) {}
    }
}
