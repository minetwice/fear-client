package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearTheme;

/**
 * Every button in the game draws on a Fear card.
 *
 * <p>The vanilla sprite is transparent, so without this a button is a label floating on whatever is
 * behind it - which is fine on the title screen, where the cards are drawn by hand, and broken
 * everywhere else. Injecting at the head of the widget's own render puts the card under the label
 * on every screen at once: options, the pause menu, mod lists, server lists, every screen a mod
 * adds.
 *
 * <p>The card is drawn here and not in each screen because a screen that forgets is a screen that
 * looks broken, and there are too many to remember.
 */
@Mixin(Button.class)
public class ButtonRenderMixin {

    @Inject(method = "renderWidget", at = @At("HEAD"))
    private void fearCard(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            Button self = (Button) (Object) this;
            int x = self.getX(), y = self.getY();
            int w = self.getWidth(), h = self.getHeight();
            boolean hot = self.active
                    && mouseX >= x && mouseX < x + w
                    && mouseY >= y && mouseY < y + h;

            FearTheme.card(g, x - 2, y - 2, w + 4, h + 4, hot);
        } catch (Throwable ignored) {}
    }
}
