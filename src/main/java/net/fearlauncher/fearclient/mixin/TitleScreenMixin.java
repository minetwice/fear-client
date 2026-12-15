package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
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

/**
 * The title screen, rebuilt around the launcher's colours.
 *
 * <p>The panorama is covered rather than removed: a flat black field with a red seam down the
 * middle, the mark on the left, and the menu moved to the right as a single column. Feather and
 * the launchers that look like it do the same thing - the background stops competing with the
 * buttons, and the buttons stop sitting in the middle of the screen where nothing lines up.
 *
 * <p>The vanilla buttons are moved, not replaced. Replacing them means reimplementing singleplayer,
 * multiplayer, options and quit, and every mod that adds a button here would break with it.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final int BG     = 0xFF080808;
    private static final int PANEL  = 0xFF101010;
    private static final int ACCENT = 0xFFE01B1B;
    private static final int DIM    = 0xFF7A7070;

    private static final int COL_W  = 180;
    private static final int BTN_H  = 20;
    private static final int GAP    = 6;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearLayout(CallbackInfo ci) {
        try {
            int cx = this.width / 2;
            int colX = cx + 40;
            int y = this.height / 2 - 60;

            // the vanilla menu, moved into one column on the right
            for (GuiEventListener child : this.children()) {
                if (child instanceof Button b) {
                    b.setX(colX);
                    b.setWidth(COL_W);
                    b.setY(y);
                    y += BTN_H + GAP;
                }
            }

            this.addRenderableWidget(Button.builder(Component.literal("Fear Client"),
                    btn -> this.minecraft.setScreen(new FearClientScreen(this)))
                    .bounds(4, 4, 96, 20)
                    .build());
        } catch (Throwable ignored) {
            // a missing button is not a reason to break the title screen
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void fearBackdrop(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;
            int cx = w / 2;

            g.fill(0, 0, w, h, BG);

            // a soft column behind the menu so the buttons sit on something
            int colX = cx + 40;
            g.fill(colX - 14, h / 2 - 84, colX + COL_W + 14, h / 2 + 40, PANEL);

            // the seam
            g.fill(cx + 20, 0, cx + 21, h, 0xFF1A0A0A);
            g.fill(cx + 20, h / 2 - 90, cx + 21, h / 2 + 46, ACCENT);

            // the mark, left of the seam
            String mark = "FEAR";
            String sub  = "C L I E N T";
            int markW = this.font.width(mark) * 3;
            int markX = cx - 20 - markW;
            int markY = h / 2 - 40;

            g.pose().pushMatrix();
            g.pose().scale(3.0f, 3.0f);
            g.drawString(this.font, mark, markX / 3, markY / 3, ACCENT, false);
            g.pose().popMatrix();

            g.fill(markX, markY + 34, markX + markW, markY + 35, ACCENT);
            g.drawString(this.font, sub, markX, markY + 42, DIM, false);

            // footer
            g.drawString(this.font, "FEAR LAUNCHER", 4, h - 14, ACCENT, false);
            g.drawString(this.font, "fear client", w - 4 - this.font.width("fear client"),
                    h - 14, DIM, false);
        } catch (Throwable ignored) {}
    }
}
