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

/**
 * The title screen in the launcher's colours: a black field, a rail of cards down the right, and
 * the mark on the left.
 *
 * <p>The vanilla button sprite is transparent, so what a player sees is the card drawn here and the
 * button's own label on top of it. That is the only way to get a card shape without reimplementing
 * the button - the widget still owns the click, the focus ring and the label.
 *
 * <p>Buttons are moved, not replaced: setX/setY/setWidth on the widgets already on the screen. Every
 * mod that adds a button here keeps working.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final int BG      = 0xFF050505;
    private static final int CARD    = 0xFF121012;
    private static final int CARD_HI = 0xFF2A1010;
    private static final int EDGE    = 0xFF3A2A2A;
    private static final int ACCENT  = 0xFFE01B1B;
    private static final int TEXT    = 0xFFE8E4E4;
    private static final int DIM     = 0xFF7A7070;

    private static final int COL_W = 200;
    private static final int BTN_H = 26;
    private static final int GAP   = 7;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearLayout(CallbackInfo ci) {
        try {
            int cx = this.width / 2;
            int colX = cx + 50;
            int y = this.height / 2 - 56;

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
        } catch (Throwable ignored) {}
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void fearBackdrop(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;
            int cx = w / 2;
            int colX = cx + 50;

            g.fill(0, 0, w, h, BG);

            // profile card, top-left
            g.fill(10, 10, 190, 46, CARD);
            g.fill(10, 10, 12, 46, ACCENT);
            g.drawString(this.font, "FEAR LAUNCHER", 20, 18, TEXT, false);
            g.drawString(this.font, "ready", 20, 31, DIM, false);

            // the mark, left of the menu
            String mark = "FEAR";
            String sub  = "C L I E N T";
            int markW = this.font.width(mark) * 3;
            int markX = colX - 46 - markW;
            int markY = h / 2 - 46;

            g.pose().pushMatrix();
            g.pose().scale(3.0f, 3.0f);
            g.drawString(this.font, mark, markX / 3, markY / 3, ACCENT, false);
            g.pose().popMatrix();

            g.fill(markX, markY + 34, markX + markW, markY + 35, ACCENT);
            g.drawString(this.font, sub, markX, markY + 42, DIM, false);

            // cards behind the menu
            int y = h / 2 - 56;
            for (GuiEventListener child : this.children()) {
                if (child instanceof Button b && b.getX() == colX) {
                    boolean hot = mouseX >= b.getX() && mouseX < b.getX() + b.getWidth()
                            && mouseY >= b.getY() && mouseY < b.getY() + b.getHeight();
                    int cardW = b.getWidth();
                    int cardH = b.getHeight() + 4;
                    g.fill(b.getX() - 10, b.getY() - 2, b.getX() + cardW + 10, b.getY() - 2 + cardH,
                            hot ? CARD_HI : CARD);
                    g.fill(b.getX() - 10, b.getY() - 2, b.getX() - 8, b.getY() - 2 + cardH,
                            hot ? ACCENT : EDGE);
                }
            }

            g.drawString(this.font, "FEAR LAUNCHER", 4, h - 14, ACCENT, false);
            g.drawString(this.font, "fear client", w - 4 - this.font.width("fear client"),
                    h - 14, DIM, false);
        } catch (Throwable ignored) {}
    }
}
