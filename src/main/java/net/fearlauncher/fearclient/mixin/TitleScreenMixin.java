package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearClientScreen;

/**
 * Fear Client on the title screen: a red-and-black backdrop, the launcher's mark, and a button in
 * the corner rather than in the menu.
 *
 * <p>Drawn behind and after vanilla rather than replacing its widgets. Replacing them means
 * reimplementing singleplayer, multiplayer, options and quit, and every mod that adds a button to
 * this screen would break. Drawing over the backdrop and adding one widget of our own keeps every
 * other button working while the screen still reads as ours.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final int ACCENT = 0xFFE01B1B;
    private static final int DIM    = 0xFF8A8080;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearClientButton(CallbackInfo ci) {
        try {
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
            // a vertical wash, darker at the top and bottom, so the vanilla panorama reads as ours
            g.fillGradient(0, 0, w, h / 3, 0xC0000000, 0x00FFFFFF);
            g.fillGradient(0, h - h / 3, w, h, 0x00FFFFFF, 0xD0000000);

            // the mark, top-left under the button
            g.fill(0, 26, w, 27, ACCENT);

            // the mark: the word, a rule, and a thin outline so it reads on any panorama
            String mark = "FEAR";
            String sub  = "C L I E N T";
            int markW = this.font.width(mark);
            int markX = (w - markW) / 2;
            int markY = h / 4;

            /* 1.21.11's GuiGraphics.pose() is a Matrix3x2fStack: pushMatrix/scale(x,y)/popMatrix,
               not the 3D pose stack the older screens used. */
            g.pose().pushMatrix();
            g.pose().scale(3.0f, 3.0f);
            g.drawString(this.font, mark, (int) (markX / 3), (int) (markY / 3), ACCENT, false);
            g.pose().popMatrix();

            int ruleY = markY + 30;
            g.fill(w / 2 - 60, ruleY, w / 2 + 60, ruleY + 1, ACCENT);
            g.drawCenteredString(this.font, sub, w / 2, ruleY + 6, DIM);

            // footer
            g.drawString(this.font, "FEAR LAUNCHER", 4, h - 14, ACCENT, false);
            g.drawString(this.font, "fear client", w - 4 - this.font.width("fear client"),
                    h - 14, DIM, false);
        } catch (Throwable ignored) {}
    }
}
